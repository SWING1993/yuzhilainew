package com.sharker.ui.user.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.bean.UserData;

interface UserDataContract {
    interface View {
        void getUserDataSuccess(UserData info);
        void getUserDataFailure(String msg);
    }

    interface Presenter {
        void getUserData(FragmentActivity activity);
    }
}
