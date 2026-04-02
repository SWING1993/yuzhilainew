package com.sharker.ui.group.fragment;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.sharker.R;
import com.sharker.base.BaseFragment;
import com.sharker.bean.group.ApplyGroup;
import com.sharker.ui.group.adapter.ApplyGroupAdapter;
import com.sharker.util.ToastUtils;

import java.util.List;

import butterknife.BindView;


public class ApplyGroupFragment extends BaseFragment implements ApplyGroupContract.View {

    @BindView(R.id.rv)
    RecyclerView rv;
    @BindView(R.id.swipe)
    SwipeRefreshLayout swipe;

    private ApplyGroupPresenter presenter;
    private ApplyGroupAdapter adapter;
    private View noServerView, noDataView, noNetView;

    public ApplyGroupFragment() {
        // Required empty public constructor
    }

    public static ApplyGroupFragment newInstance(int groupId) {
        Bundle bundle = new Bundle();
        bundle.putInt("groupId", groupId);
        ApplyGroupFragment fragment = new ApplyGroupFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public int layout() {
        return R.layout.fragment_apply_group;
    }

    @Override
    protected void init() {
        presenter = new ApplyGroupPresenter(this);
        rv.setLayoutManager(new LinearLayoutManager(supportActivity));
        adapter = new ApplyGroupAdapter();
        rv.setAdapter(adapter);
        adapter.setOnItemChildClickListener((mAdapter, view, position) -> {
            ApplyGroup group = adapter.getItem(position);
            if (group == null) {
                return;
            }
            presenter.apply(this, group.getGroupId(), group.getGroupMemberId(), 1, position);
        });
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
        presenter.getGroupApply(this, groupId);
    }

    @Override
    public void getSuccess(List<ApplyGroup> list) {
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

    @Override
    public void applySuccess(int position) {
        adapter.getData().get(position).setGroupMemberStatus(1);
        adapter.notifyItemChanged(position);
    }

    @Override
    public void applyFail() {
        ToastUtils.show(supportActivity, "操作失败");
    }

    @Override
    public void onDestroy() {
        presenter.detach();
        super.onDestroy();
    }
}
