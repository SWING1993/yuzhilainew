package com.sharker.ui.user.fragment;

import androidx.fragment.app.Fragment;

import com.sharker.base.BasePresenter;
import com.sharker.http.RetrofitFactory;
import com.sharker.http.ServerRefusedException;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

/**
 * @description:
 * @author: 79120
 * @date :   2021/7/28 15:04
 */
public class StorePresenter extends BasePresenter<StoreContract.View> implements StoreContract.Presenter {

    public StorePresenter(StoreContract.View view) {
        super(view);
    }

    @Override
    public void getStoreData(Fragment fragment, int shopId, int year) {
        RetrofitFactory.getInstance().getApiService()
                .getStoreData(shopId, year)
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
