package com.sharker.ui.user.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.bean.user.LearnRecord;

import java.util.List;

public interface UserHistoryContract {

    interface View {
        void getSuccess(List<LearnRecord> item);

        void getFailure(int code, String message);
    }

    interface Presenter {

        void getLearnRecord(FragmentActivity activity, String userId);

    }
}
