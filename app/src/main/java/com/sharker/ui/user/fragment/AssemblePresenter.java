package com.sharker.ui.user.fragment;

import androidx.fragment.app.Fragment;

import com.sharker.base.BasePresenter;
import com.sharker.http.RetrofitFactory;
import com.sharker.http.ServerRefusedException;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class AssemblePresenter extends BasePresenter<AssembleContract.View> implements AssembleContract.Presenter {

    AssemblePresenter(AssembleContract.View view) {
        super(view);
    }

    @Override
    public void getAssembleData(Fragment fragment, int orderStatus) {
        RetrofitFactory.getInstance().getApiService()
                .assembleList(orderStatus)
                .compose(handleGlobalError(fragment.getActivity()))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(fragment))
                .subscribe(baseEntity -> getView().getSuccess(baseEntity.getResult()),
                        throwable -> {
                            if (throwable instanceof ServerRefusedException) {
                                getView().getFailure(0, throwable.getMessage());
                            } else {
                                getView().getFailure(-1, throwable.getMessage());
                            }
                        });
    }
}
