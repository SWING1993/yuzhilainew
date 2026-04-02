package com.sharker.ui.lesson.activity;

import android.widget.Toast;

import androidx.collection.ArrayMap;
import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;
import com.sharker.bean.BaseEntity;
import com.sharker.http.CommonSubscriber;
import com.sharker.http.RetrofitFactory;

import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class CoursePresenter extends BasePresenter<CourseContract.View> implements CourseContract.Presenter {

    public CoursePresenter(CourseContract.View view) {
        super(view);
    }

    @Override
    public void getCourseData(FragmentActivity activity, String albumId) {
        RetrofitFactory.getInstance().getApiService()
                .getCourseData(albumId)
                .compose(handleGlobalError(activity))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(albumBaseEntity -> getView().getDataSuccess(albumBaseEntity.getResult()),
                        throwable -> {
                            getView().getDataFailure();
                            Toast.makeText(activity, throwable.getMessage(), Toast.LENGTH_SHORT).show();
                        });
    }

    @Override
    public void collect(FragmentActivity activity, String albumId) {
        RetrofitFactory.getInstance().getApiService()
                .collect(albumId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(new CommonSubscriber<BaseEntity>() {
                    @Override
                    public void onSuccess(BaseEntity entity) {
                        getView().collectSuccess(entity.getMsg());
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().collectFail(message);
                    }
                });
    }

    @Override
    public void reportProgress(FragmentActivity activity, String id, float progress) {
        Map<String, Object> map = new ArrayMap<>();
        map.put("courseId", id);
        map.put("courseProgress", progress);
        RetrofitFactory.getInstance().getApiService()
                .reportProgress(map)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(baseBean -> {

                        },
                        throwable -> {

                        });
    }

    @Override
    public void reportStay(FragmentActivity activity, String albumId, int time) {
        Map<String, Object> map = new ArrayMap<>();
        map.put("albumId", albumId);
        map.put("staySeconds", time);
        RetrofitFactory.getInstance().getApiService()
                .reportStay(map)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(baseBean -> {

                        },
                        throwable -> {

                        });
    }

}
