package com.sharker.ui.user.fragment;

import androidx.fragment.app.Fragment;

import com.sharker.bean.ShortCourseData;

import java.util.List;

public class ShortCollectContract {
    public interface View {

        void getDataSuccess(List<ShortCourseData> shortCourses);

        void getDataFailure(int code, String message);

        void collectSuccess(String msg, int position);

        void collectFail(String msg);
    }

    interface Presenter {

        void getCollect(Fragment fragment);

        void collect(Fragment fragment, int albumId, int position);
    }
}
