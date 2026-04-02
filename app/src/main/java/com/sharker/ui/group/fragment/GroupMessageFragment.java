package com.sharker.ui.group.fragment;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.sharker.R;
import com.sharker.base.BaseFragment;
import com.sharker.bean.group.GroupMessage;
import com.sharker.ui.group.adapter.GroupMessageAdapter;
import com.sharker.util.ToastUtils;

import java.util.List;

import butterknife.BindView;

public class GroupMessageFragment extends BaseFragment implements GroupMessageContract.View {

    @BindView(R.id.rv)
    RecyclerView rv;
    @BindView(R.id.swipe)
    SwipeRefreshLayout swipe;

    private GroupMessagePresenter presenter;
    private GroupMessageAdapter adapter;
    private View noServerView, noDataView, noNetView;

    public GroupMessageFragment() {
        // Required empty public constructor
    }

    public static GroupMessageFragment newInstance(int groupId) {
        Bundle bundle = new Bundle();
        bundle.putInt("groupId", groupId);
        GroupMessageFragment fragment = new GroupMessageFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public int layout() {
        return R.layout.fragment_group_message;
    }

    @Override
    protected void init() {
        presenter = new GroupMessagePresenter(this);
        rv.setLayoutManager(new LinearLayoutManager(supportActivity));
        adapter = new GroupMessageAdapter();
        rv.setAdapter(adapter);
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
        if (getArguments() == null) {
            return;
        }
        int groupId = getArguments().getInt("groupId");
        adapter.setEmptyView(R.layout.layout_no_data, (ViewGroup) rv.getParent());
        presenter.getGroupMessage(this, groupId);
    }


    @Override
    public void getSuccess(List<GroupMessage> list) {
        adapter.setEmptyView(noDataView);
        swipe.setRefreshing(false);
        adapter.setNewData(list);
    }

    @Override
    public void getFailure(int code, String msg) {
        swipe.setRefreshing(false);
        adapter.setNewData(null);
        ToastUtils.show(supportActivity, msg);
        if (code == 0) {
            adapter.setEmptyView(noServerView);
        } else {
            adapter.setEmptyView(noNetView);
        }
    }
}
