package com.sharker.ui.user.activity;

import androidx.fragment.app.FragmentActivity;

class UpdateInfoContract {
    interface View {
        void updateSuccess();

        void updateFail(String msg);
    }

    interface Presenter {

        void update(FragmentActivity activity,String userNickname, String userAvatar, String userWx);
    }
}
