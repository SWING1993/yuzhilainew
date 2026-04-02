package com.sharker.ui.user.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.bean.user.InviteSite;

public class InviteContract {
    interface View {
        void getSuccess(InviteSite obj);
    }

    interface Presenter {

        void getData(FragmentActivity activity);
    }
}
