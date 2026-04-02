package com.sharker.ui.user.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.bean.LiveColumnData;
import com.sharker.bean.user.Message;
import com.sharker.bean.user.PushMessage;

import java.util.List;

class MessageContract {
    interface View {
        void getSuccess(List<PushMessage> list);

        void getFailure(int code,String message);

        void getSuccessLive(LiveColumnData liveColumnData);
    }

    interface Presenter {

        void getMessage(FragmentActivity activity,int pageNo, int pageSize);
        void getLive(FragmentActivity activity,String redirectId);
    }
}
