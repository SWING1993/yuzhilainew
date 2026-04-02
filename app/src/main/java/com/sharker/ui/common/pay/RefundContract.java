package com.sharker.ui.common.pay;

import androidx.fragment.app.FragmentActivity;

import com.sharker.bean.pay.PayParams;

public class RefundContract {

    public interface View {
        void refundSuccess(String message);

        void refundFailure(String message);
    }

    public interface Presenter {
        void refund(FragmentActivity activity, PayParams payParams);
    }
}
