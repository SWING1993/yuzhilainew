package com.sharker.ui.lesson.fragment;

import androidx.fragment.app.Fragment;

import com.sharker.bean.ShortCourseData;

import java.util.List;

public class ShortPlayContract {

    public interface View {

        void getDataSuccess(List<ShortCourseData> data);

        void getFail();

        void collectSuccess(String msg, int position);

        void collectFail(String msg);

    }

    interface Presenter {

        void getHistory(Fragment fragment, int pageNo, int pageSize);

        void collect(Fragment fragment, int albumId, int position);
    }
}
