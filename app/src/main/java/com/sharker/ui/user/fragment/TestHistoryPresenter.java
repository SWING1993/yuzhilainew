package com.sharker.ui.user.fragment;

import android.text.TextUtils;

import androidx.fragment.app.Fragment;

import com.sharker.base.BasePresenter;
import com.sharker.bean.BaseEntity;
import com.sharker.bean.course.CourseTestHistory;
import com.sharker.bean.user.LiveTestHistory;
import com.sharker.http.RetrofitFactory;
import com.sharker.http.ServerRefusedException;

import java.util.List;

import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class TestHistoryPresenter extends BasePresenter<TestHistoryContract.View> implements TestHistoryContract.Presenter {

    public TestHistoryPresenter(TestHistoryContract.View view) {
        super(view);
    }

    @Override
    public void getLiveTest(Fragment fragment, String userId) {
        Observable<BaseEntity<List<LiveTestHistory>>> observable;
        if (TextUtils.isEmpty(userId)) {
            observable = RetrofitFactory.getInstance().getApiService()
                    .getLiveTest();
        } else {
            observable = RetrofitFactory.getInstance().getApiService()
                    .getLiveTest(userId);
        }
        observable.compose(handleGlobalError(fragment.getActivity()))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(fragment))
                .subscribe(baseEntity -> getView().getLiveSuccess(baseEntity.getResult()),
                        throwable -> {
                            if (throwable instanceof ServerRefusedException) {
                                getView().getLiveFailure(0, throwable.getMessage());
                            } else {
                                getView().getLiveFailure(-1, throwable.getMessage());
                            }
                        });
    }

    @Override
    public void getCourseTest(Fragment fragment, String userId) {
        Observable<BaseEntity<List<CourseTestHistory>>> observable;
        if (TextUtils.isEmpty(userId)) {
            observable = RetrofitFactory.getInstance().getApiService()
                    .getAlbumTest();
        } else {
            observable = RetrofitFactory.getInstance().getApiService()
                    .getAlbumTest(userId);
        }
        observable.compose(handleGlobalError(fragment.getActivity()))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(fragment))
                .subscribe(baseEntity -> getView().getCourseSuccess(baseEntity.getResult()),
                        throwable -> {
                            if (throwable instanceof ServerRefusedException) {
                                getView().getCourseFailure(0, throwable.getMessage());
                            } else {
                                getView().getCourseFailure(-1, throwable.getMessage());
                            }
                        });
    }
}
