package com.sharker.ui.user.adapter;

import com.chad.library.adapter.base.BaseMultiItemQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.user.DataItem;

import java.util.List;

public class StoreDataTopAdapter extends BaseMultiItemQuickAdapter<DataItem, BaseViewHolder> {

    public StoreDataTopAdapter(List<DataItem> data) {
        super(data);
        addItemType(0, R.layout.item_store_data_top);
        addItemType(1, R.layout.item_store_data_top_multi);
    }

    @Override
    protected void convert(BaseViewHolder helper, DataItem item) {
        helper.setText(R.id.tv, item.getItem());
        if (item.getChildItems() != null && item.getChildItems().length > 1) {
            helper.setText(R.id.tv_child1, item.getChildItems()[0]);
            helper.setText(R.id.tv_child2, item.getChildItems()[1]);
            if (item.getChildItems().length > 2) {
                helper.setGone(R.id.divider2, true)
                        .setGone(R.id.tv_child3, true)
                        .setText(R.id.tv_child3, item.getChildItems()[2]);
            } else {
                helper.setGone(R.id.divider2, false)
                        .setGone(R.id.tv_child3, false);
            }
        }
    }
}