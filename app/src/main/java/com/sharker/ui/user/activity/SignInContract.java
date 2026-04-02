package com.sharker.ui.user.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.bean.user.SignData;

public class SignInContract {
    interface View {

        void getSuccess(SignData data);

        void getFailure(int code,String msg);

        void signSuccess();

        void signFail();
    }

    interface Presenter {

        void getSign(FragmentActivity activity);

        void sign(FragmentActivity activity);
    }
}
