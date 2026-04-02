package com.sharker.app;

import android.annotation.SuppressLint;
import android.app.Application;

/**
 * Created by Wanghg
 * on 2019/6/13
 */
@SuppressLint("Registered")
public class App extends Application {

    private static App instance;

    public static App getInstance() {
        return instance;
    }

//    /*
//     * 当前活动的Activity集合
//     */
//    private LinkedList<Activity> activeActivities;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
//        startStrictMode();
        ThirdSdkInitializer.initPreviewLoad(getApplicationContext());
        /*
         * 隐私协议未获取用户同意前不进行任何初始化操作
         */
        if (PersistentStorage.INSTANCE.getPrivacyShow()) {
            ThirdSdkInitializer.initPrivateLoad(getApplicationContext());
        }
    }


//    /**
//     * 开启严苛模式，当代码有违规操作时，可以通过Logcat或崩溃的方式提醒我们
//     */
//    private void startStrictMode() {
//        if (BuildConfig.DEBUG) { //一定要在Debug模式下使用，避免在生产环境中发生不必要的奔溃和日志输出
//            //线程检测策略
//            StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder()
//                    .detectDiskReads()  //检测主线程磁盘读取操作
//                    .detectDiskWrites() //检测主线程磁盘写入操作
//                    .detectNetwork() //检测主线程网络请求操作
//                    .penaltyLog() //违规操作以log形式输出
//                    .build());
//
//            //虚拟机检测策略
//            StrictMode.setVmPolicy(new StrictMode.VmPolicy.Builder()
//                    .detectLeakedSqlLiteObjects() //检测SqlLite泄漏
//                    .detectLeakedClosableObjects() //检测未关闭的closable对象泄漏
//                    .penaltyDeath() //发生违规操作时，直接奔溃
//                    .build());
//        }
//    }


//    /**
//     * RxJava2 当取消订阅后(dispose())，RxJava抛出的异常后续无法接收(此时后台线程仍在跑，可能会抛出IO等异常),全部由RxJavaPlugin接收，需要提前设置ErrorHandler
//     * 详情：http://engineering.rallyhealth.com/mobile/rxjava/reactive/2017/03/15/migrating-to-rxjava-2.html#Error Handling
//     * 初始化RxJava回收执行的周期
//     *
//     * @see io.reactivex.internal.schedulers.SchedulerPoolFactory
//     */
//    private void setRxJavaErrorHandler() {
//        RxJavaPlugins.setErrorHandler(Timber::d);
//    }


//    /**
//     * 监听应用打开和关闭新页面/应用切换到后台
//     */
//    private void initBackgroundCallBack() {
//        activeActivities = new LinkedList<>();
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.ICE_CREAM_SANDWICH) {
//            CustomActivityLifeCycleObserver activityLifeCycleObserver = new CustomActivityLifeCycleObserver();
//            unregisterActivityLifecycleCallbacks(activityLifeCycleObserver);
//            registerActivityLifecycleCallbacks(activityLifeCycleObserver);
//        }
//    }

//    /**
//     * 退出应用时会先清除所有Activity安全杀死进程
//     */
//    public void exitApp() {
//        if (SophixStubApplication.HOTFIX_NEED_RESTART) {
//            SophixStubApplication.HOTFIX_NEED_RESTART = false;
//            SophixManager.getInstance().killProcessSafely();
//        }
//    }

//    public boolean isInBackground() {
//        return isInBackground;
//    }
//
//    public void setInBackground(boolean inBackground) {
//        isInBackground = inBackground;
//    }
//
//    @TargetApi(Build.VERSION_CODES.ICE_CREAM_SANDWICH)
//    private class CustomActivityLifeCycleObserver implements ActivityLifecycleCallbacks {
//
//        private int activityCount = 0;
//        private int activityInstanceCount = 0;
//
//        @Override
//        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
//            activityInstanceCount++;
//            if (!activeActivities.contains(activity)) {
//                activeActivities.add(activity);
//            }
//        }
//
//        @Override
//        public void onActivityStarted(Activity activity) {
//            activityCount++;
//        }
//
//        @Override
//        public void onActivityResumed(Activity activity) {
//        }
//
//        @Override
//        public void onActivityPaused(Activity activity) {
//
//        }
//
//        @Override
//        public void onActivityStopped(Activity activity) {
//            activityCount--;
//            if (activityCount < 1) {
//                isInBackground = true;
//                if (SophixStubApplication.HOTFIX_NEED_RESTART) {
//                    SophixManager.getInstance().killProcessSafely();
//                }
//            }
//        }
//
//        @Override
//        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
//
//        }
//
//        @Override
//        public void onActivityDestroyed(Activity activity) {
//            activityInstanceCount--;
//            if (activityInstanceCount < 1) {
//                isInBackground = false;
//            }
//            activeActivities.remove(activity);
//        }
//    }
}
