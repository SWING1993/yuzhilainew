package com.sharker.ui.group.fragment;

import androidx.fragment.app.Fragment;

import com.sharker.bean.group.GroupMessage;

import java.util.List;

public class GroupMessageContract {
    interface View {

        void getSuccess(List<GroupMessage> list);

        void getFailure(int code,String msg);

    }

    interface Presenter {

        void getGroupMessage(Fragment fragment,int groupId);

    }
}
