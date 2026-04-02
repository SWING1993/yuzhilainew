package com.sharker.ui.live.action;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;

import com.sharker.bean.LiveColumnData;

public interface LiveColumnContract {

    interface View {

        void getColumnSuccess(LiveColumnData column, String currentLiveId);

        void getColumnFailure(String msg);

    }

    interface Presenter {

        void getColumnInfo(FragmentActivity activity, String columnId);

        void getColumnInfo(Fragment fragment, String columnId);

        void getColumnInfo(FragmentActivity activity, String columnId, String liveId);
    }
}
