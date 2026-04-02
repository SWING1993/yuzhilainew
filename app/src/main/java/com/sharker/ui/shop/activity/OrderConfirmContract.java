package com.sharker.ui.shop.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.bean.book.Address;

import java.util.List;

public class OrderConfirmContract {
    public interface View {

        void getSuccess(List<Address> addresses);

        void getFail();

    }

    interface Presenter {

        void get(FragmentActivity activity);

    }
}
