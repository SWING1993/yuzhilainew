package com.sharker.ui.lesson.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;
import com.sharker.bean.BaseEntity;
import com.sharker.http.CommonSubscriber;
import com.sharker.http.RetrofitFactory;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class ShortCoursePresenter extends BasePresenter<ShortCourseContract.View> implements ShortCourseContract.Presenter {

    public ShortCoursePresenter(ShortCourseContract.View view) {
        super(view);
    }

    @Override
    public void getCourseData(FragmentActivity activity, int pageNo, int pageSize) {
        RetrofitFactory.getInstance().getApiService()
                .getShortVideo(pageNo, pageSize)
                .compose(handleGlobalError(activity))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(pageDataBaseEntity -> getView().getDataSuccess(pageDataBaseEntity.getResult().getRecords()),
                        throwable -> getView().getFail());
    }

    @Override
    public void collect(FragmentActivity activity, int albumId, int position) {
        RetrofitFactory.getInstance().getApiService()
                .collectShortVideo(albumId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(new CommonSubscriber<BaseEntity>() {
                    @Override
                    public void onSuccess(BaseEntity entity) {
                        getView().collectSuccess(entity.getMsg(), position);
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().collectFail(message);
                    }
                });
    }

    @Override
    public void report(FragmentActivity activity, int shortVideoId) {
        RetrofitFactory.getInstance().getApiService()
                .reportHistory(shortVideoId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(new CommonSubscriber<BaseEntity>() {
                    @Override
                    public void onSuccess(BaseEntity entity) {
                    }

                    @Override
                    public void onError(int code, String message) {

                    }
                });
    }
}
