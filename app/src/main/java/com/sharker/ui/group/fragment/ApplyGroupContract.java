package com.sharker.ui.group.fragment;

import androidx.fragment.app.Fragment;

import com.sharker.bean.group.ApplyGroup;

import java.util.List;

public class ApplyGroupContract {
    interface View {

        void getSuccess(List<ApplyGroup> list);

        void getFailure(int code,String msg);

        void applySuccess(int position);

        void applyFail();

    }

    interface Presenter {

        void getGroupApply(Fragment fragment, int groupId);

        void apply(Fragment fragment, int groupId, String groupMemberId, int groupMemberStatus, int position);

    }
}
