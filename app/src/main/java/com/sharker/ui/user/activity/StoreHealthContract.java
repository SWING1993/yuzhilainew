package com.sharker.ui.user.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.bean.user.StoreData;

import java.util.Map;

/**
 * @description:
 * @author: 79120
 * @date :   2021/7/30 17:08
 */
public interface StoreHealthContract {
    interface View {

        void getSuccess(Map<String, StoreData> map);

        void getFailure(int code, String msg);

    }

    interface Presenter {

        void getHealth(FragmentActivity activity, int shopId, int year, Integer month);

    }
}
