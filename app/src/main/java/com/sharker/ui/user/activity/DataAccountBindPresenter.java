package com.sharker.ui.user.activity;

import android.util.ArrayMap;

import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;
import com.sharker.bean.BaseEntity;
import com.sharker.bean.user.Store;
import com.sharker.http.CommonSubscriber;
import com.sharker.http.RetrofitFactory;

import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class DataAccountBindPresenter extends BasePresenter<DataAccountBindContract.View> implements DataAccountBindContract.Presenter {

    public DataAccountBindPresenter(DataAccountBindContract.View view) {
        super(view);
    }

    @Override
    public void bind(FragmentActivity activity, String userTel, String userPassword) {
        Map<String, String> map = new ArrayMap<>();
        map.put("userTel", userTel);
        map.put("userPassword", userPassword);
        RetrofitFactory.getInstance().getApiService()
                .accountBind(map)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(new CommonSubscriber<BaseEntity<String>>() {
                    @Override
                    public void onSuccess(BaseEntity<String> rechargeDataBaseEntity) {
                        getView().getSuccess(rechargeDataBaseEntity.getMsg());
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().getFailure(message);
                    }
                });
    }

    @Override
    public void getStoreList(FragmentActivity activity) {
        RetrofitFactory.getInstance().getApiService()
                .getStoreList()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(new CommonSubscriber<BaseEntity<List<Store>>>() {
                    @Override
                    public void onSuccess(BaseEntity<List<Store>> rechargeDataBaseEntity) {
                        getView().getStoreSuccess(rechargeDataBaseEntity.getResult());
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().getStoreFailure(message);
                    }
                });
    }
}