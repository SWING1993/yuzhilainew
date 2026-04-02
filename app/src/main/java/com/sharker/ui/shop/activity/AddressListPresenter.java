package com.sharker.ui.shop.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;
import com.sharker.bean.BaseEntity;
import com.sharker.bean.book.Address;
import com.sharker.http.CommonSubscriber;
import com.sharker.http.RetrofitFactory;

import java.util.List;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class AddressListPresenter extends BasePresenter<AddressListContract.View> implements AddressListContract.Presenter {

    public AddressListPresenter(AddressListContract.View view) {
        super(view);
    }

    @Override
    public void get(FragmentActivity activity) {
        RetrofitFactory.getInstance().getApiService()
                .getAddress()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(new CommonSubscriber<BaseEntity<List<Address>>>() {
                    @Override
                    public void onSuccess(BaseEntity<List<Address>> listBaseEntity) {
                        getView().getSuccess(listBaseEntity.getResult());
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().getFailure(code, message);
                    }
                });
    }


}
