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
 * @date :   2021/7/28 15:48
 */
public class BeauticianPresenter extends BasePresenter<BeauticianContract.View> implements BeauticianContract.Presenter {

    public BeauticianPresenter(BeauticianContract.View view) {
        super(view);
    }


    @Override
    public void getStuffList(Fragment fragment, int shopId) {
        RetrofitFactory.getInstance().getApiService()
                .getStaffList(shopId)
                .compose(handleGlobalError(fragment.getActivity()))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(fragment))
                .subscribe(baseEntity -> getView().getListSuccess(baseEntity.getResult()),
                        throwable -> {
                            if (throwable instanceof ServerRefusedException) {
                                getView().getListFailure(0, throwable.getMessage());
                            } else {
                                getView().getListFailure(-1, throwable.getMessage());
                            }
                        });
    }

    @Override
    public void getBeautician(Fragment fragment, int shopId, int stuff, int year, Integer month) {
        RetrofitFactory.getInstance().getApiService()
                .getStaffData(shopId, stuff, year, month)
                .compose(handleGlobalError(fragment.getActivity()))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(fragment))
                .subscribe(baseEntity -> getView().getBeauticianSuccess(baseEntity.getResult()),
                        throwable -> {
                            if (throwable instanceof ServerRefusedException) {
                                getView().getFailure(0, throwable.getMessage());
                            } else {
                                getView().getFailure(-1, throwable.getMessage());
                            }
                        });
    }
}
