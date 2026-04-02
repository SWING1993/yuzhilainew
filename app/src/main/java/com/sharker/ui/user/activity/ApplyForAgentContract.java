package com.sharker.ui.user.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.bean.other.KD;
import com.sharker.bean.user.ApplyForAgentResult;

import java.util.List;

class ApplyForAgentContract {
    interface View {

        void applySuccess();

        void applyFailure();

        void cancelSuccess();

        void cancelFailure(String msg);
    }

    interface Presenter {

         void apply(FragmentActivity activity);

        void cancelApply(FragmentActivity activity);
    }
}
