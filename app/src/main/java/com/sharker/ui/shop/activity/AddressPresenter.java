package com.sharker.ui.shop.activity;

import androidx.collection.ArrayMap;
import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;
import com.sharker.bean.BaseEntity;
import com.sharker.bean.book.Area;
import com.sharker.http.CommonSubscriber;
import com.sharker.http.RetrofitFactory;

import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class AddressPresenter extends BasePresenter<AddressContract.View> implements AddressContract.Presenter {

    public AddressPresenter(AddressContract.View view) {
        super(view);
    }

    @Override
    public void add(FragmentActivity activity, String name, String tel, Area addressBody, int addressStatus) {
        Map<String, Object> map = new ArrayMap<>();
        map.put("name", name);
        map.put("tel", tel);
        map.put("addressBody", addressBody);
        map.put("addressStatus", addressStatus);
        RetrofitFactory.getInstance().getApiService()
                .addAddress(map)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(new CommonSubscriber<BaseEntity>() {
                    @Override
                    public void onSuccess(BaseEntity entity) {
                        getView().makeSuccess(entity.getMsg());
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().makeFail(message);
                    }
                });
    }

    @Override
    public void delete(FragmentActivity activity, int addressId) {
        RetrofitFactory.getInstance().getApiService()
                .deleteAddress(addressId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(new CommonSubscriber<BaseEntity>() {
                    @Override
                    public void onSuccess(BaseEntity entity) {
                        getView().makeSuccess(entity.getMsg());
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().makeFail(message);
                    }
                });
    }

    @Override
    public void edit(FragmentActivity activity, int addressId, String name, String tel, Area addressBody, int addressStatus) {
        Map<String, Object> map = new ArrayMap<>();
        map.put("addressId", addressId);
        map.put("name", name);
        map.put("tel", tel);
        map.put("addressBody", addressBody);
        map.put("addressStatus", addressStatus);
        RetrofitFactory.getInstance().getApiService()
                .editAddress(map)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(new CommonSubscriber<BaseEntity>() {
                    @Override
                    public void onSuccess(BaseEntity entity) {
                        getView().makeSuccess(entity.getMsg());
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().makeFail(message);
                    }
                });
    }
}
