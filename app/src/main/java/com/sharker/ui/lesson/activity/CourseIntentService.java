package com.sharker.ui.lesson.activity;

import android.content.Context;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.collection.ArrayMap;
import androidx.core.app.JobIntentService;

import com.sharker.bean.BaseEntity;
import com.sharker.http.RetrofitFactory;

import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.observers.DisposableObserver;
import io.reactivex.schedulers.Schedulers;

public class CourseIntentService extends JobIntentService {
    private static final String ACTION_FOO = "com.sharker.ui.lesson.activity.action.FOO";
    private static final String ACTION_BAZ = "com.sharker.ui.lesson.activity.action.BAZ";

    private static final String EXTRA_PARAM1 = "com.sharker.ui.lesson.activity.extra.PARAM1";
    private static final String EXTRA_PARAM2 = "com.sharker.ui.lesson.activity.extra.PARAM2";

    private static final int JOB_ID = 1000;

    /**
     * 更新课程停留时间
     */
    public static void enqueueActionFoo(Context context, String albumId, int staySeconds) {
        Intent intent = new Intent(context, CourseIntentService.class);
        intent.setAction(ACTION_FOO);
        intent.putExtra(EXTRA_PARAM1, albumId);
        intent.putExtra(EXTRA_PARAM2, staySeconds);
        enqueueWork(context, CourseIntentService.class, JOB_ID, intent);
    }

    /**
     * 更新课程进度
     */
    public static void enqueueActionBaz(Context context, int courseId, float courseProgress) {
        Intent intent = new Intent(context, CourseIntentService.class);
        intent.setAction(ACTION_BAZ);
        intent.putExtra(EXTRA_PARAM1, courseId);
        intent.putExtra(EXTRA_PARAM2, courseProgress);
        enqueueWork(context, CourseIntentService.class, JOB_ID, intent);
    }

    @Override
    protected void onHandleWork(@NonNull Intent intent) {
        final String action = intent.getAction();
        if (ACTION_FOO.equals(action)) {
            final String param1 = intent.getStringExtra(EXTRA_PARAM1);
            final int param2 = intent.getIntExtra(EXTRA_PARAM2, 0);
            handleActionFoo(param1, param2);
        } else if (ACTION_BAZ.equals(action)) {
            final int param1 = intent.getIntExtra(EXTRA_PARAM1, 0);
            final float param2 = intent.getFloatExtra(EXTRA_PARAM2, 0);
            handleActionBaz(param1, param2);
        }
    }

    /**
     * 更新课程停留时间
     */
    private void handleActionFoo(String param1, int param2) {
        DisposableObserver<BaseEntity> observer = new DisposableObserver<BaseEntity>() {
            @Override
            public void onNext(BaseEntity bean) {

            }

            @Override
            public void onError(Throwable e) {

            }

            @Override
            public void onComplete() {

            }
        };
        Map<String, Object> map = new ArrayMap<>();
        map.put("albumId", param1);
        map.put("staySeconds", param2);
        RetrofitFactory.getInstance().getApiService()
                .reportStay(map)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(observer);
    }

    /**
     * 更新课程进度
     */
    private void handleActionBaz(int param1, float param2) {
        DisposableObserver<BaseEntity> observer = new DisposableObserver<BaseEntity>() {
            @Override
            public void onNext(BaseEntity bean) {

            }

            @Override
            public void onError(Throwable e) {

            }

            @Override
            public void onComplete() {

            }
        };
        Map<String, Object> map = new ArrayMap<>();
        map.put("courseId", param1);
        map.put("courseProgress", param2);
        RetrofitFactory.getInstance().getApiService()
                .reportProgress(map)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(observer);
    }

}
