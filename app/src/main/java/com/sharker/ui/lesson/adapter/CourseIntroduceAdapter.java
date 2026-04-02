package com.sharker.ui.lesson.adapter;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.ImageText;
import com.sharker.image.loader.ImageLoaderImpl;
import com.sharker.image.loader.ImageLoaderOptions;
import com.sharker.util.AppUtil;

public class CourseIntroduceAdapter extends BaseQuickAdapter<ImageText, BaseViewHolder> {

    public CourseIntroduceAdapter() {
        super(R.layout.item_course_introduce);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder helper, ImageText item) {
        if ("text".equals(item.getType())) {
            helper.setGone(R.id.text, true)
                    .setGone(R.id.image, false)
                    .setText(R.id.text, item.getBody());
        } else if ("img".equals(item.getType())) {
            helper.setGone(R.id.text, false)
                    .setGone(R.id.image, true);
            new ImageLoaderImpl().loadImage(mContext,
                    AppUtil.unitUrl(item.getBody()),
                    new ImageLoaderOptions.Builder()
                            .override(item.getImgWidth(), item.getImgHeight())
                            .build())
                    .into(helper.getView(R.id.image));
        } else {
            helper.setGone(R.id.text, false)
                    .setGone(R.id.image, false);
        }
    }
}
