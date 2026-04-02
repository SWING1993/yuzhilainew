package com.sharker.service

import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import com.common.FlowBus
import com.sharker.R
import com.sharker.bean.UpdateState
import com.sharker.http.OnProgressListener
import com.sharker.util.ApkExt
import com.sharker.util.DownloadNotificationExt
import com.sharker.util.FileExt
import kotlinx.coroutines.*
import okhttp3.*
import org.koin.android.ext.android.inject
import org.koin.core.parameter.parametersOf
import org.koin.core.qualifier.named
import timber.log.Timber
import java.io.File
import java.io.IOException

/**
 * @description:
 * @author:  79120
 * @date :   2021/12/1 10:31
 */
class AppUpdateService : Service() {
    private val smallIcon = R.mipmap.icon_yuzhilai_normal
    private lateinit var apkUrl: String
    private lateinit var apkName: String
    private lateinit var downloadPath: String
    private var downloadState: Boolean = false
    private val serviceScope = CoroutineScope(Dispatchers.Main)
    private val okHttpClient by inject<OkHttpClient>(named("progress")) {
        parametersOf(object : OnProgressListener {
            override fun onProgress(read: Long, count: Long, done: Boolean) {
                downloading(count, read)
                if (read == count || done) {
                    val file = File(downloadPath, apkName)
                    done(file)
                }
            }
        })
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (null == intent) {
            return START_STICKY
        }
        apkUrl = intent.getStringExtra("apk_url") ?: throw Exception("empty url")
        apkName = getString(R.string.app_name).plus(".apk")
        downloadPath = externalCacheDir?.path ?: throw Exception("empty path")
        FileExt.createDirectory(downloadPath)
        download()
        return super.onStartCommand(intent, flags, startId)
    }

    private var start: Long = 0

    /**
     * 获取下载管理者
     */
    @Synchronized
    private fun download() {
        if (downloadState) {
            Timber.e("download: 当前正在下载，请务重复下载！")
            return
        }
        downloadState = true
        //删除之前的安装包
        if (FileExt.fileExists(downloadPath, apkName)) {
            FileExt.delete(downloadPath, apkName)
        }
        start()
        start = System.currentTimeMillis()
        val file = FileExt.createFile(downloadPath, apkName)
        val request: Request = Request.Builder().url(apkUrl).build()
        okHttpClient.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                serviceScope.launch(Dispatchers.Main) {
                    error(e.message ?: "下载出错")
                }
            }

            override fun onResponse(call: Call, response: Response) {
                serviceScope.launch(Dispatchers.Main) {
                    val responseBody = response.body
                    if (response.isSuccessful && responseBody != null) {
                        withContext(Dispatchers.IO) {
                            file.writeBytes(responseBody.byteStream().readBytes())
                        }
                    } else {
                        error(response.message)
                    }
                }
            }
        })
    }

    private fun start() {
        val title = resources.getString(R.string.start_download)
        val desc = resources.getString(R.string.start_download_hint)
        DownloadNotificationExt.showNotification(this, smallIcon, title, desc)
        postEvent(UpdateState(UpdateState.Started))
    }

    private fun downloading(max: Long, progress: Long) {
        Timber.i("max: $max --- progress: $progress")
        val title = resources.getString(R.string.start_downloading)
        val curr = (progress * 100.0 / max).toInt()
        val desc = if (curr < 0) "" else "$curr%"
        DownloadNotificationExt.showProgressNotification(
            this, smallIcon, title,
            desc, max.toInt(), progress.toInt()
        )
        postEvent(UpdateState(progress, max))
    }

    private fun done(apk: File) {
        Timber.d("done: 文件已下载至$apk")
        downloadState = false
        val authorities = "$packageName.fileProvider"
        //如果是android Q（api=29）及其以上版本showNotification=false也会发送一个下载完成通知
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val downloadCompleted = resources.getString(R.string.download_completed)
            val clickHint = resources.getString(R.string.click_hint)
            DownloadNotificationExt.showDoneNotification(
                this, smallIcon, downloadCompleted,
                clickHint, authorities, apk
            )
        }
        ApkExt.installApk(this, authorities, apk)
        postEvent(UpdateState(UpdateState.Finished))
        //执行了完成开始释放资源
        releaseResources()
    }

    fun cancel() {
        downloadState = false
        DownloadNotificationExt.cancelNotification(this)
        postEvent(UpdateState(UpdateState.None))
    }

    fun error(e: String) {
        Timber.e("error: $e")
        downloadState = false
        val downloadError = resources.getString(R.string.download_error)
        val conDownloading = resources.getString(R.string.continue_downloading)
        DownloadNotificationExt.showErrorNotification(
            this,
            smallIcon,
            downloadError,
            conDownloading
        )
        postEvent(UpdateState(UpdateState.Failed))
    }

    private fun releaseResources() {
        stopSelf()
        serviceScope.cancel()
    }

    private fun postEvent(data: UpdateState) {
        FlowBus.with<UpdateState>("update").post(serviceScope, data)
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}