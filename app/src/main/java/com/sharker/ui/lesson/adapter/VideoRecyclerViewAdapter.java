package com.sharker.ui.lesson.adapter;

import android.widget.ImageButton;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.ShortCourseData;
import com.sharker.util.AppUtil;
import com.sharker.image.loader.ImageLoaderImpl;
import com.sharker.image.loader.ImageLoaderOptions;

public class VideoRecyclerViewAdapter extends BaseQuickAdapter<ShortCourseData, BaseViewHolder> {

    public VideoRecyclerViewAdapter() {
        super(R.layout.item_video_list);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder helper, ShortCourseData item) {
        new ImageLoaderImpl().loadImage(mContext,
                AppUtil.unitUrl(item.getShortVideoMediaCover()),
                new ImageLoaderOptions.Builder()
                        .placeholder(R.mipmap.icon_default_banner)
                        .error(R.mipmap.icon_default_banner)
                        .build())
                .into(helper.getView(R.id.prepare_view));
        helper.setText(R.id.tv_subtitle, item.getShortVideoTitle())
                .setText(R.id.tv_title, item.getAlbumTitle())
                .addOnClickListener(R.id.collect)
                .addOnClickListener(R.id.share)
                .addOnClickListener(R.id.tv_title)
                .addOnClickListener(R.id.mask);
        ImageButton bn = helper.getView(R.id.collect);
        bn.setSelected(item.getCollectStatus());
    }

}