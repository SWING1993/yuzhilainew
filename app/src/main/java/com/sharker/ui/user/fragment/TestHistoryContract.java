package com.sharker.ui.user.fragment;

import androidx.fragment.app.Fragment;

import com.sharker.bean.course.CourseTestHistory;
import com.sharker.bean.user.LiveTestHistory;

import java.util.List;

public interface TestHistoryContract {

    interface View {
        void getLiveSuccess(List<LiveTestHistory> mData);

        void getLiveFailure(int code, String msg);

        void getCourseSuccess(List<CourseTestHistory> mData);

        void getCourseFailure(int code, String message);
    }

    interface Presenter {

        void getLiveTest(Fragment fragment,String userId);

        void getCourseTest(Fragment fragment,String userId);
    }
}
