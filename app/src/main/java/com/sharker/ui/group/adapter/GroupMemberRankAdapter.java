package com.sharker.ui.group.adapter;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.group.GroupMember;
import com.sharker.util.AppUtil;
import com.sharker.image.loader.ImageLoaderImpl;
import com.sharker.image.loader.ImageLoaderOptions;

public class GroupMemberRankAdapter extends BaseQuickAdapter<GroupMember, BaseViewHolder> {

    public GroupMemberRankAdapter() {
        super(R.layout.item_group_member);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder helper, GroupMember item) {
        new ImageLoaderImpl().loadImage(mContext,
                AppUtil.unitUrl(item.getGroupMemberAvatar()),
                new ImageLoaderOptions.Builder().circle().build())
                .into(helper.getView(R.id.head));
        helper.setText(R.id.rank, String.valueOf(helper.getAdapterPosition() + 1))
                .setText(R.id.name, item.getGroupMemberNickname())
                .setText(R.id.time, AppUtil.formatDuration(item.getAlbumPageStaySeconds() * 1000));
    }


}
