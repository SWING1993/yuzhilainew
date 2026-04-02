package com.sharker.ui.lesson.fragment;

import androidx.fragment.app.Fragment;

import com.sharker.base.BasePresenter;
import com.sharker.bean.BaseEntity;
import com.sharker.bean.PageData;
import com.sharker.bean.course.AlbumPlayHistory;
import com.sharker.http.CommonSubscriber;
import com.sharker.http.RetrofitFactory;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class CoursePlayPresenter extends BasePresenter<CoursePlayContract.View> implements CoursePlayContract.Presenter {

    public CoursePlayPresenter(CoursePlayContract.View view) {
        super(view);
    }

    @Override
    public void getProgress(Fragment fragment, int pageNo, int pageSize) {
        RetrofitFactory.getInstance().getApiService()
                .getProgress(String.valueOf(pageNo), String.valueOf(pageSize))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(fragment))
                .subscribe(new CommonSubscriber<BaseEntity<PageData<AlbumPlayHistory>>>() {
                    @Override
                    public void onSuccess(BaseEntity<PageData<AlbumPlayHistory>> pageDataBaseEntity) {
                        getView().getDataSuccess(pageDataBaseEntity.getResult().getRecords());
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().getDataFailure(code, message);
                    }
                });
    }
}
