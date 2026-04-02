package com.sharker.ui.user.activity;

import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.sharker.R;
import com.sharker.base.BaseActivity;
import com.sharker.bean.PageData;
import com.sharker.bean.user.InviteRecord;
import com.sharker.ui.user.adapter.InviteRecordAdapter;
import com.sharker.util.ToastUtils;
import com.sharker.widget.TopBar;

import butterknife.BindView;

/**
 * 邀请记录
 */
public class InviteRecordActivity extends BaseActivity implements InviteRecordContract.View, BaseQuickAdapter.RequestLoadMoreListener {

    @BindView(R.id.top_bar)
    TopBar topBar;
    @BindView(R.id.rv)
    RecyclerView rv;
    @BindView(R.id.swipe)
    SwipeRefreshLayout swipe;

    private InviteRecordPresenter presenter;
    private InviteRecordAdapter adapter;
    private View noServerView, noDataView, noNetView;
    private final int pageSize = 10;
    private int pageNo = 1;

    @Override
    public int layout() {
        return R.layout.activity_invite_record;
    }


    @Override
    protected void init() {
        presenter = new InviteRecordPresenter(this);
        topBar.setTitle(getString(R.string.invite_record))
                .setNavigationOnClickListener(v -> onBackPressed());

        swipe.setColorSchemeResources(R.color.main_color);
        swipe.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                pageNo = 1;
                getData();
            }
        });

        noDataView = getLayoutInflater().inflate(R.layout.layout_no_data1, (ViewGroup) rv.getParent(), false);
        noNetView = getLayoutInflater().inflate(R.layout.layout_no_data2, (ViewGroup) rv.getParent(), false);
        noServerView = getLayoutInflater().inflate(R.layout.layout_no_data3, (ViewGroup) rv.getParent(), false);
        noNetView.setOnClickListener(v -> getData());
        noServerView.setOnClickListener(v -> getData());

        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new InviteRecordAdapter();
        adapter.setOnLoadMoreListener(this, rv);
        rv.setAdapter(adapter);
        getData();
    }

    private void getData() {
        adapter.setEmptyView(R.layout.layout_no_data, (ViewGroup) rv.getParent());
        presenter.getData(this, pageNo, pageSize);
    }

    @Override
    public void getSuccess(PageData<InviteRecord> obj) {
        if (pageNo == 1) {
            adapter.setNewData(obj.getRecords());
            swipe.setRefreshing(false);
            adapter.setEmptyView(noDataView);
        } else {
            adapter.addData(obj.getRecords());
            if (obj.getCurrent() < obj.getTotal()) {
                adapter.loadMoreComplete();
            } else {
                adapter.loadMoreEnd(false);
            }
        }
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
    protected void onDestroy() {
        presenter.detach();
        super.onDestroy();
    }

    @Override
    public void onLoadMoreRequested() {
        pageNo++;
        presenter.getData(this, pageNo, pageSize);
    }
}
