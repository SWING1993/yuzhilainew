package com.sharker.ui.user.fragment;

import androidx.fragment.app.Fragment;

import com.sharker.bean.user.Assemble;

import java.util.List;

class AssembleContract {

    interface View {
        void getSuccess(List<Assemble> mData);

        void getFailure(int code, String msg);
    }

    interface Presenter {

        void getAssembleData(Fragment fragment, int orderStatus);
    }
}
