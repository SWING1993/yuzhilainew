package com.sharker.ui.group.adapter;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.UserData;
import com.sharker.util.AppUtil;
import com.sharker.image.loader.ImageLoaderImpl;
import com.sharker.image.loader.ImageLoaderOptions;

public class UserInfoAdapter extends BaseQuickAdapter<UserData, BaseViewHolder> {

    public UserInfoAdapter() {
        super(R.layout.item_group);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder helper, UserData item) {
        helper.setText(R.id.name, item.getUserNickname());
        new ImageLoaderImpl().loadImage(mContext,
                AppUtil.unitUrl(item.getUserAvatar()),
                new ImageLoaderOptions.Builder()
                        .circle().build())
                .into(helper.getView(R.id.head));
    }
}
