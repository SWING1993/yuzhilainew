package com.sharker.ui.user.adapter;

import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;

import androidx.core.content.ContextCompat;

import com.chad.library.adapter.base.BaseMultiItemQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.LiveColumnData;
import com.sharker.bean.user.Assemble;
import com.sharker.image.loader.ImageLoaderImpl;
import com.sharker.image.loader.ImageLoaderOptions;
import com.sharker.util.AmountUtils;
import com.sharker.util.AppUtil;
import com.sharker.util.DateUtils;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class AssembleAdapter extends BaseMultiItemQuickAdapter<Assemble, BaseViewHolder> {

    public AssembleAdapter() {
        super(null);
        addItemType(1, R.layout.item_assemble_vip);
        addItemType(2, R.layout.item_assemble_live);
    }

    @Override
    protected void convert(BaseViewHolder helper, Assemble item) {
        int price = 0;
        int people = 1;
        if (helper.getItemViewType() == 1) {
            price = item.getVipProductInfo().getVipGroupBuyPrice();
        } else if (helper.getItemViewType() == 2) {
            final LiveColumnData column = item.getColumnInfo();
            price = column.getColumnGroupPrice();
            new ImageLoaderImpl().loadImage(mContext,
                    AppUtil.unitUrl(column.getColumnCoverImg()),
                    new ImageLoaderOptions.Builder()
                            .placeholder(R.color.colorF2F2F2)
                            .error(R.color.colorF2F2F2)
                            .build())
                    .into(helper.getView(R.id.cover));

            String liveTime = DateUtils.liveShowTime(column.getColumnStartTime());
            helper.setText(R.id.tv_title, column.getColumnTitle())
                    .setText(R.id.tv_subtitle, column.getColumnSubtitle())
                    .setText(R.id.tv_time, liveTime);
        }
        switch (item.getPurchaseGroupStatus()) {
            case -1:
                String description = "拼团价￥" + AmountUtils.changeF2Y(price) + " | 还差" + people + "人成团";
                SpannableString string = new SpannableString(description);
                string.setSpan(new ForegroundColorSpan(ContextCompat.getColor(mContext, R.color.main_color)), 0, string.length() - 8, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
                string.setSpan(new ForegroundColorSpan(ContextCompat.getColor(mContext, R.color.mine_shaft)), string.length() - 8, string.length() - 4, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
                string.setSpan(new ForegroundColorSpan(ContextCompat.getColor(mContext, R.color.main_color)), string.length() - 4, string.length() - 3, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
                string.setSpan(new ForegroundColorSpan(ContextCompat.getColor(mContext, R.color.mine_shaft)), string.length() - 3, string.length(), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
                helper.setText(R.id.tv_assemble_time, "开团时间：" + item.getPurchaseGroupCreateTime())
                        .setText(R.id.tv_status, mContext.getString(R.string.assembling))
                        .setBackgroundRes(R.id.tv_status, R.drawable.bg_ff654f_3)
                        .setText(R.id.tv_tip, string);
                break;
            case 1:
                helper.setText(R.id.tv_assemble_time, "成团时间：" + item.getPurchaseGroupFinishTime())
                        .setText(R.id.tv_status, mContext.getString(R.string.assemble_sucess))
                        .setBackgroundRes(R.id.tv_status, R.drawable.bg_04bd04_3)
                        .setText(R.id.tv_tip, "已成团");
                break;
            case -2:
                helper.setText(R.id.tv_assemble_time, "退款时间：" + item.getPurchaseGroupRefundTime())
                        .setText(R.id.tv_status, mContext.getString(R.string.assemble_failure))
                        .setBackgroundRes(R.id.tv_status, R.drawable.bg_ef0707_3)
                        .setText(R.id.tv_tip, "已退款");
                break;
            default:
                helper.setText(R.id.tv_assemble_time, "")
                        .setText(R.id.tv_status, "")
                        .setText(R.id.tv_tip, "");
                break;
        }
    }
}
