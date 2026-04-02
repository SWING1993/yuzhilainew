package com.sharker.ui.lesson.fragment;

import androidx.fragment.app.Fragment;

import com.sharker.bean.ConsultCaseData;

import java.util.List;

public class ConsultCasePlayContract {

    public interface View {

        void getDataSuccess(List<ConsultCaseData> data);

        void getFailure(String message);

    }

    interface Presenter {

        void getProgress(Fragment fragment, int pageNo, int pageSize);

    }
}
