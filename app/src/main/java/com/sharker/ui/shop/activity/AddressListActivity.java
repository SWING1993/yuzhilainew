package com.sharker.ui.shop.activity;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.sharker.R;
import com.sharker.app.Constant;
import com.sharker.base.BaseActivity;
import com.sharker.bean.book.Address;
import com.sharker.ui.shop.adapter.AddressAdapter;
import com.sharker.util.ToastUtils;
import com.sharker.widget.RecyclerLinearDivider;
import com.sharker.widget.TopBar;

import java.util.List;

import butterknife.BindView;

public class AddressListActivity extends BaseActivity implements AddressListContract.View {

    @BindView(R.id.top_bar)
    TopBar topBar;
    @BindView(R.id.rv)
    RecyclerView rv;
    @BindView(R.id.swipe)
    SwipeRefreshLayout swipe;

    private AddressListPresenter presenter;
    private AddressAdapter adapter;
    private View noServerView, noDataView, noNetView;

    public static void launch(Activity activity, int code) {
        Intent intent = new Intent(activity, AddressListActivity.class);
        activity.startActivityForResult(intent, code);
    }

    @Override
    public int layout() {
        return R.layout.activity_address_list;
    }

    @Override
    protected void init() {
        presenter = new AddressListPresenter(this);
        topBar.setTitle(getString(R.string.address))
                .setRightTitle(getString(R.string.add))
                .setEndButtonOnClickListener(v ->
                        AddressDetailActivity.launch(AddressListActivity.this, null, Constant.REQUEST_ADD_EDIT_ADDRESS))
                .setNavigationOnClickListener(v ->
                        onBackPressed());

        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.addItemDecoration(new RecyclerLinearDivider());
        adapter = new AddressAdapter();
        adapter.setShowEdit(true);
        adapter.setOnItemChildClickListener((mAdapter, view, position) ->
                AddressDetailActivity.launch(AddressListActivity.this, adapter.getItem(position), Constant.REQUEST_ADD_EDIT_ADDRESS));
        adapter.setOnItemClickListener((mAdapter, view, position) -> {
            Intent intent = new Intent();
            intent.putExtra("address", adapter.getItem(position));
            setResult(RESULT_OK, intent);
            onBackPressed();
        });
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
        adapter.setEmptyView(R.layout.layout_no_data, (ViewGroup) rv.getParent());
        presenter.get(this);
    }

    @Override
    public void getSuccess(List<Address> addresses) {
        adapter.setEmptyView(noDataView);
        swipe.setRefreshing(false);
        adapter.setNewData(addresses);
    }

    @Override
    public void getFailure(int code, String msg) {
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
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && requestCode == Constant.REQUEST_ADD_EDIT_ADDRESS) {
            presenter.get(this);
        }
    }

    @Override
    protected void onDestroy() {
        presenter.detach();
        super.onDestroy();
    }
}
