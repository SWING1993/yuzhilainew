package com.sharker.ui.lesson.adapter;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.AlbumData;
import com.sharker.image.loader.ImageLoaderImpl;
import com.sharker.image.loader.ImageLoaderOptions;
import com.sharker.util.AppUtil;
import com.sharker.util.DensityUtils;

import java.util.List;

public class AlbumAdapter extends BaseQuickAdapter<AlbumData, BaseViewHolder> {

    public AlbumAdapter() {
        super(R.layout.item_album);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder helper, AlbumData item) {
        new ImageLoaderImpl().loadImage(mContext,
                AppUtil.unitUrl(item.getAlbumCover()),
                new ImageLoaderOptions.Builder()
                        .placeholder(R.mipmap.icon_default_album)
                        .error(R.mipmap.icon_default_album)
                        .roundCorner(DensityUtils.dp2px(mContext, 3f))
                        .build())
                .into(helper.getView(R.id.cover));
        helper.setText(R.id.tv_title, item.getAlbumTitle())
                .setText(R.id.tv_subtitle, item.getLecturerName() + "   " + item.getLecturerIntro());

        if (item.getAlbumViews() == 0) {
            helper.setGone(R.id.tv_look, false);
        } else {
            helper.setGone(R.id.tv_look, true)
                    .setText(R.id.tv_look, item.getAlbumViews() + "人次");
        }

        List<String> tags = item.getAlbumLabels();
        if (tags == null) {
            helper.setVisible(R.id.tv_tag1, false)
                    .setVisible(R.id.tv_tag2, false)
                    .setVisible(R.id.tv_tag3, false);
        } else {
            switch (tags.size()) {
                case 0:
                    helper.setVisible(R.id.tv_tag1, false)
                            .setVisible(R.id.tv_tag2, false)
                            .setVisible(R.id.tv_tag3, false);
                    break;
                case 1:
                    helper.setVisible(R.id.tv_tag1, true)
                            .setText(R.id.tv_tag1, tags.get(0))
                            .setVisible(R.id.tv_tag2, false)
                            .setVisible(R.id.tv_tag3, false);
                    break;
                case 2:
                    helper.setVisible(R.id.tv_tag1, true)
                            .setText(R.id.tv_tag1, tags.get(0))
                            .setVisible(R.id.tv_tag2, true)
                            .setText(R.id.tv_tag2, tags.get(1))
                            .setVisible(R.id.tv_tag3, false);
                    break;
                case 3:
                default:
                    helper.setVisible(R.id.tv_tag1, true)
                            .setText(R.id.tv_tag1, tags.get(0))
                            .setVisible(R.id.tv_tag2, true)
                            .setText(R.id.tv_tag2, tags.get(1))
                            .setVisible(R.id.tv_tag3, true)
                            .setText(R.id.tv_tag3, tags.get(2));
                    break;
            }
        }
    }
}
