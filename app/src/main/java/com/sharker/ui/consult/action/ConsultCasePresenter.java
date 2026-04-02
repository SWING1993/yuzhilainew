package com.sharker.ui.consult.action;

import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;
import com.sharker.http.RetrofitFactory;
import com.sharker.http.ServerRefusedException;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class ConsultCasePresenter extends BasePresenter<ConsultCaseContract.View> implements ConsultCaseContract.Presenter {

    ConsultCasePresenter(ConsultCaseContract.View view) {
        super(view);
    }

    @Override
    public void getConsultData(FragmentActivity activity, int pageNo, int pageSize) {
        RetrofitFactory.getInstance().getApiService()
                .consultList(pageNo, pageSize)
                .compose(handleGlobalError(activity))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(pageDataBaseEntity -> getView().getSuccess(pageDataBaseEntity.getResult().getRecords()),
                        throwable -> {
                            if (throwable instanceof ServerRefusedException) {
                                getView().getFail(0, throwable.getMessage());
                            } else {
                                getView().getFail(-1, throwable.getMessage());
                            }
                        });
    }
}
