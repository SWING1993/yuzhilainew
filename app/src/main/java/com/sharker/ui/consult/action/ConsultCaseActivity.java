package com.sharker.ui.consult.action;

import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.sharker.R;
import com.sharker.base.BaseActivity;
import com.sharker.bean.ConsultCaseData;
import com.sharker.ui.consult.adapter.ConsultCaseAdapter;
import com.sharker.util.DensityUtils;
import com.sharker.util.ToastUtils;
import com.sharker.widget.TopBar;

import java.util.List;

import butterknife.BindView;

public class ConsultCaseActivity extends BaseActivity implements ConsultCaseContract.View, BaseQuickAdapter.RequestLoadMoreListener,
        BaseQuickAdapter.OnItemClickListener {
    @BindView(R.id.top_bar)
    TopBar topBar;
    @BindView(R.id.rv)
    RecyclerView rv;

    private ConsultCasePresenter presenter;
    private int pageNo = 1;
    private final int pageSize = 10;
    private ConsultCaseAdapter adapter;
    private View noServerView, noDataView, noNetView;

    @Override
    public int layout() {
        return R.layout.activity_consult_case;
    }

    @Override
    protected void init() {
        topBar.setTitle(getString(R.string.consult_case))
                .setNavigationOnClickListener(v ->
                        onBackPressed());

        rv.setLayoutManager(new GridLayoutManager(this, 2));
        rv.setHasFixedSize(true);
        rv.addItemDecoration(new RecyclerView.ItemDecoration() {
            final int margin = DensityUtils.dp2px(ConsultCaseActivity.this, 14f);
            final int space = DensityUtils.dp2px(ConsultCaseActivity.this, 8f);

            @Override
            public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
                int childPosition = parent.getChildAdapterPosition(view);
                if (childPosition % 2 == 0) {
                    outRect.set(margin, space, space, space);
                } else {
                    outRect.set(space, space, margin, space);
                }
            }
        });
        noDataView = getLayoutInflater().inflate(R.layout.layout_no_data1, (ViewGroup) rv.getParent(), false);
        noNetView = getLayoutInflater().inflate(R.layout.layout_no_data2, (ViewGroup) rv.getParent(), false);
        noServerView = getLayoutInflater().inflate(R.layout.layout_no_data3, (ViewGroup) rv.getParent(), false);
        noNetView.setOnClickListener(v -> getData());
        noServerView.setOnClickListener(v -> getData());
        adapter = new ConsultCaseAdapter();
        adapter.setOnLoadMoreListener(this, rv);
        adapter.setOnItemClickListener(this);
        rv.setAdapter(adapter);
        presenter = new ConsultCasePresenter(this);

        getData();
    }

    private void getData() {
        pageNo = 1;
        adapter.setEmptyView(R.layout.layout_no_data, (ViewGroup) rv.getParent());
        presenter.getConsultData(ConsultCaseActivity.this, pageNo, pageSize);
    }

    @Override
    public void onLoadMoreRequested() {
        pageNo++;
        presenter.getConsultData(this, pageNo, pageSize);
    }

    @Override
    public void getSuccess(List<ConsultCaseData> cases) {
        if (pageNo == 1) {
            adapter.setEmptyView(noDataView);
            adapter.setNewData(cases);
        } else {
            adapter.addData(cases);
            if (cases.size() < pageSize) {
                adapter.loadMoreEnd(true);
            } else {
                adapter.loadMoreComplete();
            }
        }
    }

    @Override
    public void getFail(int code, String message) {
        ToastUtils.show(this, message);
        if (code == 0) {
            adapter.setEmptyView(noServerView);
        } else {
            adapter.setEmptyView(noNetView);
        }
        adapter.setNewData(null);
    }

    @Override
    public void onItemClick(BaseQuickAdapter a, View view, int position) {
        ConsultCaseData consult = adapter.getItem(position);
        if (consult != null) {
            ConsultDetailActivity.launch(this, consult.getCaseId());
        }
    }

    @Override
    protected void onDestroy() {
        presenter.detach();
        super.onDestroy();
    }
}