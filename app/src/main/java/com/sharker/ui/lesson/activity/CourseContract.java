package com.sharker.ui.lesson.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.bean.AlbumData;

public abstract class CourseContract {

    public interface View {

        void getDataSuccess(AlbumData detail);

        void getDataFailure();

        void collectSuccess(String msg);

        void collectFail(String msg);

    }

    interface Presenter {
        void getCourseData(FragmentActivity activity,String albumId);

        void collect(FragmentActivity activity,String albumId);

        void reportProgress(FragmentActivity activity,String id, float progress);

        void reportStay(FragmentActivity activity,String albumId, int time);
    }
}
