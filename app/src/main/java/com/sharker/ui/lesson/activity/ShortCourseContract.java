package com.sharker.ui.lesson.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.bean.ShortCourseData;

import java.util.List;

public class ShortCourseContract {
    public interface View {

        void getDataSuccess(List<ShortCourseData> detail);

        void getFail();

        void collectSuccess(String msg, int position);

        void collectFail(String msg);
    }

    interface Presenter {
        void getCourseData(FragmentActivity activity, int pageNo, int pageSize);

        void collect(FragmentActivity activity, int albumId, int position);

        void report(FragmentActivity activity, int shortVideoId);
    }
}
