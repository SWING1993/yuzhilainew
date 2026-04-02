package com.sharker.app

import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import com.alibaba.sdk.android.feedback.impl.FeedbackAPI
import com.alibaba.sdk.android.push.CloudPushService
import com.alibaba.sdk.android.push.CommonCallback
import com.alibaba.sdk.android.push.noonesdk.PushServiceFactory
import com.alibaba.sdk.android.push.register.MiPushRegister
import com.common.anko.dp
import com.microquation.linkedme.android.LinkedME
import com.sharker.BuildConfig
import com.sharker.R
import com.sharker.di.appModules
import com.sharker.service.AliyunPushService
import com.sharker.ui.main.MainActivity
import com.sharker.ui.main.MiddleActivity
import com.sharker.util.IMUtil.addIMCallback
import com.sharker.util.IMUtil.defaultInit
import com.sharker.util.PermissionManager
import com.sharker.util.PermissionUtils
import com.sharker.util.StatusBarUtil
import com.sharker.util.ToastUtils
import com.sharker.video.ExoMediaPlayerFactory
import com.tencent.bugly.crashreport.CrashReport
import com.tencent.imsdk.v2.V2TIMSDKListener
import com.tencent.mmkv.MMKV
import com.tencent.mmkv.MMKVLogLevel
import com.umeng.analytics.MobclickAgent
import com.umeng.commonsdk.UMConfigure
import com.umeng.socialize.PlatformConfig
import com.umeng.socialize.UmengTool
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.androidx.fragment.koin.fragmentFactory
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import timber.log.Timber
import xyz.doikki.videoplayer.player.VideoViewConfig
import xyz.doikki.videoplayer.player.VideoViewManager
import xyz.doikki.videoplayer.render.TextureRenderViewFactory


/**
 * @description:
 * @author:  79120
 * @date :   2022/6/8 15:37
 */
object ThirdSdkInitializer {

    @JvmStatic
    fun initPreviewLoad(context: Context) {
        PushServiceFactory.init(context)
        UMConfigure.preInit(context, Constant.UM_APP_KEY, "umeng")
        MMKV.initialize(context, MMKVLogLevel.LevelNone)
        initInject(context)
        plant()
        initVideoSDK()
        initIMSdk(context)
    }

    @JvmStatic
    fun initPrivateLoad(context: Context) {

        initPushService(context)
        MiPushRegister.register(context, "2882303761517595840", "5151759520840")
        initUMConfig(context)
        //x5内核初始化接口
//        QbSdk.initX5Environment(context, null)
        CrashReport.initCrashReport(context, BUGLY_APPID, BuildConfig.DEBUG)
        initFeedbackService()
        initLinked(context)
    }

    @JvmStatic
    private fun initInject(context: Context) {
        startKoin {
            androidLogger(Level.NONE)
            androidContext(context)
            fragmentFactory()
            modules(appModules.toList())
        }
    }

    @JvmStatic
    private fun initVideoSDK() {
        VideoViewManager.setConfig(
            VideoViewConfig.newBuilder()
                .setPlayerFactory(ExoMediaPlayerFactory.create())
                .setRenderViewFactory(TextureRenderViewFactory.create())
                .setEnableAudioFocus(true)
                .setLogEnabled(BuildConfig.DEBUG)
                .build()
        )
    }

    @JvmStatic
    private fun plant() {
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
    }

    @JvmStatic
    private fun initIMSdk(context: Context) {
        defaultInit(context)
        addIMCallback(object : V2TIMSDKListener() {
            override fun onKickedOffline() {
                ToastUtils.show(context, "被挤下线，您的账号已在别的设备登录")
                logout(context)
            }

            override fun onUserSigExpired() {
                ToastUtils.show(context, "用户信息过期，需要重新登录")
                logout(context)
            }
        })

    }

    @JvmStatic
    private fun logout(context: Context) {
        val intent = Intent(context, MainActivity::class.java)
        intent.putExtra(Constant.KEY_LOG, Constant.LOGOUT)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        context.startActivity(intent)
    }

