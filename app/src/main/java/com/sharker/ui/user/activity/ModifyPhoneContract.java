package com.sharker.ui.user.activity;

import androidx.fragment.app.FragmentActivity;

class ModifyPhoneContract {
    interface View {
        void changeSuccess();

        void changeFail(String msg);
    }

    interface Presenter {

        void change(FragmentActivity activity,String userTel, String captcha);
    }
}
