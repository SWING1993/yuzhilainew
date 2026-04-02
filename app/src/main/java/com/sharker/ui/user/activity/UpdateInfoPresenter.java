package com.sharker.ui.user.activity;

import android.text.TextUtils;

import androidx.collection.ArrayMap;
import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;
import com.sharker.bean.BaseEntity;
import com.sharker.http.CommonSubscriber;
import com.sharker.http.RetrofitFactory;

import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class UpdateInfoPresenter extends BasePresenter<UpdateInfoContract.View> implements UpdateInfoContract.Presenter {

    UpdateInfoPresenter(UpdateInfoContract.View view) {
        super(view);
    }

    @Override
    public void update(FragmentActivity activity, String userNickname, String userAvatar, String userWx) {
        Map<String, String> map = new ArrayMap<>();
        if (!TextUtils.isEmpty(userNickname)) {
            map.put("userNickname", userNickname);
        }
        if (!TextUtils.isEmpty(userAvatar)) {
            map.put("userAvatar", userAvatar);
        }
        if (!TextUtils.isEmpty(userWx)) {
            map.put("userWx", userWx);
        }
        RetrofitFactory.getInstance().getApiService()
                .updateUserData(map)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(new CommonSubscriber<BaseEntity>() {

                    @Override
                    public void onSuccess(BaseEntity entity) {
                        getView().updateSuccess();
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().updateFail(message);
                    }
                });
    }
}
