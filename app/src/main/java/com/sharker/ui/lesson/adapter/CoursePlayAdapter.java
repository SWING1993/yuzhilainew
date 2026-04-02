package com.sharker.ui.lesson.adapter;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.course.AlbumPlayHistory;
import com.sharker.util.AppUtil;
import com.sharker.image.loader.ImageLoaderImpl;
import com.sharker.image.loader.ImageLoaderOptions;

import java.text.NumberFormat;

public class CoursePlayAdapter extends BaseQuickAdapter<AlbumPlayHistory, BaseViewHolder> {
    private final NumberFormat nt;

    public CoursePlayAdapter() {
        super(R.layout.item_course_history);
        nt = NumberFormat.getPercentInstance();//获取格式化对象
        nt.setMinimumFractionDigits(2);//设置百分数精确度2即保留两位小数
    }

    @Override
    protected void convert(@NonNull BaseViewHolder helper, AlbumPlayHistory item) {
        new ImageLoaderImpl().loadImage(mContext,
                AppUtil.unitUrl(item.getAlbumPlayProgressCover()),
                new ImageLoaderOptions.Builder()
                        .placeholder(R.mipmap.icon_default_history)
                        .error(R.mipmap.icon_default_history)
                        .build())
                .into(helper.getView(R.id.cover));
        helper.setText(R.id.title, item.getAlbumTitle())
                .setText(R.id.des, "第" + item.getCourseNo() + "集  已观看" + nt.format(item.getCourseProgress()) + "/共" + item.getCourseSum() + "集")
                .setProgress(R.id.progress_bar, (int) (item.getCourseProgress() * 100), 100);

    }
}