    /**
     * 初始化深度链接
     */
    @JvmStatic
    private fun initLinked(context: Context) {
        LinkedME.getInstance(context, Constant.LINKED_KEY)
        if (BuildConfig.DEBUG) {
            LinkedME.getInstance().setDebug()
        }
        LinkedME.getInstance().setImmediate(false)
        LinkedME.getInstance().setPrivacyStatus(PersistentStorage.privacyShow)
        LinkedME.getInstance().setHandleActivity(MiddleActivity::class.java.name)
    }

    @JvmStatic
    private fun initUMConfig(context: Context) {
        PlatformConfig.setWeixin(Constant.WX_APP_ID, Constant.WX_APP_SECRET)
        PlatformConfig.setWXFileProvider(PROVIDER)
        //   PlatformConfig.setQQZone(Constant.QQ_APP_ID, Constant.QQ_APP_SECRET);
        UMConfigure.init(context, Constant.UM_APP_KEY, "umeng", UMConfigure.DEVICE_TYPE_PHONE, null)
        UMConfigure.setLogEnabled(BuildConfig.DEBUG)
        MobclickAgent.setPageCollectionMode(MobclickAgent.PageMode.AUTO)
    }

    /**
     * 初始化移动反馈
     */
    @JvmStatic
    private fun initFeedbackService() {
        FeedbackAPI.setLogEnabled(BuildConfig.DEBUG)
        FeedbackAPI.init(App.getInstance(), Constant.ALI_KEY, Constant.ALI_SECRET)
        FeedbackAPI.setActivityCallback { activity: Activity? ->
            StatusBarUtil.setTranslucent(activity, 0)
            StatusBarUtil.setLightMode(activity)
        }
        FeedbackAPI.setTranslucent(true)
        FeedbackAPI.setBackIcon(R.mipmap.ic_back_grey)
        FeedbackAPI.setHistoryTextSize(14F)
        FeedbackAPI.setTitleBarHeight(50.dp)
        FeedbackAPI.setPermissionInterrupt(
            FeedbackAPI.ACTION_CAMERA
        ) { context, action, permissions, callback ->

            PermissionUtils.showDialog(context, "相机", "拍照问题进行反馈", callback)
        }

        FeedbackAPI.setPermissionInterrupt(
            FeedbackAPI.ACTION_ALBUM
        ) { context, action, permissions, callback ->

            PermissionUtils.showDialog(context, "相册", "选择问题照片进行反馈", callback)
        }

    }

    /**
     * 初始化云推送通道
     */
    @JvmStatic
    private fun initPushService(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mNotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            val mChannel = NotificationChannel(
                Constant.NOTIFICATION_CHANNEL_ID,
                Constant.NOTIFICATION_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            )
            mChannel.description = "yuzhilai"
            mChannel.enableLights(true)
            mChannel.lightColor = Color.WHITE
            mChannel.enableVibration(true)
            mChannel.vibrationPattern = longArrayOf(100, 200, 300, 400, 500, 400, 300, 200, 400)
            mNotificationManager?.createNotificationChannel(mChannel)
        }
        val pushService = PushServiceFactory.getCloudPushService()
//        pushService.setDebug(BuildConfig.DEBUG)
//        //仅适用于Debug包，正式包不需要此行
//        pushService.setLogLevel(CloudPushService.LOG_DEBUG)
        pushService.setPushIntentService(AliyunPushService::class.java)
        pushService.register(context, object : CommonCallback {
            override fun onSuccess(s: String) {
                Timber.d("init cloudchannel success " + pushService.deviceId)
            }

            override fun onFailed(s: String, s1: String) {
                Timber.d("init cloudchannel failed -- errorcode:$s -- errorMessage:$s1")
            }
        })
    }

    const val PROVIDER = "com.sharker.fileProvider"
    const val BUGLY_APPID = "307ad9f650"
}