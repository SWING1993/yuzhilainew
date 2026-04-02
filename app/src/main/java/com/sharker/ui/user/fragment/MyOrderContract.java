package com.sharker.ui.user.fragment;

import androidx.fragment.app.Fragment;

import com.sharker.bean.user.Order;

import java.util.List;

public class MyOrderContract {

    public interface View {
        void getSuccess(List<Order> orderList);

        void getFailure(int code, String message);
    }

    interface Presenter {
        void getOrder(Fragment fragment, int orderStatus, int pageNo, int pageSize);
    }
}
