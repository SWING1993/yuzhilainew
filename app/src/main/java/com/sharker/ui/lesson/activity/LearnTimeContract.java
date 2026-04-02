package com.sharker.ui.lesson.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.bean.course.Rank;

import java.util.List;

public class LearnTimeContract {
    interface View {

        void getDataSuccess(List<Rank> rank);

        void getDataFailure(int code, String msg);

    }

    interface Presenter {

        void getRankData(FragmentActivity activity, int albumType);

    }
}
