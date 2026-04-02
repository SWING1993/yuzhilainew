package com.sharker.ui.main;

import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;
import com.sharker.http.RetrofitFactory;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class MainPresenter extends BasePresenter<MainContract.View> implements MainContract.Presenter {

    public MainPresenter(MainContract.View view) {
        super(view);
    }

    @Override
    public void getUserData(FragmentActivity activity) {
        RetrofitFactory.getInstance().getApiService()
                .getUserData()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(userInfoBaseEntity -> {
                            if (userInfoBaseEntity.getCode() == 1100) {
                                getView().invalidUserInfo();
                            } else if (userInfoBaseEntity.getCode() == 1000) {
                                getView().getUserDataSuccess(userInfoBaseEntity.getResult());
                            }
                        },
                        throwable -> {
                        });
    }

    @Override
    public void notice(FragmentActivity activity) {
        RetrofitFactory.getInstance().getApiService()
                .notice()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(noticeBaseEntity -> getView().noticeSuccess(noticeBaseEntity.getResult()),
                        throwable -> {
                        });
    }
}
