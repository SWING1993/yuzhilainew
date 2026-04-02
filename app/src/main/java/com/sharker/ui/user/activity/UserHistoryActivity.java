package com.sharker.ui.user.activity;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.sharker.R;
import com.sharker.base.BaseActivity;
import com.sharker.bean.user.LearnRecord;
import com.sharker.ui.user.adapter.LearnRecordAdapter;
import com.sharker.util.ToastUtils;
import com.sharker.widget.TopBar;

import java.util.List;

import butterknife.BindView;

public class UserHistoryActivity extends BaseActivity implements UserHistoryContract.View {

    @BindView(R.id.top_bar)
    TopBar topBar;
    @BindView(R.id.rv)
    RecyclerView rv;
    @BindView(R.id.swipe)
    SwipeRefreshLayout swipe;

    private View noServerView, noDataView, noNetView;
    private UserHistoryPresenter presenter;
    private LearnRecordAdapter adapter;

    public static void launch(Context context, String newUserId) {
        Intent intent = new Intent(context, UserHistoryActivity.class);
        intent.putExtra("userId", newUserId);
        context.startActivity(intent);
    }

    @Override
    public int layout() {
        return R.layout.activity_user_history;
    }

    @Override
    protected void init() {
        topBar.setTitle("用户足迹")
                .setNavigationOnClickListener(v -> finish());
        presenter = new UserHistoryPresenter(this);
        swipe.setColorSchemeResources(R.color.main_color);
        swipe.setOnRefreshListener(this::getData);
        adapter = new LearnRecordAdapter();
        noDataView = getLayoutInflater().inflate(R.layout.layout_no_data1,
                (ViewGroup) rv.getParent(), false);
        noNetView = getLayoutInflater().inflate(R.layout.layout_no_data2,
                (ViewGroup) rv.getParent(), false);
        noServerView = getLayoutInflater().inflate(R.layout.layout_no_data3,
                (ViewGroup) rv.getParent(), false);
        noNetView.setOnClickListener(v -> getData());
        noServerView.setOnClickListener(v -> getData());
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);
        getData();
    }

    private void getData() {
        adapter.setEmptyView(R.layout.layout_no_data, (ViewGroup) rv.getParent());
        String newUserId = getIntent().getStringExtra("userId");
        presenter.getLearnRecord(this, newUserId);
    }

    @Override
    public void getSuccess(List<LearnRecord> item) {
        swipe.setRefreshing(false);
        adapter.setEmptyView(noDataView);
        adapter.setNewData(item);
    }

    @Override
    public void getFailure(int code, String message) {
        swipe.setRefreshing(false);
        adapter.setNewData(null);
        ToastUtils.show(this, message);
        if (code == 0) {
            adapter.setEmptyView(noServerView);
        } else {
            adapter.setEmptyView(noNetView);
        }
    }
}
