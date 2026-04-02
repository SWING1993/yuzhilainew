package com.sharker.ui.user.activity;

import androidx.lifecycle.LifecycleOwner;

import com.sharker.base.BasePresenter;
import com.sharker.bean.BaseEntity;
import com.sharker.bean.user.ApplyForAgentResult;
import com.sharker.http.CommonSubscriber;
import com.sharker.http.RetrofitFactory;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class ApplyStatusPresenter extends BasePresenter<ApplyStatusContract.View> implements ApplyStatusContract.Presenter {

    public ApplyStatusPresenter(ApplyStatusContract.View view) {
        super(view);
    }

    @Override
    public void getApplyStatus(LifecycleOwner owner) {
        RetrofitFactory.getInstance().getApiService()
                .applyForAgentResult()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(owner))
                .subscribe(new CommonSubscriber<BaseEntity<ApplyForAgentResult>>() {
                    @Override
                    public void onSuccess(BaseEntity<ApplyForAgentResult> applyForAgentResultBaseEntity) {
                        getView().getSuccess(applyForAgentResultBaseEntity.getResult());
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().getFailure(message);
                    }
                });
    }

}
