package com.sharker.ui.user.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.bean.user.DataAccount;
import com.sharker.bean.user.Store;

import java.util.List;

class DataAccountBindContract {
    interface View {

        void getSuccess(String msg);

        void getFailure(String msg);

        void getStoreSuccess(List<Store> data);

        void getStoreFailure(String msg);
    }

    interface Presenter {

        void bind(FragmentActivity activity, String userTel,String userPassword);

        void getStoreList(FragmentActivity activity);

    }
}