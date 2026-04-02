package com.sharker.ui.user.adapter;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.user.InviteRecord;

public class InviteRecordAdapter extends BaseQuickAdapter<InviteRecord, BaseViewHolder> {

    public InviteRecordAdapter() {
        super(R.layout.item_invite_record);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder helper, InviteRecord item) {
        helper.setText(R.id.tv_title, item.getNewUserNickname())
                .setText(R.id.tv_phone,item.getNewUserTel())
                .setText(R.id.tv_time, item.getInviteTime());
    }
}
