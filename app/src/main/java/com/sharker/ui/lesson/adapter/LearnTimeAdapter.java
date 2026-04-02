package com.sharker.ui.lesson.adapter;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.course.Rank;
import com.sharker.util.AppUtil;
import com.sharker.image.loader.ImageLoaderImpl;
import com.sharker.image.loader.ImageLoaderOptions;

public class LearnTimeAdapter extends BaseQuickAdapter<Rank, BaseViewHolder> {

    public LearnTimeAdapter() {
        super(R.layout.item_learn_time);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder helper, Rank item) {
        if (helper.getLayoutPosition() == 0) {
            helper.setGone(R.id.space, true);
            for (int i = 0; i < mData.size(); i++) {
                if (i != 0 && mData.get(i).getUserId().equals(mData.get(0).getUserId())) {
                    helper.setText(R.id.rank, String.valueOf(i));
                }
            }
        } else {
            helper.setGone(R.id.space, false);
            helper.setText(R.id.rank, String.valueOf(helper.getLayoutPosition()));
        }

        helper.setText(R.id.name, item.getUserNickname())
                .setText(R.id.time, AppUtil.formatDuration(item.getStaySeconds() * 1000));
        new ImageLoaderImpl().loadImage(mContext,
                AppUtil.unitUrl(item.getUserAvatar()),
                new ImageLoaderOptions.Builder()
                        .error(R.mipmap.icon_default_avatar)
                        .placeholder(R.mipmap.icon_default_avatar)
                        .circle().build())
                .into(helper.getView(R.id.head));
    }
}
