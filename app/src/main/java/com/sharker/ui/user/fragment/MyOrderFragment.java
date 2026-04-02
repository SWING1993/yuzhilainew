package com.sharker.ui.user.fragment;


import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.sharker.R;
import com.sharker.base.BaseFragment;
import com.sharker.bean.user.Order;
import com.sharker.ui.user.activity.ExpressActivity;
import com.sharker.ui.user.adapter.MyOrderAdapter;
import com.sharker.util.ToastUtils;

import java.util.List;

import butterknife.BindView;

public class MyOrderFragment extends BaseFragment implements MyOrderContract.View, BaseQuickAdapter.RequestLoadMoreListener {
    @BindView(R.id.rv)
    RecyclerView rv;
    @BindView(R.id.swipe)
    SwipeRefreshLayout swipe;

    private MyOrderPresenter presenter;
    private MyOrderAdapter adapter;
    private int pageNo = 1;
    private final int pageSize = 10;
    private View noServerView, noDataView, noNetView;

    public MyOrderFragment() {
        // Required empty public constructor
    }

    public static MyOrderFragment newInstance(int position) {
        Bundle bundle = new Bundle();
        bundle.putInt("position", position);
        MyOrderFragment fragment = new MyOrderFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public int layout() {
        return R.layout.fragment_my_order;
    }

    @Override
    protected void init() {
        presenter = new MyOrderPresenter(this);

        noDataView = getLayoutInflater().inflate(R.layout.layout_no_data1, (ViewGroup) rv.getParent(), false);
        noNetView = getLayoutInflater().inflate(R.layout.layout_no_data2, (ViewGroup) rv.getParent(), false);
        noServerView = getLayoutInflater().inflate(R.layout.layout_no_data3, (ViewGroup) rv.getParent(), false);
        noNetView.setOnClickListener(v -> getData());
        noServerView.setOnClickListener(v -> getData());

        rv.setLayoutManager(new LinearLayoutManager(supportActivity));
        adapter = new MyOrderAdapter();
        adapter.setOnLoadMoreListener(this, rv);

        rv.setAdapter(adapter);
        adapter.setOnItemClickListener((mAdapter, view, position) -> {
            Order order = adapter.getItem(position);
            if (order == null) {
                return;
            }
            ExpressActivity.launch(supportActivity, order.getExpressNo());
        });
        swipe.setColorSchemeResources(R.color.main_color);
        swipe.setOnRefreshListener(this::getData);
        getData();
    }

    private void getData() {
        Bundle bundle = getArguments();
        if (bundle == null) {
            return;
        }
        int orderStatus = bundle.getInt("position", 0) + 1;
        pageNo = 1;
        adapter.setEmptyView(R.layout.layout_no_data, (ViewGroup) rv.getParent());
        //1待发货2待收货3已完成
        presenter.getOrder(this, orderStatus, pageNo, pageSize);
    }

    @Override
    public void getSuccess(List<Order> orderList) {
        swipe.setRefreshing(false);
        adapter.setEmptyView(noDataView);
        if (pageNo == 1) {
            adapter.setNewData(orderList);
            adapter.disableLoadMoreIfNotFullPage(rv);
        } else {
            adapter.addData(orderList);
            if (orderList.size() < pageSize) {
                adapter.loadMoreEnd(true);
            } else {
                adapter.loadMoreComplete();
            }
        }
    }

    @Override
    public void getFailure(int code, String message) {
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
        Bundle bundle = getArguments();
        if (bundle == null) {
            return;
        }
        int orderStatus = bundle.getInt("position", 1);
        pageNo++;
        presenter.getOrder(this, orderStatus, pageNo, pageSize);
    }

    @Override
    public void onDestroyView() {
        presenter.detach();
        super.onDestroyView();
    }
}
