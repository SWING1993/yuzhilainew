package com.sharker.ui.group.activity;

import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentActivity;

import com.sharker.bean.group.Group;

class GroupInfoContract {

    interface View {

        void getSuccess(Group detail);

        void getFail();

        void quitSuccess(String memberId);

        void addSuccess();

        void addFail(String msg);

    }

    interface Presenter {

        void getGroupInfo(FragmentActivity activity, int groupIdr);

        void add(FragmentActivity activity, int groupId, String newGroupMemberTel);

        void quit(FragmentActivity activity, int groupId, @Nullable String groupMemberId);
    }
}
