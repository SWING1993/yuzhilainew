package com.sharker.ui.lesson.activity;


import androidx.fragment.app.FragmentActivity;

import com.sharker.bean.AlbumData;

import java.util.List;

public interface CollegeCourseContract {
    interface View {

        void getDataSuccess(List<AlbumData> obj);

        void getDataFailure(int code, String message);
    }

    interface Presenter {
        void getCollegeData(FragmentActivity activity, int albumType);
    }
}
