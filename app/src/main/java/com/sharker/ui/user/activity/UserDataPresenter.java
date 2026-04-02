package com.sharker.ui.user.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;
import com.sharker.bean.BaseEntity;
import com.sharker.bean.UserData;
import com.sharker.http.CommonSubscriber;
import com.sharker.http.RetrofitFactory;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class UserDataPresenter extends BasePresenter<UserDataContract.View> implements UserDataContract.Presenter {

    public UserDataPresenter(UserDataContract.View view) {
        super(view);
    }

    @Override
    public void getUserData(FragmentActivity activity) {
        RetrofitFactory.getInstance().getApiService()
                .getUserData()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(new CommonSubscriber<BaseEntity<UserData>>() {
                    @Override
                    public void onSuccess(BaseEntity<UserData> userInfoBaseEntity) {
                        getView().getUserDataSuccess(userInfoBaseEntity.getResult());
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().getUserDataFailure(message);
                    }
                });
    }
}
