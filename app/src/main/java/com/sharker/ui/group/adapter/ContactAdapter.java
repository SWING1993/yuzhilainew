package com.sharker.ui.group.adapter;

import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.ForegroundColorSpan;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.group.Contact;

public class ContactAdapter extends BaseQuickAdapter<Contact, BaseViewHolder> {
    private OnCheckedItemListener onCheckedItemListener;

    public void setOnCheckedItemListener(OnCheckedItemListener onCheckedItemListener) {
        this.onCheckedItemListener = onCheckedItemListener;
    }

    public ContactAdapter() {
        super(R.layout.item_contact);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder helper, Contact item) {
        SpannableString string = new SpannableString(item.getName() + "\n" + item.getNumber());
        string.setSpan(new AbsoluteSizeSpan(15, true), 0, item.getName().length(), SpannableString.SPAN_INCLUSIVE_EXCLUSIVE);
        string.setSpan(new AbsoluteSizeSpan(12, true), item.getName().length(), string.length(), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
        string.setSpan(new ForegroundColorSpan(ContextCompat.getColor(mContext, R.color.mine_shaft)), 0, item.getName().length(), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
        string.setSpan(new ForegroundColorSpan(ContextCompat.getColor(mContext, R.color.color666666)), item.getName().length(), string.length(), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
        helper.setText(R.id.checkbox, string);

        if (item.isSelected()) {
            helper.setEnabled(R.id.checkbox, false);
        } else {
            helper.setEnabled(R.id.checkbox, true);
            helper.setOnCheckedChangeListener(R.id.checkbox, (buttonView, isChecked) -> {
                item.setChecked(isChecked);
                if (onCheckedItemListener != null) {
                    onCheckedItemListener.onChecked(helper.getAdapterPosition());
                }
            });
        }
    }

    public interface OnCheckedItemListener {
        void onChecked(int position);
    }
}
