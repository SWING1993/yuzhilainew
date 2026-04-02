package com.sharker.ui.user.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.bean.user.Consumption;

class ConsumptionContract {

    interface View {

        void getSuccess(Consumption consumption);

        void getFailure(int code, String message);

    }

    interface Presenter {

        void getData(FragmentActivity activity, String userId, String month);

    }
}
