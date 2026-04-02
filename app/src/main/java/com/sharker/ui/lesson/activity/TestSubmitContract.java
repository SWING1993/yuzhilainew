package com.sharker.ui.lesson.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.bean.course.CourseTestHistory;

public interface TestSubmitContract {

    interface View {

        void submitSuccess();

        void submitFailure();

    }

    interface Presenter {
        void submit(FragmentActivity activity, CourseTestHistory history);
    }
}
