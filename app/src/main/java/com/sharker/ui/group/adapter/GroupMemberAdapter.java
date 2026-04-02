package com.sharker.ui.group.adapter;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.group.GroupMember;
import com.sharker.util.AppUtil;
import com.sharker.image.loader.ImageLoaderImpl;
import com.sharker.image.loader.ImageLoaderOptions;

public class GroupMemberAdapter extends BaseQuickAdapter<GroupMember, BaseViewHolder> {

    public GroupMemberAdapter() {
        super(R.layout.item_group);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder helper, GroupMember item) {
        helper.setGone(R.id.label, helper.getAdapterPosition() == 0);
        helper.setText(R.id.name, item.getGroupMemberNickname());
        new ImageLoaderImpl().loadImage(mContext,
                AppUtil.unitUrl(item.getGroupMemberAvatar()),
                new ImageLoaderOptions.Builder()
                        .circle().build())
                .into(helper.getView(R.id.head));
    }
}
