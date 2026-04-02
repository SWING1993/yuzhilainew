package com.sharker.ui.user.adapter;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.text.SpannableStringBuilder;
import android.text.method.LinkMovementMethod;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.other.KD;
import com.sharker.util.CustomLinkify;
import com.sharker.util.OnSpanClickListener;
import com.sharker.widget.AlertDialog;

public class ExpressAdapter extends BaseQuickAdapter<KD.KDItem, BaseViewHolder>
        implements OnSpanClickListener {

    public ExpressAdapter() {
        super(R.layout.item_kd);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder helper, KD.KDItem item) {
        helper.setText(R.id.tv_date, item.getTime());
        TextView tv = helper.getView(R.id.tv_title);
        SpannableStringBuilder builder = new SpannableStringBuilder(item.getStatus());
        tv.setMovementMethod(LinkMovementMethod.getInstance());
        CustomLinkify.addLinks(builder, CustomLinkify.PHONE_NUMBERS,
                Color.parseColor("#4DCBFF"),
                ContextCompat.getColor(mContext, android.R.color.transparent), this);
        tv.setText(builder);
        if (0 == helper.getAdapterPosition()) {
            helper.setImageResource(R.id.tv_spot, R.drawable.bg_ff654f_white_circle)
                    .setTextColor(R.id.tv_title, ContextCompat.getColor(mContext, R.color.main_color));
        } else {
            helper.setImageResource(R.id.tv_spot, R.drawable.bg_efefef_circle)
                    .setTextColor(R.id.tv_title, ContextCompat.getColor(mContext, R.color.color666666));
        }
    }

    @Override
    public boolean onSpanClick(String text) {
        String schemeUrl = text.toLowerCase();
        if (schemeUrl.startsWith("tel:")) {
            final Uri uri = Uri.parse(text);
            final String phoneNumber = uri.getSchemeSpecificPart();
            new AlertDialog.MessageBuilder(mContext)
                    .setTitle(mContext.getString(R.string.call))
                    .setContent(phoneNumber)
                    .setOnConfirmClickListener(v1 -> {
                        Intent intent = new Intent(Intent.ACTION_DIAL, uri);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        mContext.startActivity(intent);
                    })
                    .setOnCancelClickListener(null)
                    .show();
            return true;
        }
        return false;
    }
}
