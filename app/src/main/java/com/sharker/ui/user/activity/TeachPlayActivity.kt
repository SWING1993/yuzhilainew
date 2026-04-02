package com.sharker.ui.user.activity

import android.content.Context
import android.content.Intent
import android.text.TextUtils
import android.view.View
import com.common.anko.dimension_radio
import com.sharker.base.BaseKActivity
import com.sharker.bean.user.TeachInfo

import com.sharker.databinding.ActivityTeachPlayBinding
import com.sharker.ui.lesson.activity.AudioBrowseActivity
import com.sharker.ui.lesson.activity.VideoCourseActivity

import com.sharker.ui.user.dialog.VideoDialogFragment
import com.sharker.util.AppUtil
import com.sharker.util.ToastUtils
import com.sharker.util.immersive
import com.sharker.video.controller.VodController
import com.sharker.video.view.GestureView
import com.sharker.viewmodel.AlbumDetailViewModel
import com.sharker.viewmodel.MediaItemViewModel
import com.sharker.viewmodel.SelfModel
import com.sharker.voice.notInPlayState
import org.koin.android.ext.android.get
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf
import xyz.doikki.videoplayer.player.BaseVideoView
import xyz.doikki.videoplayer.player.ProgressManager
import java.math.BigDecimal

class TeachPlayActivity : BaseKActivity() {
    private val binding by lazy { ActivityTeachPlayBinding.inflate(layoutInflater) }

    private val viewModel by viewModel<AlbumDetailViewModel>()
    private val mediaViewModel by viewModel<MediaItemViewModel> { parametersOf(false) }

    var teachInfo: TeachInfo? = null
    private val controller by lazy { VodController(this@TeachPlayActivity) }
    private var videoDialog: VideoDialogFragment? = null

    companion object {
        fun launch(context: Context, teachInfo: TeachInfo) {
            val intent = Intent(context, TeachPlayActivity::class.java).apply {
                putExtra("teachInfo", teachInfo) // 将 User 对象序列化到 Intent
            }
            context.startActivity(intent)
        }
    }


    override fun getLayoutId(): View {
        return binding.root
    }

    override fun initView() {
        immersive(darkMode = true)
        binding.topBar.setNavigationOnClickListener {
            onBackPressed()
        }
        if (mediaViewModel.mediaPlayState.value?.notInPlayState == false) {
            mediaViewModel.stop()
        }

        teachInfo = intent.getSerializableExtra("teachInfo") as? TeachInfo
        initPlayer()
        if (teachInfo != null) {
            binding.videoView.dimension_radio = teachInfo?.scale.toString()
            binding.tvTeachTitle.text = teachInfo?.subject ?: ""
            if (TextUtils.isEmpty(teachInfo?.password)) {
                if (!teachInfo?.vodPlayInfo?.sdPlayUrl.isNullOrEmpty()) {
                    binding.videoView.setUrl(teachInfo?.vodPlayInfo?.sdPlayUrl)
                    binding.videoView.start()

                } else {
                    ToastUtils.show(this@TeachPlayActivity, "播放地址错误")
                }
            } else {
                if (videoDialog == null) {
                    videoDialog = get()
                }
                videoDialog?.show(supportFragmentManager)
                videoDialog?.setCloseListener {
                    finish()
                }
                videoDialog?.setPasswordListener {
                    if (it == teachInfo?.password) {
                        videoDialog?.dismiss()
                        if (!teachInfo?.vodPlayInfo?.sdPlayUrl.isNullOrEmpty()) {

                            binding.videoView.setUrl(teachInfo?.vodPlayInfo?.sdPlayUrl)
                            binding.videoView.start()

                        } else {
                            ToastUtils.show(this@TeachPlayActivity, "播放地址错误")
                        }

                    } else {
                        ToastUtils.show(this@TeachPlayActivity, "密码错误,请重新输入")
                    }
                }
            }

        }
    }

    private fun initPlayer() {
        controller?.setVisibilityBack()
        controller?.setEnableOrientation(true)
        controller?.addControlComponent(GestureView(this))
        controller?.setOnVodCallback(object : VodController.OnVodCallback {
            override fun startLastRecord() {
                viewModel.getLastPlayPosition()
            }

//            override fun screenCost() {
//                viewModel.loadObserver.value?.doOnSuccessWithValue { album ->
//                    if (!album.accessPermission) {
//                        ToastUtils.show(this@VideoCourseActivity, "投屏功能需要会员权限")
//                        return@doOnSuccessWithValue
//                    }
//                    val data = album.courseList.mapNotNull { it.vodPlayInfo.sdPlayUrl } as ArrayList
//                    val index = album.courseList.indexOfFirst {
//                        it.courseId == viewModel.browseObserver.value?.courseId
//                    }
//                    mScreenCostFragment?.show(supportFragmentManager, data, index)
//                }
//            }

            override fun toAudio() {
                controller?.hide()
                teachInfo?.let {
                    mediaViewModel.assignPlayData(it)
                }
                mediaViewModel.togglePlay(
                    teachInfo?.vodPlayInfo?.sdPlayUrl, binding.videoView.currentPosition
                )
                AudioBrowseActivity.launch(this@TeachPlayActivity)
                finish()
                //      }
            }

            override fun toShare() {
                controller?.hide()
                //  mShareDialogFragment!!.show(supportFragmentManager)
            }

            override fun onCompleted() {
                viewModel.setBroadcast(VideoCourseActivity.REQUEST_NEXT)
            }

            override fun onProgressChanged(duration: Int, position: Int) {
                if (duration != 0) {
                    viewModel.setBroadcast(
                        VideoCourseActivity.REQUEST_PROGRESS, position.toFloat() / duration
                    )
                }
            }
        })
   //     binding.videoView.setScreenScaleType(BaseVideoView.SCREEN_SCALE_16_9)

        controller?.setThumb(AppUtil.unitUrl(teachInfo?.cover))
        binding.videoView.setVideoController(controller)
        binding.videoView.setProgressManager(object : ProgressManager() {
            override fun saveProgress(url: String?, progress: Long) {
                viewModel.loadObserver.value?.doOnSuccessWithValue { album ->
                    val saveObj = album.courseList.find { it.vodPlayInfo.sdPlayUrl == url }
                    if (saveObj != null) {
                        val duration = saveObj.vodPlayInfo.duration * 1000
                        if (duration == 0F) return@doOnSuccessWithValue
                        val percent: Float = BigDecimal(progress.toDouble() / duration).setScale(
                            2, BigDecimal.ROUND_HALF_UP
                        ).toFloat()
                        if (percent - saveObj.coursePlayProgress < 0.05) return@doOnSuccessWithValue
                        viewModel.reportProgress(if (percent > 0.95) 1F else percent)
                    }
                }
            }

            override fun getSavedProgress(url: String?): Long {
                val current = viewModel.browseObserver.value
                val progress = current?.coursePlayProgress ?: 0F
                return if (progress > 0.95) {
                    0L
                } else {
                    val duration = (current?.vodPlayInfo?.duration ?: 0F) * 1000
                    (progress * duration).toLong()
                }
            }
        })
    }

    override fun onDestroy() {
        binding.videoView.release()
        super.onDestroy()
    }
}