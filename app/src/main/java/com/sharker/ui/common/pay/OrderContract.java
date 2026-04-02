package com.sharker.ui.common.pay;

import androidx.fragment.app.FragmentActivity;

import com.sharker.bean.pay.AlipayInfo;
import com.sharker.bean.pay.PayParams;
import com.sharker.bean.pay.WXpayInfo;

public class OrderContract {

    public interface View {

        void orderSuccess(AlipayInfo order);

        void orderSuccess(WXpayInfo order);

        void orderFail(String msg);
    }

    public interface Presenter {
        void order(FragmentActivity activity, String payMethod, PayParams payParams);
    }
}
