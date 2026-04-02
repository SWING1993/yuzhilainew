package com.sharker.ui.lesson.fragment;

import androidx.fragment.app.Fragment;

import com.sharker.base.BasePresenter;
import com.sharker.bean.BaseEntity;
import com.sharker.bean.ConsultCaseData;
import com.sharker.bean.PageData;
import com.sharker.http.CommonSubscriber;
import com.sharker.http.RetrofitFactory;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class ConsultCasePlayPresenter extends BasePresenter<ConsultCasePlayContract.View> implements ConsultCasePlayContract.Presenter {

    public ConsultCasePlayPresenter(ConsultCasePlayContract.View view) {
        super(view);
    }

    @Override
    public void getProgress(Fragment fragment, int pageNo, int pageSize) {
        RetrofitFactory.getInstance().getApiService()
                .getConsultCaseHistory(pageNo, pageSize)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(fragment))
                .subscribe(new CommonSubscriber<BaseEntity<PageData<ConsultCaseData>>>() {
                    @Override
                    public void onSuccess(BaseEntity<PageData<ConsultCaseData>> listBaseEntity) {
                        getView().getDataSuccess(listBaseEntity.getResult().getRecords());
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().getFailure(message);
                    }
                });
    }
}
