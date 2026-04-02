package com.sharker.ui.group.adapter;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.group.ApplyGroup;
import com.sharker.util.AppUtil;
import com.sharker.image.loader.ImageLoaderImpl;
import com.sharker.image.loader.ImageLoaderOptions;

public class ApplyGroupAdapter extends BaseQuickAdapter<ApplyGroup, BaseViewHolder> {

    public ApplyGroupAdapter() {
        super(R.layout.item_apply_group);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder helper, ApplyGroup item) {
        helper.setText(R.id.name, item.getGroupMemberNickname())
                .setText(R.id.invite_name, "邀请人：" + item.getGroupMemberInviterNickname());
        new ImageLoaderImpl().loadImage(mContext,
                AppUtil.unitUrl(item.getGroupMemberAvatar()),
                new ImageLoaderOptions.Builder().circle().build())
                .into(helper.getView(R.id.head));
        if (item.getGroupMemberStatus() == 1) {
            helper.setText(R.id.state, "已同意")
                    .setTextColor(R.id.state, ContextCompat.getColor(mContext, R.color.color666666))
                    .setBackgroundRes(R.id.state, 0);
        } else {
            helper.setText(R.id.state, "同意")
                    .setTextColor(R.id.state, ContextCompat.getColor(mContext, R.color.white))
                    .setBackgroundRes(R.id.state, R.drawable.bg_ff654f_3)
                    .addOnClickListener(R.id.state);
        }
    }

}
