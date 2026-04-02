package com.sharker.ui.user.fragment;

import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.sharker.R;
import com.sharker.base.BaseFragment;
import com.sharker.bean.AlbumData;
import com.sharker.ui.lesson.activity.AudioBrowseActivity;
import com.sharker.ui.lesson.activity.VideoCourseActivity;
import com.sharker.ui.lesson.adapter.AlbumAdapter;
import com.sharker.util.ToastUtils;

import java.util.List;

import butterknife.BindView;

public class CourseCollectFragment extends BaseFragment implements CourseCollectContract.View, BaseQuickAdapter.RequestLoadMoreListener {

    @BindView(R.id.rv)
    RecyclerView rv;
    @BindView(R.id.swipe)
    SwipeRefreshLayout swipe;

    private CourseCollectPresenter presenter;
    private int pageNo = 1;
    private final int pageSize = 10;
    private AlbumAdapter adapter;
    private View noServerView, noDataView, noNetView;

    public static CourseCollectFragment newInstance() {
        return new CourseCollectFragment();
    }

    public CourseCollectFragment() {
        // Required empty public constructor
    }

    @Override
    public int layout() {
        return R.layout.fragment_collect;
    }

    @Override
    protected void init() {
        presenter = new CourseCollectPresenter(this);
        rv.setLayoutManager(new LinearLayoutManager(supportActivity));
        adapter = new AlbumAdapter();
        adapter.setOnItemClickListener((adapter, view, position) -> {
            AlbumData album = (AlbumData) adapter.getItem(position);
            if (album == null) {
                return;
            }
            if (album.getAlbumMediaType() == 0) {
                VideoCourseActivity.launch(supportActivity, album.getAlbumId());
            } else {
                startActivity(new Intent(getContext(),AudioBrowseActivity.class));
            }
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

    private void getData() {
        adapter.setEmptyView(R.layout.layout_no_data, (ViewGroup) rv.getParent());
        presenter.getCollect(this, pageNo, pageSize);
    }

    @Override
    public void getDataSuccess(List<AlbumData> albums) {
        if (pageNo == 1) {
            swipe.setRefreshing(false);
            adapter.setEmptyView(noDataView);
            adapter.setNewData(albums);
            adapter.disableLoadMoreIfNotFullPage(rv);
        } else {
            adapter.addData(albums);
            if (albums.size() < pageSize) {
                adapter.loadMoreEnd(true);
            } else {
                adapter.loadMoreComplete();
            }
        }
    }

    @Override
    public void getDataFailure(int code, String message) {
        swipe.setRefreshing(false);
        adapter.setNewData(null);
        ToastUtils.show(supportActivity, message);
        if (code == 0) {
            adapter.setEmptyView(noServerView);
        } else {
            adapter.setEmptyView(noNetView);
        }
    }

    @Override
    public void onLoadMoreRequested() {
        pageNo++;
        presenter.getCollect(this, pageNo, pageSize);
    }

    @Override
    public void onDestroyView() {
        presenter.detach();
        super.onDestroyView();
    }
}
