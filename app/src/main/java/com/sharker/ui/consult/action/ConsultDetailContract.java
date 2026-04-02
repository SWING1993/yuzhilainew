package com.sharker.ui.consult.action;

import androidx.fragment.app.FragmentActivity;

import com.sharker.bean.ConsultCaseData;

public class ConsultDetailContract {
    public interface View {

        void getSuccess(ConsultCaseData info);

        void getFail();

        void collectSuccess();

        void collectFail(String msg);
    }

    interface Presenter {
        void collect(FragmentActivity activity,String caseId);

        void detail(FragmentActivity activity,String caseId);
    }
}
