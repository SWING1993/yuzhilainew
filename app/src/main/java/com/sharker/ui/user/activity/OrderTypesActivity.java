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
import com.sharker.bean.user.Order;
import com.sharker.ui.user.adapter.UserOrderAdapter;
import com.sharker.ui.user.fragment.OrderBackContract;
import com.sharker.ui.user.fragment.OrderBackPresenter;
import com.sharker.util.ToastUtils;
import com.sharker.widget.TopBar;

import java.util.List;

import butterknife.BindView;

public class OrderTypesActivity extends BaseActivity implements OrderBackContract.View {

    @BindView(R.id.rv)
    RecyclerView rv;
    @BindView(R.id.swipe)
    SwipeRefreshLayout swipe;
    @BindView(R.id.top_bar)
    TopBar topBar;

    private View noServerView, noDataView, noNetView;
    private OrderBackPresenter presenter;
    private UserOrderAdapter orderAdapter;
    private int productType;

    public static void launch(Context context, String newUserId, int productType) {
        Intent intent = new Intent(context, OrderTypesActivity.class);
        intent.putExtra("userId", newUserId);
        intent.putExtra("type", productType);
        context.startActivity(intent);
    }

    @Override
    public int layout() {
        return R.layout.activity_oder_types;
    }

    @Override
    protected void init() {
        productType = getIntent().getIntExtra("type", 0);
        if (productType == 1) {
            topBar.setTitle("年卡订单");
        } else if (productType == 2) {
            topBar.setTitle("书籍订单");
        } else if (productType == 4) {
            topBar.setTitle("直播订单");
        }else if (productType == 11) {
            topBar.setTitle("策略班订单");
        }
        topBar.setNavigationOnClickListener(v -> finish());
        presenter = new OrderBackPresenter(this);
        swipe.setColorSchemeResources(R.color.main_color);
        swipe.setOnRefreshListener(this::getData);
        orderAdapter = new UserOrderAdapter();
        noDataView = getLayoutInflater().inflate(R.layout.layout_no_data1,
                (ViewGroup) rv.getParent(), false);
        noNetView = getLayoutInflater().inflate(R.layout.layout_no_data2,
                (ViewGroup) rv.getParent(), false);
        noServerView = getLayoutInflater().inflate(R.layout.layout_no_data3,
                (ViewGroup) rv.getParent(), false);
        noNetView.setOnClickListener(v -> getData());
        noServerView.setOnClickListener(v -> getData());
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(orderAdapter);
        getData();
    }

    private void getData() {
        orderAdapter.setEmptyView(R.layout.layout_no_data, (ViewGroup) rv.getParent());
        String newUserId = getIntent().getStringExtra("userId");
        presenter.getOrderBack(this, newUserId, productType);
    }

    @Override
    public void getSuccess(List<Order> item) {
        swipe.setRefreshing(false);
        orderAdapter.setEmptyView(noDataView);
        orderAdapter.setNewData(item);
    }

    @Override
    public void getFailure(int code, String message) {
        swipe.setRefreshing(false);
        orderAdapter.setNewData(null);
        ToastUtils.show(this, message);
        if (code == 0) {
            orderAdapter.setEmptyView(noServerView);
        } else {
            orderAdapter.setEmptyView(noNetView);
        }
    }
}
