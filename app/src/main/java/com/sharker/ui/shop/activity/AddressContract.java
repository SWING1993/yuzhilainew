package com.sharker.ui.shop.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.bean.book.Area;

public class AddressContract {

    public interface View {

        void makeSuccess(String msg);

        void makeFail(String msg);

    }

    interface Presenter {

        void add(FragmentActivity activity,String name, String tel, Area addressBody, int addressStatus);

        void delete(FragmentActivity activity,int addressId);

        void edit(FragmentActivity activity,int addressId, String name, String tel, Area addressBody, int addressStatus);
    }
}
