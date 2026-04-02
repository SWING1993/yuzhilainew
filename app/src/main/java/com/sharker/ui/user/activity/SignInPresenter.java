package com.sharker.ui.user.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;
import com.sharker.http.RetrofitFactory;
import com.sharker.http.ServerRefusedException;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class SignInPresenter extends BasePresenter<SignInContract.View> implements SignInContract.Presenter {

    public SignInPresenter(SignInContract.View view) {
        super(view);
    }

    @Override
    public void getSign(FragmentActivity activity) {
        RetrofitFactory.getInstance().getApiService()
                .getSign()
                .compose(handleGlobalError(activity))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(signDataBaseEntity -> getView().getSuccess(signDataBaseEntity.getResult()),
                        throwable -> {
                            if (throwable instanceof ServerRefusedException) {
                                getView().getFailure(0, throwable.getMessage());
                            } else {
                                getView().getFailure(-1, throwable.getMessage());
                            }
                        });
    }

    @Override
    public void sign(FragmentActivity activity) {
        RetrofitFactory.getInstance().getApiService()
                .sign()
                .compose(handleGlobalError(activity))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(baseEntity -> getView().signSuccess(),
                        throwable -> getView().signFail());
    }
}
