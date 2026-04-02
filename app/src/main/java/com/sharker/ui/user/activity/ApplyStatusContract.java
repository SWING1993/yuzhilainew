package com.sharker.ui.user.activity;

import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.LifecycleOwner;

import com.sharker.bean.user.ApplyForAgentResult;

public class ApplyStatusContract {

    public interface View {

        void getSuccess(ApplyForAgentResult result);

        void getFailure(String msg);

    }

   public interface Presenter {

        void getApplyStatus(LifecycleOwner owner);

    }
}
