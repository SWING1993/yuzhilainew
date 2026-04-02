package com.sharker.ui.user.fragment;

import androidx.fragment.app.Fragment;

import com.sharker.bean.user.StoreData;

import java.util.List;

/**
 * @description:
 * @author: 79120
 * @date :   2021/7/28 14:58
 */
public class StoreContract {

    public interface View {
        void getSuccess(List<StoreData> map);

        void getFailure(int code, String message);
    }

    interface Presenter {
        void getStoreData(Fragment fragment, int shopId, int year);
    }
}
