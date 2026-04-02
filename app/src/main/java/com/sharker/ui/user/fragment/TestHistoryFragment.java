package com.sharker.ui.user.fragment;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.sharker.R;
import com.sharker.base.BaseFragment;
import com.sharker.bean.Exercises;
import com.sharker.bean.course.CourseTestHistory;
import com.sharker.bean.user.LiveTestHistory;
import com.sharker.ui.lesson.activity.TestScoreActivity;
import com.sharker.ui.main.H5Activity;
import com.sharker.ui.user.adapter.CourseTestHistoryAdapter;
import com.sharker.ui.user.adapter.LiveTestHistoryAdapter;
import com.sharker.util.ToastUtils;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;

/**
 * A simple {@link Fragment} subclass.
 */
public class TestHistoryFragment extends BaseFragment implements TestHistoryContract.View,
        BaseQuickAdapter.OnItemClickListener {

    @BindView(R.id.rv)
    RecyclerView rv;
    @BindView(R.id.swipe)
    SwipeRefreshLayout swipe;

    public TestHistoryFragment() {
        // Required empty public constructor
    }

    private TestHistoryPresenter presenter;
    private CourseTestHistoryAdapter courseAdapter;
    private LiveTestHistoryAdapter liveAdapter;
    private View noServerView, noDataView, noNetView;

    public static TestHistoryFragment getInstance(int position, String userId) {
        Bundle bundle = new Bundle();
        bundle.putInt("position", position);
        bundle.putString("userId", userId);
        TestHistoryFragment fragment = new TestHistoryFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public int layout() {
        return R.layout.fragment_test_history;
    }

    @Override
    protected void init() {
        swipe.setColorSchemeResources(R.color.main_color);
        swipe.setOnRefreshListener(this::getData);
        rv.setLayoutManager(new LinearLayoutManager(supportActivity));
        noDataView = getLayoutInflater().inflate(R.layout.layout_no_data1, (ViewGroup) rv.getParent(), false);
        noNetView = getLayoutInflater().inflate(R.layout.layout_no_data2, (ViewGroup) rv.getParent(), false);
        noServerView = getLayoutInflater().inflate(R.layout.layout_no_data3, (ViewGroup) rv.getParent(), false);
        noNetView.setOnClickListener(v -> getData());
        noServerView.setOnClickListener(v -> getData());

        if (getArguments() == null) {
            ToastUtils.show(supportActivity, "参数为空！");
            return;
        }
        if (getArguments().getInt("position", 0) == 0) {
            liveAdapter = new LiveTestHistoryAdapter();
            liveAdapter.setOnItemClickListener(this);
            rv.setAdapter(liveAdapter);
        } else {
            courseAdapter = new CourseTestHistoryAdapter();
            courseAdapter.setOnItemClickListener(this);
            rv.setAdapter(courseAdapter);
        }
        presenter = new TestHistoryPresenter(this);
        getData();
    }

    private void getData() {
        if (getArguments() == null) {
            getLiveFailure(0, "参数为空！");
            return;
        }
        int position = getArguments().getInt("position", 0);
        String userId = getArguments().getString("userId");
        if (position == 0) {
            liveAdapter.setEmptyView(R.layout.layout_no_data, (ViewGroup) rv.getParent());
            presenter.getLiveTest(this, userId);
        } else {
            courseAdapter.setEmptyView(R.layout.layout_no_data, (ViewGroup) rv.getParent());
            presenter.getCourseTest(this, userId);
        }
    }

    @Override
    public void onItemClick(BaseQuickAdapter a, View view, int position) {
        if (a instanceof LiveTestHistoryAdapter) {
            LiveTestHistory history = liveAdapter.getItem(position);
            if (history == null || TextUtils.isEmpty(history.getHistoryScoreUrl())) {
                ToastUtils.show(supportActivity, "测试题目未保存成功，无法查看详情");
                return;
            }
            H5Activity.launch(supportActivity, history.getHistoryScoreUrl());
        } else if (a instanceof CourseTestHistoryAdapter) {
            CourseTestHistory exercise = courseAdapter.getItem(position);
            if (exercise == null) {
                ToastUtils.show(supportActivity, "测试题目未保存成功，无法查看详情");
                return;
            }
            TestScoreActivity.launch(supportActivity,
                    (ArrayList<Exercises>) exercise.getExerciseRecord().getExercises(),
                    exercise.getExerciseRecord().getRights());
        }
    }

    @Override
    public void getLiveSuccess(List<LiveTestHistory> mData) {
        swipe.setRefreshing(false);
        liveAdapter.setEmptyView(noDataView);
        liveAdapter.setNewData(mData);
    }

    @Override
    public void getLiveFailure(int code, String msg) {
        swipe.setRefreshing(false);
        liveAdapter.setNewData(null);
        ToastUtils.show(supportActivity, msg);
        if (code == 0) {
            liveAdapter.setEmptyView(noServerView);
        } else {
            liveAdapter.setEmptyView(noNetView);
        }
    }

    @Override
    public void getCourseSuccess(List<CourseTestHistory> mData) {
        swipe.setRefreshing(false);
        courseAdapter.setEmptyView(noDataView);
        courseAdapter.setNewData(mData);
    }

    @Override
    public void getCourseFailure(int code, String message) {
        swipe.setRefreshing(false);
        courseAdapter.setNewData(null);
        ToastUtils.show(supportActivity, message);
        if (code == 0) {
            courseAdapter.setEmptyView(noServerView);
        } else {
            courseAdapter.setEmptyView(noNetView);
        }
    }

    @Override
    public void onDestroyView() {
        presenter.detach();
        super.onDestroyView();
    }
}
