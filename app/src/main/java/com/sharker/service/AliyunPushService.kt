package com.sharker.service

import android.content.Context
import android.content.Intent
import com.alibaba.sdk.android.push.AliyunMessageIntentService
import com.alibaba.sdk.android.push.notification.CPushMessage
import com.google.gson.Gson
import com.sharker.app.Constant
import com.sharker.bean.*
import com.sharker.http.ApiRepository
import com.sharker.ui.LiveTopicActivity
import com.sharker.ui.lesson.activity.VideoCourseActivity
import com.sharker.ui.live.action.LiveBrowseActivity
import com.sharker.ui.main.H5Activity
import com.sharker.util.CheckLoginUtils
import kotlinx.coroutines.*
import org.koin.android.ext.android.inject
import splitties.intents.start
import timber.log.Timber

/**
 * @description:
 * @author:  79120
 * @date :   2022/5/11 16:58
 */
class AliyunPushService : AliyunMessageIntentService() {
    private val apiRepository by inject<ApiRepository>()
    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.Main + serviceJob)

    override fun onNotificationOpened(
        context: Context?,
        p1: String?,
        p2: String?,
        extraMap: String?
    ) {
        try {
            val pushRedirect: Redirect = Gson().fromJson(extraMap, Redirect::class.java)
            if (CheckLoginUtils.isLogout(context)) {
                return
            }
            if (pushRedirect.redirectType == REDIRECT_ALBUM) {
                VideoCourseActivity.launch(context, pushRedirect.redirectId)
            } else if (pushRedirect.redirectType == REDIRECT_URL) {
                val intent = Intent(context, H5Activity::class.java)
                intent.putExtra(Constant.KEY_URL, pushRedirect.redirectId)
                context?.startActivity(intent)
            } else if (pushRedirect.redirectType == REDIRECT_LIVE) {
                serviceScope.launch(CoroutineExceptionHandler { _, e ->
                    Timber.e(e)
                }) {
                    apiRepository.getLiveColumn(pushRedirect.redirectId.toInt())
                        .doOnSuccessWithValue {
                            if (it.columnId < 0) { //单课
                                if ((it.columnStatus == AVAILABLE_PLAYBACK || it.columnStatus == LIVING)
                                    && (it.columnPrice == 0 || it.purchaseStatus == PURCHASED)
                                ) { //可会看 | 直播中 && 免费 | 已购
                                    try {
                                        LiveBrowseActivity.launch(
                                            context!!,
                                            it.liveList?.get(0)?.liveId
                                        )
                                    } catch (e: Exception) {
                                        Timber.e(e)
                                    }
                                } else {
                                    H5Activity.launch(context, it.columnDescUrl)
                                }
                            } else if (it.columnId > 0) { //是专栏
                                H5Activity.launch(context, it.columnDescUrl)
                            }
                        }
                }

            }else if (pushRedirect.redirectType == REDIRECT_TOPIC) {
                pushRedirect.redirectId.let {
                    context?.  start(LiveTopicActivity) { _, extrasSpec ->
                        this.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        extrasSpec.topicColumnId = it.toInt()
                    }
                }
            }
        } catch (e: Exception) {
            Timber.e(e)
        }
    }

    override fun onNotificationRemoved(p0: Context?, p1: String?) {

    }

    override fun onNotification(
        p0: Context?,
        p1: String?,
        p2: String?,
        p3: MutableMap<String, String>?
    ) {

    }

    override fun onMessage(p0: Context?, p1: CPushMessage?) {

    }

    override fun onNotificationClickedWithNoAction(
        p0: Context?,
        p1: String?,
        p2: String?,
        p3: String?
    ) {

    }

    override fun onNotificationReceivedInApp(
        p0: Context?,
        p1: String?,
        p2: String?,
        p3: MutableMap<String, String>?,
        p4: Int,
        p5: String?,
        p6: String?
    ) {

    }

    override fun onDestroy() {
        serviceJob.cancel()
        super.onDestroy()
    }

}