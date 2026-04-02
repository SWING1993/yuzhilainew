package com.sharker.ui.group.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.bean.group.Group;

import java.util.List;

class GroupListContract {
    interface View {

        void getSuccess(List<Group> groups);

    }

    interface Presenter {

        void getGroup(FragmentActivity activity);

    }
}
