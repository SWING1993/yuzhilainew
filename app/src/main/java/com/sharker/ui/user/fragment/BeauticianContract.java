package com.sharker.ui.user.fragment;

import androidx.fragment.app.Fragment;

import com.sharker.bean.user.BeauticianStuff;
import com.sharker.bean.user.StoreData;

import java.util.List;
import java.util.Map;

/**
 * @description:
 * @author: 79120
 * @date :   2021/7/28 15:43
 */
public class BeauticianContract {

    interface View {

        void getBeauticianSuccess(List<StoreData> map);

        void getListSuccess(List<BeauticianStuff> mData);

        void getFailure(int code, String msg);

        void getListFailure(int code, String msg);

    }

    interface Presenter {

        void getStuffList(Fragment fragment, int shopId);

        void getBeautician(Fragment fragment, int shopId, int stuff, int year ,Integer month);
    }
}
