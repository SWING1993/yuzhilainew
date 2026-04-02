package com.sharker.ui.lesson.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;
import com.sharker.bean.course.CourseTestHistory;
import com.sharker.http.RetrofitFactory;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class TestSubmitPresenter extends BasePresenter<TestSubmitContract.View> implements TestSubmitContract.Presenter {

    public TestSubmitPresenter(TestSubmitContract.View view) {
        super(view);
    }

    public void submit(FragmentActivity activity, CourseTestHistory history) {
        RetrofitFactory.getInstance().getApiService()
                .saveAlbumTest(history)
                .compose(handleGlobalError(activity))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(pageDataBaseEntity ->
                                getView().submitSuccess(),
                        throwable -> getView().submitFailure());
    }
}
