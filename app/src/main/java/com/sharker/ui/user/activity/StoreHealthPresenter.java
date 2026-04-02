package com.sharker.ui.user.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;
import com.sharker.http.RetrofitFactory;
import com.sharker.http.ServerRefusedException;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

/**
 * @description:
 * @author: 79120
 * @date :   2021/7/30 17:09
 */
public class StoreHealthPresenter extends BasePresenter<StoreHealthContract.View> implements StoreHealthContract.Presenter {

    public StoreHealthPresenter(StoreHealthContract.View view) {
        super(view);
    }

    @Override
    public void getHealth(FragmentActivity activity, int shopId, int year, Integer month) {
        RetrofitFactory.getInstance().getApiService()
                .getHealth(shopId, year, month)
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

}
