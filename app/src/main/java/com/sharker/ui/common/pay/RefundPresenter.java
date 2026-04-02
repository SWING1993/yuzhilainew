package com.sharker.ui.common.pay;

import androidx.collection.ArrayMap;
import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;
import com.sharker.bean.BaseEntity;
import com.sharker.bean.pay.PayParams;
import com.sharker.http.CommonSubscriber;
import com.sharker.http.RetrofitFactory;

import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class RefundPresenter extends BasePresenter<RefundContract.View> implements RefundContract.Presenter {

    public RefundPresenter(RefundContract.View view) {
        super(view);
    }

    @Override
    public void refund(FragmentActivity activity, PayParams params) {
        Map<String, Object> map = new ArrayMap<>();
        map.put("productType", params.getProductType());
        map.put("productId", params.getProductId());
        map.put("orderGroupId", params.getOrderGroupId());
        RetrofitFactory.getInstance().getApiService()
                .refund(map)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(new CommonSubscriber<BaseEntity>() {
                    @Override
                    public void onSuccess(BaseEntity baseEntity) {
                        getView().refundSuccess(baseEntity.getMsg());
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().refundFailure(message);
                    }

                });
    }
}
