package com.sharker.ui.user.fragment;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;

import com.sharker.bean.user.Order;

import java.util.List;

public class OrderBackContract {

    public interface View {
        void getSuccess(List<Order> item);

        void getFailure(int code, String message);
    }

    interface Presenter {

        void getOrderBack(Fragment fragment, String orderType,
                          String cardType, String start, String end, String phone);

        void getOrderBack(FragmentActivity activity, String newUserId, int productType);

    }
}
