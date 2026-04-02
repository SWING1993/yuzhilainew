package com.sharker.ui.main;

import androidx.fragment.app.FragmentActivity;

import com.sharker.bean.UserData;
import com.sharker.bean.other.Notice;

public interface MainContract {
    interface View {
        void getUserDataSuccess(UserData info);

        void invalidUserInfo();

        void noticeSuccess(Notice notice);
    }

    interface Presenter {
        void getUserData(FragmentActivity activity);

        void notice(FragmentActivity activity);
    }
}
