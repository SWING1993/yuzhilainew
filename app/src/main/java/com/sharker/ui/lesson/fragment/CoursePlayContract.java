package com.sharker.ui.lesson.fragment;

import androidx.fragment.app.Fragment;

import com.sharker.bean.course.AlbumPlayHistory;

import java.util.List;

public class CoursePlayContract {

    public interface View {

        void getDataSuccess(List<AlbumPlayHistory> data);

        void getDataFailure(int code,String msg);

    }

    interface Presenter {

        void getProgress(Fragment fragment,int pageNo, int pageSize);

    }
}
