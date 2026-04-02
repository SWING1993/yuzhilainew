package com.sharker.ui.group.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;
import com.sharker.bean.BaseEntity;
import com.sharker.bean.UserData;
import com.sharker.http.CommonSubscriber;
import com.sharker.http.RetrofitFactory;

import java.util.ArrayList;
import java.util.List;

import io.reactivex.Observable;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.functions.Consumer;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;

public class UserInfoPresenter extends BasePresenter<UserInfoContract.View> implements UserInfoContract.Presenter {

    UserInfoPresenter(UserInfoContract.View view) {
        super(view);
    }

    @Override
    public void getUserInfo(FragmentActivity activity, String userTel) {
        RetrofitFactory.getInstance().getApiService()
                .getUserData(userTel)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(new CommonSubscriber<BaseEntity<UserData>>() {
                    @Override
                    public void onSuccess(BaseEntity<UserData> obj) {
                        getView().getSuccess(obj.getResult());
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().getFail(message);
                    }
                });
    }

}
