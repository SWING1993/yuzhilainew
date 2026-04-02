package com.sharker.ui.user.adapter;

import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;

import androidx.core.util.Pair;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.user.StoreData;

import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.List;

public class StoreDataVerticalAdapter extends BaseQuickAdapter<Pair<String, StoreData>, BaseViewHolder> {
    private final HashSet<RecyclerView> observerList = new HashSet<>();
    private OnRelativeRvScrolledListener onRelativeRvScrolledListener;
    private int firstPos = -1;
    private int firstOffset = -1;

    public StoreDataVerticalAdapter() {
        super(R.layout.item_store_data);
    }

    public void setOnRelativeRvScrolledListener(OnRelativeRvScrolledListener onRelativeRvScrolledListener) {
        this.onRelativeRvScrolledListener = onRelativeRvScrolledListener;
    }

    @Override
    protected BaseViewHolder onCreateDefViewHolder(ViewGroup parent, int viewType) {
        BaseViewHolder helper = super.onCreateDefViewHolder(parent, viewType);
        RecyclerView rv = helper.getView(R.id.rv);
        LinearLayoutManager manager = new LinearLayoutManager(mContext);
        manager.setOrientation(RecyclerView.HORIZONTAL);
        rv.setLayoutManager(manager);
        initRecyclerView(rv);
        return helper;
    }

    @Override
    protected void convert(BaseViewHolder helper, Pair<String, StoreData> item) {
        helper.setText(R.id.tv, item.first);
        List<Float> children;
        if (item.second != null) {
            children = item.second.format();
        } else {
            children = new StoreData(-1).format();
        }
        RecyclerView rv = helper.getView(R.id.rv);
        rv.setAdapter(new StoreDataHorizontalAdapter(children));
        if (helper.getAdapterPosition() % 2 == 0) {
            helper.itemView.setBackgroundColor(Color.WHITE);
        } else {
            helper.itemView.setBackgroundColor(Color.parseColor("#f1f1f1"));
        }
    }

    private void initRecyclerView(RecyclerView recyclerView) {
        if (recyclerView == null) return;
        recyclerView.setHasFixedSize(true);
        LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
        if (layoutManager != null && firstPos > 0 && firstOffset > 0) {
            layoutManager.scrollToPositionWithOffset(this.firstPos + 1, this.firstOffset);
        }
        observerList.add(recyclerView);
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NotNull RecyclerView recyclerView, int dx, int dy) {
                LinearLayoutManager linearLayoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                if (linearLayoutManager == null) return;
                int firstPos = linearLayoutManager.findFirstVisibleItemPosition();
                View firstVisibleItem = linearLayoutManager.getChildAt(0);
                if (firstVisibleItem != null) {
                    int firstRight = linearLayoutManager.getDecoratedRight(firstVisibleItem);
                    StoreDataVerticalAdapter.this.relativeScroll(recyclerView, firstPos, firstRight);
                    if (onRelativeRvScrolledListener != null) {
                        onRelativeRvScrolledListener.onScrolled(recyclerView, firstPos, firstRight);
                    }
                }
            }
        });
    }

    public void relativeScroll(RecyclerView rv, int position, int offset) {
        for (RecyclerView item : observerList) {
            if (item != rv && item != null) {
                LinearLayoutManager layoutManager = (LinearLayoutManager) item.getLayoutManager();
                if (layoutManager != null) {
                    StoreDataVerticalAdapter.this.firstPos = position;
                    StoreDataVerticalAdapter.this.firstOffset = offset;
                    layoutManager.scrollToPositionWithOffset(position + 1, offset);
                }
            }
        }
    }

    public interface OnRelativeRvScrolledListener {
        void onScrolled(RecyclerView rv, int position, int offset);
    }
}