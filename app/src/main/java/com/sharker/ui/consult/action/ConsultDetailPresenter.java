package com.sharker.ui.consult.action;

import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;
import com.sharker.bean.BaseEntity;
import com.sharker.http.CommonSubscriber;
import com.sharker.http.RetrofitFactory;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class ConsultDetailPresenter extends BasePresenter<ConsultDetailContract.View> implements
        ConsultDetailContract.Presenter {

    ConsultDetailPresenter(ConsultDetailContract.View view) {
        super(view);
    }

    @Override
    public void collect(FragmentActivity activity, String caseId) {
        RetrofitFactory.getInstance().getApiService()
                .collectConsult(caseId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(new CommonSubscriber<BaseEntity>() {

                    @Override
                    public void onSuccess(BaseEntity entity) {
                        getView().collectSuccess();
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().collectFail(message);
                    }
                });
    }

    @Override
    public void detail(FragmentActivity activity, String caseId) {
        RetrofitFactory.getInstance().getApiService()
                .consultInfo(caseId)
                .compose(handleGlobalError(activity))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(consultCaseBaseEntity -> getView().getSuccess(consultCaseBaseEntity.getResult()),
                        throwable -> getView().getFail());
    }
}
