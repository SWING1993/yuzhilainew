package com.sharker.ui.user.fragment;

import static android.app.Activity.RESULT_OK;

import android.content.Intent;
import android.graphics.Rect;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.sharker.R;
import com.sharker.base.BaseFragment;
import com.sharker.bean.LiveColumnData;
import com.sharker.bean.user.Assemble;
import com.sharker.http.HttpApi;
import com.sharker.ui.live.action.LiveColumnContract;
import com.sharker.ui.live.action.LiveColumnPresenter;
import com.sharker.ui.main.H5Activity;
import com.sharker.ui.user.adapter.AssembleAdapter;
import com.sharker.util.AppUtil;
import com.sharker.util.DensityUtils;
import com.sharker.util.ToastUtils;

import java.util.List;

import butterknife.BindView;

/**
 * A simple {@link Fragment} subclass.
 */
public class AssembleFragment extends BaseFragment implements AssembleContract.View,
        LiveColumnContract.View, BaseQuickAdapter.OnItemClickListener {
    @BindView(R.id.swipe)
    SwipeRefreshLayout swipe;
    @BindView(R.id.rv)
    RecyclerView rv;

    private AssembleAdapter adapter;
    private View noServerView, noDataView, noNetView;
    private AssemblePresenter assemblePresenter;
    private LiveColumnPresenter liveColumnPresenter;
    private int position;

    public AssembleFragment() {
        // Required empty public constructor
    }

    public static AssembleFragment getInstance(int position) {
        Bundle bundle = new Bundle();
        bundle.putInt("position", position);
        AssembleFragment fragment = new AssembleFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public int layout() {
        return R.layout.fragment_assemble;
    }

    @Override
    protected void init() {
        if (getArguments() == null) {
            return;
        }
        position = getArguments().getInt("position", 0);
        liveColumnPresenter = new LiveColumnPresenter(this);
        assemblePresenter = new AssemblePresenter(this);
        swipe.setColorSchemeResources(R.color.main_color);
        swipe.setOnRefreshListener(this::getData);
        rv.setLayoutManager(new LinearLayoutManager(supportActivity));
        adapter = new AssembleAdapter();
        adapter.setOnItemClickListener(this);
        noDataView = getLayoutInflater().inflate(R.layout.layout_no_data1, (ViewGroup) rv.getParent(), false);
        noNetView = getLayoutInflater().inflate(R.layout.layout_no_data2, (ViewGroup) rv.getParent(), false);
        noServerView = getLayoutInflater().inflate(R.layout.layout_no_data3, (ViewGroup) rv.getParent(), false);
        noNetView.setOnClickListener(v -> getData());
        noServerView.setOnClickListener(v -> getData());
        rv.setAdapter(adapter);
        rv.addItemDecoration(new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
                outRect.set(DensityUtils.dp2px(supportActivity, 10f), 0, 0, DensityUtils.dp2px(supportActivity, 10f));
            }
        });
        getData();
    }

    @Override
    public void onItemClick(BaseQuickAdapter a, View view, int position) {
        Assemble assemble = adapter.getItem(position);
        if (assemble == null || assemble.getPurchaseGroupStatus() == -2) {
            return;
        }
        if (assemble.getPurchaseGroupStatus() == -1) {
            if (assemble.getItemType() == 2) {
                //要接收退款的情况
                startActivityForResult(new Intent(supportActivity, H5Activity.class)
                                .putExtra("url", HttpApi.GROUP_DETAIL + assemble.getPurchaseGroupId())
                        , 1);
            }
        } else if (assemble.getPurchaseGroupStatus() == 1) {
            if (assemble.getItemType() == 2) {
                liveColumnPresenter.getColumnInfo(this, String.valueOf(assemble.getColumnInfo().getColumnId()));
            }
        }
    }

    public void getData() {
        adapter.setEmptyView(R.layout.layout_no_data, (ViewGroup) rv.getParent());
        if (position == 0) {
            assemblePresenter.getAssembleData(this, -1);
        } else if (position == 1) {
            assemblePresenter.getAssembleData(this, 1);
        } else {
            assemblePresenter.getAssembleData(this, -2);
        }
    }

    @Override
    public void getSuccess(List<Assemble> mData) {
        swipe.setRefreshing(false);
        adapter.setEmptyView(noDataView);
        adapter.setNewData(mData);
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
    public void onDestroyView() {
        assemblePresenter.detach();
        liveColumnPresenter.detach();
        super.onDestroyView();
    }

    @Override
    public void getColumnSuccess(LiveColumnData column, String liveId) {
        if (column != null) {
            AppUtil.toLive(supportActivity, column);
        }
    }

    @Override
    public void getColumnFailure(String msg) {
        ToastUtils.show(supportActivity, msg);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            getData();
        }
    }
}
