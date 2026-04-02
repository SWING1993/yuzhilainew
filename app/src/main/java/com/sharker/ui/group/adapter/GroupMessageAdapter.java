package com.sharker.ui.group.adapter;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.group.GroupMessage;

public class GroupMessageAdapter extends BaseQuickAdapter<GroupMessage, BaseViewHolder> {

    public GroupMessageAdapter() {
        super(R.layout.item_group_message);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder helper, GroupMessage item) {
        helper.setText(R.id.content, item.getGroupMessageBody())
                .setText(R.id.time, item.getGroupMessageCreateTime());
    }

}
