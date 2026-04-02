package com.sharker.ui.user.fragment;

import androidx.fragment.app.Fragment;

import com.sharker.base.BasePresenter;
import com.sharker.bean.BaseEntity;
import com.sharker.bean.ConsultCaseData;
import com.sharker.bean.PageData;
import com.sharker.http.CommonSubscriber;
import com.sharker.http.RetrofitFactory;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class ConsultCaseCollectPresenter extends BasePresenter<ConsultCaseCollectContract.View> implements ConsultCaseCollectContract.Presenter {

    public ConsultCaseCollectPresenter(ConsultCaseCollectContract.View view) {
        super(view);
    }

    @Override
    public void getCollect(Fragment fragment, int pageNo, int pageSize) {
        RetrofitFactory.getInstance().getApiService()
                .getConsultCaseCollect(pageNo, pageSize)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(fragment))
                .subscribe(new CommonSubscriber<BaseEntity<PageData<ConsultCaseData>>>() {

                    @Override
                    public void onSuccess(BaseEntity<PageData<ConsultCaseData>> pageDataBaseEntity) {
                        getView().getDataSuccess(pageDataBaseEntity.getResult().getRecords());
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().getDataFailure(code, message);
                    }

                });
    }
}
