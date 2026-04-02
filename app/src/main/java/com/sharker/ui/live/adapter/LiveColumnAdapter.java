package com.sharker.ui.live.adapter;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.LiveColumnData;
import com.sharker.image.loader.ImageLoaderImpl;
import com.sharker.image.loader.ImageLoaderOptions;
import com.sharker.util.AppUtil;
import com.sharker.util.DensityUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

public class LiveColumnAdapter extends BaseQuickAdapter<LiveColumnData, BaseViewHolder> {
    private final SimpleDateFormat sdf1;
    private final SimpleDateFormat sdf2;

    public LiveColumnAdapter() {
        super(R.layout.item_live_playback);
        sdf1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        sdf2 = new SimpleDateFormat("MM月dd日 HH:mm", Locale.getDefault());
    }

    @Override
    protected void convert(@NonNull BaseViewHolder helper, LiveColumnData item) {
        try {
            Date date = sdf1.parse(Objects.requireNonNull(item.getColumnStartTime()));
            helper.setText(R.id.tv_time, sdf2.format(date));
        } catch (ParseException e) {
            e.printStackTrace();
        }
        new ImageLoaderImpl().loadImage(mContext,
                AppUtil.unitUrl(item.getColumnCoverImg()),
                new ImageLoaderOptions.Builder()
                        .placeholder(R.mipmap.icon_default_album)
                        .error(R.mipmap.icon_default_album)
                        .roundCorner(DensityUtils.dp2px(mContext, 3f))
                        .build())
                .into(helper.getView(R.id.iv_cover));
        helper.setText(R.id.tv_title, item.getColumnTitle())
                .setText(R.id.tv_subtitle, item.getColumnSubtitle());
    }
}
