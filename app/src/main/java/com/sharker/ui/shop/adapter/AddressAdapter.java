package com.sharker.ui.shop.adapter;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.book.Address;

public class AddressAdapter extends BaseQuickAdapter<Address, BaseViewHolder> {
    private boolean showEdit;

    public void setShowEdit(boolean showEdit) {
        this.showEdit = showEdit;
    }

    public AddressAdapter() {
        super(R.layout.item_address);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder helper, Address item) {
        helper.setGone(R.id.iv_default, item.getAddressStatus() == 2);
        helper.setText(R.id.name, item.getName())
                .setText(R.id.phone, item.getTel())
                .addOnClickListener(R.id.edit)
                .setText(R.id.address, item.getAddressBody() == null ? "" : item.getAddressBody().getTotalAddress());
        helper.setGone(R.id.group, showEdit);
    }
}
