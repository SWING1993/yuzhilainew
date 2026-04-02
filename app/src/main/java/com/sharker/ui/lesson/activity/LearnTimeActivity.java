package com.sharker.ui.lesson.activity;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.sharker.R;
import com.sharker.base.BaseActivity;
import com.sharker.bean.course.Rank;
import com.sharker.ui.lesson.adapter.LearnTimeAdapter;
import com.sharker.util.ToastUtils;
import com.sharker.widget.TopBar;

import java.util.List;

import butterknife.BindView;

public class LearnTimeActivity extends BaseActivity implements LearnTimeContract.View {

    @BindView(R.id.top_bar)
    TopBar topBar;
    @BindView(R.id.rv)
    RecyclerView rv;
    @BindView(R.id.swipe)
    SwipeRefreshLayout swipe;

    private LearnTimePresenter presenter;
    private LearnTimeAdapter adapter;
    private View noServerView, noDataView, noNetView;

    public static void launch(Context context, int albumType) {
        Intent intent = new Intent(context, LearnTimeActivity.class);
        intent.putExtra("album_type", albumType);
        context.startActivity(intent);
    }

    @Override
    public int layout() {
        return R.layout.activity_learn_time;
    }

    @Override
    protected void init() {
        presenter = new LearnTimePresenter(this);
        topBar.setTitle(getString(R.string.learn_time))
                .setNavigationOnClickListener(v -> onBackPressed());
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LearnTimeAdapter();
        swipe.setColorSchemeResources(R.color.main_color);
        swipe.setOnRefreshListener(this::getData);
        noDataView = getLayoutInflater().inflate(R.layout.layout_no_data1, (ViewGroup) rv.getParent(), false);
        noNetView = getLayoutInflater().inflate(R.layout.layout_no_data2, (ViewGroup) rv.getParent(), false);
        noServerView = getLayoutInflater().inflate(R.layout.layout_no_data3, (ViewGroup) rv.getParent(), false);
        noNetView.setOnClickListener(v -> getData());
        noServerView.setOnClickListener(v -> getData());
        rv.setAdapter(adapter);
        getData();
    }

    private void getData() {
        adapter.setEmptyView(R.layout.layout_no_data, (ViewGroup) rv.getParent());
        int albumType = getIntent().getIntExtra("album_type", 5);
        presenter.getRankData(this, albumType);
    }

    @Override
    public void getDataSuccess(List<Rank> rank) {
        adapter.setEmptyView(noDataView);
        swipe.setRefreshing(false);
        adapter.setNewData(rank);
    }

    @Override
    public void getDataFailure(int code, String msg) {
        swipe.setRefreshing(false);
        adapter.setNewData(null);
        ToastUtils.show(this, msg);
        if (code == 0) {
            adapter.setEmptyView(noServerView);
        } else {
            adapter.setEmptyView(noNetView);
        }
    }

    @Override
    protected void onDestroy() {
        presenter.detach();
        super.onDestroy();
    }
}
