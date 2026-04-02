package com.sharker.ui.user.adapter;

import android.text.TextUtils;
import android.widget.ImageView;

import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.user.MemberData;

import java.util.List;

/**
 * @description:
 * @author: 79120
 * @date :   2020/9/24 15:05
 */
public class MemberAdapter extends BaseQuickAdapter<MemberData, BaseViewHolder> {
    /**
     * 新用户描述
     */
    private boolean isShowDescription = false;

    public void setShowDescription(boolean showDescription) {
        isShowDescription = showDescription;
    }

    public MemberAdapter(@Nullable List<MemberData> data) {
        super(R.layout.item_member, data);
    }

    @Override
    protected void convert(BaseViewHolder helper, MemberData item) {
        helper.setText(R.id.name, item.getTitle())
                .setText(R.id.tip1, "•  " + item.getTip1())
                .setText(R.id.tip2, "•  " + item.getTip2());
        ((ImageView) helper.getView(R.id.bg)).setImageResource(item.getDrawable());
        if (TextUtils.isEmpty(item.getEndTime())) {
            helper.setGone(R.id.price, true)
                    .setGone(R.id.bn, true)
                    .setGone(R.id.time, false)
                    .setText(R.id.price, "￥ " + item.getPrice());
        } else {
            if (isShowDescription && helper.getAdapterPosition() == 0) {
                helper.setGone(R.id.price, true)
                        .setGone(R.id.bn, true)
                        .setGone(R.id.time, false)
                        .setText(R.id.price, "￥ " + item.getPrice())
                        .setGone(R.id.tv_description, true)
                        .setText(R.id.tv_description, "免费体验至" + item.getEndTime());
            } else {
                helper.setGone(R.id.price, false)
                        .setGone(R.id.bn, false)
                        .setGone(R.id.time, true)
                        .setGone(R.id.tv_description, false)
                        .setText(R.id.time, String.format(mContext.getString(R.string.card_to_end), item.getEndTime()));
            }
        }
    }
}
