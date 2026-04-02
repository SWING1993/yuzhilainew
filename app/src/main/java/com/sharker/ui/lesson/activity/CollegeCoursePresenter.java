package com.sharker.ui.lesson.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;
import com.sharker.http.RetrofitFactory;
import com.sharker.http.ServerRefusedException;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class CollegeCoursePresenter extends BasePresenter<CollegeCourseContract.View> implements CollegeCourseContract.Presenter {

    CollegeCoursePresenter(CollegeCourseContract.View view) {
        super(view);
    }

    @Override
    public void getCollegeData(FragmentActivity activity, int albumType) {
        RetrofitFactory.getInstance().getApiService()
                .getCollegeCourse(albumType)
                .compose(handleGlobalError(activity))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(mapBaseEntity -> getView().getDataSuccess(mapBaseEntity.getResult()),
                        throwable -> {
                            if (throwable instanceof ServerRefusedException) {
                                getView().getDataFailure(0, throwable.getMessage());
                            } else {
                                getView().getDataFailure(-1, throwable.getMessage());
                            }
                        });
    }
}
