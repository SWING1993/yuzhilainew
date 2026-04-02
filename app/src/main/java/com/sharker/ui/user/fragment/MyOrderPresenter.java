package com.sharker.ui.user.fragment;

import androidx.fragment.app.Fragment;

import com.sharker.base.BasePresenter;
import com.sharker.http.RetrofitFactory;
import com.sharker.http.ServerRefusedException;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class MyOrderPresenter extends BasePresenter<MyOrderContract.View> implements MyOrderContract.Presenter {

    public MyOrderPresenter(MyOrderContract.View view) {
        super(view);
    }

    @Override
    public void getOrder(Fragment fragment, int orderStatus, int pageNo, int pageSize) {
        RetrofitFactory.getInstance().getApiService()
                .getOrder(orderStatus, pageNo, pageSize)
                .compose(handleGlobalError(fragment.getActivity()))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(fragment))
                .subscribe(pageDataBaseEntity -> getView().getSuccess(pageDataBaseEntity.getResult().getRecords()),
                        throwable -> {
                            if (throwable instanceof ServerRefusedException) {
                                getView().getFailure(0, throwable.getMessage());
                            } else {
                                getView().getFailure(-1, throwable.getMessage());
                            }
                        });
    }
}
