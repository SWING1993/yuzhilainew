package com.sharker.ui.account;

import androidx.lifecycle.LifecycleOwner;

public class SendCaptchaContract {
    public interface View {

        void sendSuccess(String message);

        void sendFailure(String message);

    }

    public interface Presenter {
        void sendCaptcha(LifecycleOwner owner, String tel, String type);
    }
}
