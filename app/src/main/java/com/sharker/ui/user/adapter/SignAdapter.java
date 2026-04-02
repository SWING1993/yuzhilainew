package com.sharker.ui.user.adapter;

import android.graphics.Color;
import android.text.format.DateUtils;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.user.Sign;
import com.sharker.util.DensityUtils;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class SignAdapter extends BaseQuickAdapter<Sign, BaseViewHolder> {
    private final SimpleDateFormat format;

    public SignAdapter() {
        super(R.layout.item_sign_in);
        format = new SimpleDateFormat("MM.dd", Locale.getDefault());
    }

    @Override
    protected void convert(@NonNull BaseViewHolder helper, Sign item) {
        int screenWidth = DensityUtils.getDisplayWidth(mContext);
        ViewGroup.LayoutParams params = helper.itemView.getLayoutParams();
        params.width = screenWidth / 7;
        helper.itemView.setLayoutParams(params);
        helper.setVisible(R.id.start_line, helper.getLayoutPosition() != 0);
        helper.setText(R.id.time, DateUtils.isToday(item.getTime().getTime()) ? "今天" : format.format(item.getTime()));
        if (helper.getLayoutPosition() == 6) {
            helper.setBackgroundRes(R.id.end_line, R.drawable.bg_sign_dash)
            ;
        } else if (mData.get(helper.getAdapterPosition() + 1).isSign()) {
            helper.setBackgroundColor(R.id.start_line, ContextCompat.getColor(mContext, R.color.main_color))
                    .setBackgroundColor(R.id.end_line, ContextCompat.getColor(mContext, R.color.main_color));
        } else {
            helper.setBackgroundRes(R.id.end_line, R.drawable.bg_sign_dash);
        }
        if (item.isSign()) {
            helper.setBackgroundRes(R.id.point, R.mipmap.icon_signed)
                    .setTextColor(R.id.point, Color.WHITE)
                    .setBackgroundColor(R.id.start_line, ContextCompat.getColor(mContext, R.color.main_color));
        } else {
            helper.setBackgroundRes(R.id.point, R.mipmap.icon_sign)
                    .setTextColor(R.id.point, ContextCompat.getColor(mContext, R.color.mine_shaft))
                    .setBackgroundRes(R.id.start_line, R.drawable.bg_sign_dash);
        }

        switch (helper.getAdapterPosition()) {
            case 0:
                helper.setText(R.id.point, "+1");
                break;
            case 1:
            case 2:
            case 3:
            case 4:
                helper.setText(R.id.point, "+2");
                break;
            case 5:
            case 6:
                helper.setText(R.id.point, "+3");
                break;
        }
    }
}
