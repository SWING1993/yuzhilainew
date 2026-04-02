package com.sharker.ui.shop.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.bean.book.Address;

import java.util.List;

public class AddressListContract {
    public interface View {

        void getSuccess(List<Address> addresses);

        void getFailure(int code, String msg);
    }

    interface Presenter {
        void get(FragmentActivity activity);
    }
}
