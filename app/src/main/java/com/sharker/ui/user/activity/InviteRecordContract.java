package com.sharker.ui.user.activity;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;

import com.sharker.bean.PageData;
import com.sharker.bean.user.InviteRecord;

import java.util.List;

public interface InviteRecordContract {

    interface View {

        void getSuccess(PageData<InviteRecord> obj);

        void getFailure(int code, String message);
    }

    interface Presenter {
        void getData(Fragment fragment, int pageNo,
                     int pageSize,
                     String start,
                     String end,
                     String phone);

        void getData(FragmentActivity activity, int pageNo,
                     int pageSize);

    }
}
