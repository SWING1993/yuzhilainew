package com.sharker.ui.user.fragment;

import androidx.fragment.app.Fragment;

import com.sharker.bean.ConsultCaseData;

import java.util.List;

public class ConsultCaseCollectContract {
    public interface View {

        void getDataSuccess(List<ConsultCaseData> albums);

        void getDataFailure(int code, String message);
    }

    interface Presenter {
        void getCollect(Fragment fragment, int pageNo, int pageSize);
    }
}
