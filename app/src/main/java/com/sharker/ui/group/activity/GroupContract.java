package com.sharker.ui.group.activity;

import androidx.fragment.app.FragmentActivity;

class GroupContract {

    interface View {

        void newSuccess();

        void newFail(String msg);

//        void editSuccess();
//
//        void editFail(String msg);

    }

    interface Presenter {

        void newGroup(FragmentActivity activity,String groupName, String groupAvatar, String[] id);

//        void editGroup(String groupId, String groupName, String groupAvatar);
    }
}
