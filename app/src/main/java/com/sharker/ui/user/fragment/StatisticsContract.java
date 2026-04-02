package com.sharker.ui.user.fragment;

import androidx.fragment.app.Fragment;

import com.sharker.bean.user.Bonus;

public class StatisticsContract {

    public interface View {
        void getSuccess(Bonus bonus);

        void getFailure(int code, String message);
    }

    interface Presenter {
        void getBonus(Fragment fragment, String month);
    }
}
