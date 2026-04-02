package com.sharker.ui.user.adapter;

import android.graphics.Bitmap;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.image.loader.ImageLoaderImpl;
import com.sharker.image.loader.ImageLoaderOptions;
import com.sharker.util.AppUtil;

import java.util.List;

public class InviteAdapter extends BaseQuickAdapter<String, BaseViewHolder> {
    private final Bitmap bitmap;
    private final String name;

    public InviteAdapter(List<String> data, Bitmap bitmap, String name) {
        super(R.layout.item_invite, data);
        this.bitmap = bitmap;
        this.name = name;
    }

    @Override
    protected void convert(BaseViewHolder helper, String item) {
        new ImageLoaderImpl().loadImage(mContext,
                AppUtil.unitUrl(item),
                new ImageLoaderOptions.Builder()
                        .placeholder(R.mipmap.icon_default_popup)
                        .error(R.mipmap.icon_default_popup)
                        .build())
                .into(helper.getView(R.id.cover));
        helper.setImageBitmap(R.id.code, bitmap).setText(R.id.name, name);
    }
}
