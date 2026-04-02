package com.sharker.ui.lesson.fragment;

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
import com.sharker.ui.consult.adapter.ConsultCaseAdapter;
import com.sharker.util.DensityUtils;
import com.sharker.util.ToastUtils;

import java.util.List;

import butterknife.BindView;

/**
 * 短视频观看历史
 */
public class ConsultCasePlayFragment extends BaseFragment implements ConsultCasePlayContract.View, BaseQuickAdapter.RequestLoadMoreListener {
    @BindView(R.id.swipe)
    SwipeRefreshLayout swipe;
    @BindView(R.id.rv)
    RecyclerView rv;

    private int pageNo = 1;
    private final int pageSize = 10;

    public ConsultCasePlayFragment() {
        // Required empty public constructor
    }

    public static ConsultCasePlayFragment newInstance() {
        return new ConsultCasePlayFragment();
    }

    private ConsultCasePlayPresenter presenter;
    private ConsultCaseAdapter adapter;

    @Override
    public int layout() {
        return R.layout.fragment_short_history;
    }

    @Override
    protected void init() {
        presenter = new ConsultCasePlayPresenter(this);
        rv.setLayoutManager(new GridLayoutManager(supportActivity, 2));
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
        rv.setAdapter(adapter);
        adapter.setEmptyView(R.layout.layout_no_data1, (ViewGroup) rv.getParent());
        adapter.setOnLoadMoreListener(this, rv);
        adapter.setOnItemClickListener((a, view, position) -> {
            ConsultCaseData album = adapter.getItem(position);
            if (album == null) {
                return;
            }
//            ConsultDetailActivity.launch(supportActivity, album);
        });
        swipe.setColorSchemeResources(R.color.main_color);
        swipe.setOnRefreshListener(this::getData);
        getData();
    }

    private void getData() {
        pageNo = 1;
        presenter.getProgress(this, pageNo, pageSize);
    }

    @Override
    public void getDataSuccess(List<ConsultCaseData> data) {
        if (pageNo == 1) {
            if (swipe != null && swipe.isRefreshing()) {
                swipe.setRefreshing(false);
            }
            adapter.setNewData(data);
            adapter.disableLoadMoreIfNotFullPage(rv);
        } else {
            adapter.addData(data);
            if (data.size() < pageSize) {
                adapter.loadMoreEnd(true);
            } else {
                adapter.loadMoreComplete();
            }
        }
    }

    @Override
    public void getFailure(String msg) {
        if (swipe != null && swipe.isRefreshing()) {
            swipe.setRefreshing(false);
        }
        adapter.setNewData(null);
        ToastUtils.show(supportActivity,msg);
    }

    @Override
    public void onDestroy() {
        presenter.detach();
        super.onDestroy();
    }

    @Override
    public void onLoadMoreRequested() {
        pageNo++;
        presenter.getProgress(this, pageNo, pageSize);
    }
}
