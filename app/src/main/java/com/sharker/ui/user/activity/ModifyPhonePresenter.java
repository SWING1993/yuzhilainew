package com.sharker.ui.user.activity;

import androidx.collection.ArrayMap;
import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;
import com.sharker.bean.BaseEntity;
import com.sharker.http.CommonSubscriber;
import com.sharker.http.RetrofitFactory;

import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class ModifyPhonePresenter extends BasePresenter<ModifyPhoneContract.View> implements ModifyPhoneContract.Presenter {

    ModifyPhonePresenter(ModifyPhoneContract.View view) {
        super(view);
    }

    @Override
    public void change(FragmentActivity activity, String userTel, String captcha) {
        Map<String, String> map = new ArrayMap<>();
        map.put("userTel", userTel);
        map.put("captcha", captcha);
        RetrofitFactory.getInstance().getApiService()
                .modifyPhone(map)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(new CommonSubscriber<BaseEntity>() {
                    @Override
                    public void onSuccess(BaseEntity entity) {
                        getView().changeSuccess();
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().changeFail(message);
                    }
                });
    }
}
