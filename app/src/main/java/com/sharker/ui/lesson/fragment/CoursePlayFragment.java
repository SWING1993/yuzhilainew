package com.sharker.ui.lesson.fragment;

import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.sharker.R;
import com.sharker.base.BaseFragment;
import com.sharker.bean.course.AlbumPlayHistory;
import com.sharker.ui.lesson.activity.VideoCourseActivity;
import com.sharker.ui.lesson.adapter.CoursePlayAdapter;
import com.sharker.util.ToastUtils;

import java.util.List;

import butterknife.BindView;

public class CoursePlayFragment extends BaseFragment implements CoursePlayContract.View, BaseQuickAdapter.RequestLoadMoreListener {
    @BindView(R.id.swipe)
    SwipeRefreshLayout swipe;
    @BindView(R.id.rv)
    RecyclerView rv;

    private CoursePlayPresenter presenter;
    private CoursePlayAdapter adapter;
    private int pageNo = 1;
    private final int pageSize = 10;
    private View noServerView, noDataView, noNetView;

    public CoursePlayFragment() {
        // Required empty public constructor
    }

    public static CoursePlayFragment newInstance() {
        return new CoursePlayFragment();
    }

    @Override
    public int layout() {
        return R.layout.fragment_course_play;
    }

    @Override
    protected void init() {
        presenter = new CoursePlayPresenter(this);
        rv.setLayoutManager(new LinearLayoutManager(supportActivity));
        adapter = new CoursePlayAdapter();
        adapter.setOnItemClickListener((adapter, view, position) -> {
            AlbumPlayHistory history = (AlbumPlayHistory) adapter.getItem(position);
            if (history == null) {
                return;
            }
            VideoCourseActivity.launch(supportActivity, history.getAlbumId());
        });
        rv.setAdapter(adapter);
        adapter.setOnLoadMoreListener(this, rv);
        swipe.setColorSchemeResources(R.color.main_color);
        swipe.setOnRefreshListener(this::getData);
        noDataView = getLayoutInflater().inflate(R.layout.layout_no_data1, (ViewGroup) rv.getParent(), false);
        noNetView = getLayoutInflater().inflate(R.layout.layout_no_data2, (ViewGroup) rv.getParent(), false);
        noServerView = getLayoutInflater().inflate(R.layout.layout_no_data3, (ViewGroup) rv.getParent(), false);
        noNetView.setOnClickListener(v -> getData());
        noServerView.setOnClickListener(v -> getData());
        getData();
    }

    public void getData() {
        pageNo = 1;
        adapter.setEmptyView(R.layout.layout_no_data, (ViewGroup) rv.getParent());
        presenter.getProgress(this, pageNo, pageSize);
    }

    @Override
    public void getDataSuccess(List<AlbumPlayHistory> data) {
        if (pageNo == 1) {
            adapter.setEmptyView(noDataView);
            swipe.setRefreshing(false);
            adapter.setNewData(data);
            adapter.disableLoadMoreIfNotFullPage(rv);
        } else {
            adapter.addData(data);
            if (data.size() < pageSize) {
                adapter.loadMoreEnd(true);
            } else {
                adapter.loadMoreComplete();
            }
        }
    }

    @Override
    public void getDataFailure(int code, String msg) {
        swipe.setRefreshing(false);
        adapter.setNewData(null);
        ToastUtils.show(supportActivity, msg);
        if (code == 0) {
            adapter.setEmptyView(noServerView);
        } else {
            adapter.setEmptyView(noNetView);
        }
    }

    @Override
    public void onLoadMoreRequested() {
        pageNo++;
        presenter.getProgress(this, pageNo, pageSize);
    }

    @Override
    public void onDestroy() {
        presenter.detach();
        super.onDestroy();
    }
}
