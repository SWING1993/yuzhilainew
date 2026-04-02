package com.sharker.ui.user.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.bean.other.KD;

class ExpressContract {
    interface View {
        void getSuccess(KD.Trace infos);

        void getFailure(String msg);
    }

    interface Presenter {

        void getExpress(FragmentActivity activity, String expNo, String userTel);
    }
}
