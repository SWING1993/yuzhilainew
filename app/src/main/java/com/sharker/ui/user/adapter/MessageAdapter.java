package com.sharker.ui.user.adapter;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.user.Message;
import com.sharker.bean.user.PushMessage;

public class MessageAdapter extends BaseQuickAdapter<PushMessage, BaseViewHolder> {

    public MessageAdapter() {
        super(R.layout.item_message);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder helper, PushMessage item) {
        helper.setText(R.id.title, item.getTitle())
                .setText(R.id.content, item.getBody())
                .setText(R.id.time, item.getPushTime())
                .addOnClickListener(R.id.ll_message);
    }
}
