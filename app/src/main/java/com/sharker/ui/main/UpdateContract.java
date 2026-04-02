package com.sharker.ui.main;

import androidx.fragment.app.FragmentActivity;

import com.sharker.bean.other.AppUpdate;

public class UpdateContract {
    public interface View {
        void checkData(AppUpdate update);
    }

    interface Presenter {
        void check(FragmentActivity activity);
    }
}
