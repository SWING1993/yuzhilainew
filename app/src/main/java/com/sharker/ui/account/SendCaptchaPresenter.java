package com.sharker.ui.account;

import androidx.collection.ArrayMap;
import androidx.lifecycle.LifecycleOwner;

import com.sharker.base.BasePresenter;
import com.sharker.bean.BaseEntity;
import com.sharker.http.CommonSubscriber;
import com.sharker.http.RetrofitFactory;

import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class SendCaptchaPresenter extends BasePresenter<SendCaptchaContract.View> implements SendCaptchaContract.Presenter {

    public SendCaptchaPresenter(SendCaptchaContract.View view) {
        super(view);
    }

    @Override
    public void sendCaptcha(LifecycleOwner owner, String tel, String type) {
        Map<String, String> map = new ArrayMap<>();
        map.put("tel", tel);
        map.put("type", type);
        RetrofitFactory.getInstance().getApiService()
                .sendCaptcha(map)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(owner))
                .subscribe(new CommonSubscriber<BaseEntity>() {
                    @Override
                    public void onSuccess(BaseEntity entity) {
                        getView().sendSuccess(entity.getMsg());
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().sendFailure(message);
                    }
                });
    }

}
