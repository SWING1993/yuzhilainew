package com.sharker.ui.consult.action;

import androidx.fragment.app.FragmentActivity;

import com.sharker.bean.ConsultCaseData;

import java.util.List;

public class ConsultCaseContract {
    public interface View {

        void getSuccess(List<ConsultCaseData> cases);

        void getFail(int code,String message);
    }

    interface Presenter {
        void getConsultData(FragmentActivity activity,int pageNo, int pageSize);
    }
}
