package com.sharker.ui.main;

import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;
import com.sharker.http.RetrofitFactory;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class UpdatePresenter extends BasePresenter<UpdateContract.View> implements UpdateContract.Presenter {

    public UpdatePresenter(UpdateContract.View view) {
        super(view);
    }

    @Override
    public void check(FragmentActivity activity) {
        RetrofitFactory.getInstance().getApiService()
                .checkUpdate()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(appUpdateBaseEntity -> getView().checkData(appUpdateBaseEntity.getResult()),
                        throwable -> {

                        });
    }
}
