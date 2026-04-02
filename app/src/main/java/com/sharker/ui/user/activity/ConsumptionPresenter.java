package com.sharker.ui.user.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;
import com.sharker.http.RetrofitFactory;
import com.sharker.http.ServerRefusedException;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class ConsumptionPresenter extends BasePresenter<ConsumptionContract.View> implements ConsumptionContract.Presenter {

    public ConsumptionPresenter(ConsumptionContract.View view) {
        super(view);
    }

    @Override
    public void getData(FragmentActivity activity, String userId, String month) {
        RetrofitFactory.getInstance().getApiService()
                .monthlyOrder(userId, month)
                .compose(handleGlobalError(activity))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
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
