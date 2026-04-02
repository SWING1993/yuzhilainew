package com.sharker.ui.user.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;
import com.sharker.http.RetrofitFactory;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class ApplyForAgentPresenter extends BasePresenter<ApplyForAgentContract.View> implements ApplyForAgentContract.Presenter {

    public ApplyForAgentPresenter(ApplyForAgentContract.View view) {
        super(view);
    }


    @Override
    public void apply(FragmentActivity activity) {
        RetrofitFactory.getInstance().getApiService()
                .applyForAgent()
                .compose(handleGlobalError(activity))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(baseEntity -> getView().applySuccess(),
                        throwable -> getView().applyFailure());
    }

    @Override
    public void cancelApply(FragmentActivity activity) {
        RetrofitFactory.getInstance().getApiService()
                .cancelApplyForAgent()
                .compose(handleGlobalError(activity))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(baseEntity -> getView().cancelSuccess(),
                        throwable -> getView().cancelFailure(throwable.getMessage()));
    }
}
