package com.sharker.ui.user.adapter;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;

import java.text.DecimalFormat;
import java.util.List;

public class StoreDataHorizontalAdapter extends BaseQuickAdapter<Float, BaseViewHolder> {
    private final DecimalFormat nf = new DecimalFormat("#.##");

    public StoreDataHorizontalAdapter(List<Float> data) {
        super(R.layout.item_store_data_item, data);
    }

    @Override
    protected void convert(BaseViewHolder helper, Float item) {
        if (item < 0) {
            helper.setText(R.id.tv, "-");
        } else {
            String content = nf.format(item);
            helper.setText(R.id.tv, content);
        }
    }
}