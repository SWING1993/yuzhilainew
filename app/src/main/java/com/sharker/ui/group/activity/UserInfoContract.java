package com.sharker.ui.group.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.bean.UserData;

class UserInfoContract {

    interface View {

        void getSuccess(UserData info);

        void getFail(String msg);

    }

    interface Presenter {

        void getUserInfo(FragmentActivity activity,String userTel);

    }
}
