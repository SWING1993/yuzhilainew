package com.sharker.ui.user.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;
import com.sharker.bean.ApiResult;
import com.sharker.bean.BaseEntity;
import com.sharker.bean.LiveColumnData;
import com.sharker.bean.PageData;
import com.sharker.bean.user.Message;
import com.sharker.bean.user.PushMessage;
import com.sharker.http.CommonSubscriber;
import com.sharker.http.RetrofitFactory;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class MessagePresenter extends BasePresenter<MessageContract.View> implements MessageContract.Presenter {

    public MessagePresenter(MessageContract.View view) {
        super(view);
    }

    @Override
    public void getMessage(FragmentActivity activity, int pageNo, int pageSize) {
        RetrofitFactory.getInstance().getApiService()
                .getPush(String.valueOf(pageNo), String.valueOf(pageSize))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(new CommonSubscriber<BaseEntity<PageData<PushMessage>>>() {
                    @Override
                    public void onSuccess(BaseEntity<PageData<PushMessage>> pageDataBaseEntity) {
                        getView().getSuccess(pageDataBaseEntity.getResult().getRecords());
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().getFailure(code, message);
                    }
                });
    }


    @Override
    public void getLive(FragmentActivity activity, String redirectId) {
        RetrofitFactory.getInstance().getApiService()
                .getLive(redirectId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(new CommonSubscriber<BaseEntity<LiveColumnData>>() {
                    @Override
                    public void onSuccess(BaseEntity<LiveColumnData> pageDataBaseEntity) {
                        getView().getSuccessLive(pageDataBaseEntity.getResult());
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().getFailure(code, message);
                    }
                });
    }
}
