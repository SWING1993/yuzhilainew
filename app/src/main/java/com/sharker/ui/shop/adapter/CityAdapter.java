package com.sharker.ui.shop.adapter;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;

public class CityAdapter extends BaseQuickAdapter<String, BaseViewHolder> {
    private int type;

    public CityAdapter() {
        super(R.layout.item_city_picker);
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getType() {
        return type;
    }


    @Override
    protected void convert(@NonNull BaseViewHolder helper, String item) {
        helper.setText(R.id.tv, item);
    }
}
