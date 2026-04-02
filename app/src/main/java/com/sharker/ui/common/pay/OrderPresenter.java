package com.sharker.ui.common.pay;

import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;
import com.sharker.bean.BaseEntity;
import com.sharker.bean.pay.AlipayInfo;
import com.sharker.bean.pay.PayParams;
import com.sharker.bean.pay.WXpayInfo;
import com.sharker.http.CommonSubscriber;
import com.sharker.http.RetrofitFactory;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class OrderPresenter extends BasePresenter<OrderContract.View> implements OrderContract.Presenter {

    public OrderPresenter(OrderContract.View view) {
        super(view);
    }

    @Override
    public void order(FragmentActivity activity, String payMethod, PayParams params) {
        params.setPaymentMethod(payMethod);
        if ("alipay_APP".equals(payMethod)) {
            RetrofitFactory.getInstance().getApiService()
                    .orderAlipay(params)
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .as(bindLifecycle(activity))
                    .subscribe(new CommonSubscriber<BaseEntity<AlipayInfo>>() {
                        @Override
                        public void onSuccess(BaseEntity<AlipayInfo> stringBaseEntity) {
                            getView().orderSuccess(stringBaseEntity.getResult());
                        }

                        @Override
                        public void onError(int code, String message) {
                            getView().orderFail(message);
                        }

                    });
        } else if ("wxPay_APP".equals(payMethod)) {
            RetrofitFactory.getInstance().getApiService()
                    .orderWx(params)
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .as(bindLifecycle(activity))
                    .subscribe(new CommonSubscriber<BaseEntity<WXpayInfo>>() {
                        @Override
                        public void onSuccess(BaseEntity<WXpayInfo> wxBuilderBaseEntity) {
                            getView().orderSuccess(wxBuilderBaseEntity.getResult());
                        }

                        @Override
                        public void onError(int code, String message) {
                            getView().orderFail(message);
                        }

                    });
        }
    }

}
