package com.sharker.ui.user.fragment;

import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.sharker.R;
import com.sharker.base.BaseFragment;
import com.sharker.bean.ConsultCaseData;
import com.sharker.ui.consult.action.ConsultDetailActivity;
import com.sharker.ui.consult.adapter.ConsultCaseAdapter;
import com.sharker.util.DensityUtils;
import com.sharker.util.ToastUtils;

import java.util.List;

import butterknife.BindView;

public class ConsultCaseCollectFragment extends BaseFragment implements ConsultCaseCollectContract.View, BaseQuickAdapter.RequestLoadMoreListener {

    @BindView(R.id.rv)
    RecyclerView rv;
    @BindView(R.id.swipe)
    SwipeRefreshLayout swipe;

    private ConsultCaseCollectPresenter presenter;
    private int pageNo = 1;
    private final int pageSize = 10;
    private ConsultCaseAdapter adapter;
    private View noServerView, noDataView, noNetView;

    public static ConsultCaseCollectFragment newInstance() {
        return new ConsultCaseCollectFragment();
    }

    public ConsultCaseCollectFragment() {
        // Required empty public constructor
    }

    @Override
    public int layout() {
        return R.layout.fragment_collect;
    }

    @Override
    protected void init() {
        presenter = new ConsultCaseCollectPresenter(this);
        rv.setLayoutManager(new GridLayoutManager(supportActivity, 2));
        rv.setHasFixedSize(true);
        rv.addItemDecoration(new RecyclerView.ItemDecoration() {
            final int margin = DensityUtils.dp2px(supportActivity, 14f);
            final int space = DensityUtils.dp2px(supportActivity, 10f);

            @Override
            public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
                int childPosition = parent.getChildAdapterPosition(view);
                if (childPosition % 2 == 0) {
                    outRect.set(margin, space, space/2, space);
                } else {
                    outRect.set(space/2, space, margin, space);
                }
            }
        });
        adapter = new ConsultCaseAdapter();
        adapter.setOnLoadMoreListener(this, rv);
        rv.setAdapter(adapter);
        adapter.setOnItemClickListener((a, view, position) -> {
            ConsultCaseData album = adapter.getItem(position);
            if (album == null) {
                return;
            }
            ConsultDetailActivity.launch(supportActivity, album.getCaseId());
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
        adapter.setEmptyView(R.layout.layout_no_data, (ViewGroup) rv.getParent());
        presenter.getCollect(this, pageNo, pageSize);
    }

    @Override
    public void getDataSuccess(List<ConsultCaseData> albums) {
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
