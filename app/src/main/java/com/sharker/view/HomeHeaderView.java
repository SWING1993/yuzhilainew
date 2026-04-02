package com.sharker.view;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.sharker.R;
import com.sharker.util.DensityUtils;

/**
 * @description:
 * @author: 79120
 * @date :   2020/9/28 17:05
 */
public class HomeHeaderView extends FrameLayout {
    private TextView tvTitle;
    private TextView bnMore;

    public HomeHeaderView(@NonNull Context context) {
        super(context);
        init(context, null);
    }

    public HomeHeaderView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context, attrs);
    }

    public HomeHeaderView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs);
    }

    public HomeHeaderView(@NonNull Context context, String title,
                          OnClickListener listener) {
        this(context);
        tvTitle.setText(title);
        if (listener == null) {
            bnMore.setVisibility(GONE);
        } else {
            bnMore.setVisibility(VISIBLE);
            bnMore.setOnClickListener(listener);
        }
    }

    public void setCompoundDrawable(@DrawableRes int start, @DrawableRes int end) {
        tvTitle.setCompoundDrawablesWithIntrinsicBounds(
                start != -1 ? ContextCompat.getDrawable(getContext(), start) : null, null,
                end != -1 ? ContextCompat.getDrawable(getContext(), end) : null, null);
    }

    public void setTitleSize(int dimen){
        tvTitle.setTextSize(dimen);
    }

    public void setTitleColor(int color){
        tvTitle.setTextColor(color);
    }


    private void init(Context context, AttributeSet attrs) {
        tvTitle = new TextView(context);
        tvTitle.setTextColor(Color.BLACK);
        tvTitle.setTextSize(19f);
        tvTitle.setCompoundDrawablePadding(DensityUtils.dp2px(context,6f));
        tvTitle.setTypeface(Typeface.DEFAULT_BOLD);
        LayoutParams param1 = new LayoutParams(LayoutParams.WRAP_CONTENT,
                LayoutParams.WRAP_CONTENT);
        param1.setMarginStart(DensityUtils.dp2px(context, 14f));
        param1.gravity = Gravity.START | Gravity.CENTER_VERTICAL;
        addView(tvTitle, param1);
        bnMore = new TextView(context);
        bnMore.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        bnMore.setTextColor(ContextCompat.getColor(context, R.color.color666666));
        bnMore.setGravity(Gravity.CENTER_VERTICAL);
        LayoutParams param2 = new LayoutParams(LayoutParams.WRAP_CONTENT,
                DensityUtils.dp2px(context, 24f));
        param2.setMarginEnd(DensityUtils.dp2px(context, 14f));
        param2.gravity = Gravity.END | Gravity.CENTER_VERTICAL;
        addView(bnMore, param2);
        bnMore.setText(getContext().getString(R.string.look_more));
        bnMore.setCompoundDrawablePadding(DensityUtils.dp2px(context, 5f));
        bnMore.setCompoundDrawablesWithIntrinsicBounds(null, null,
                ContextCompat.getDrawable(getContext(), R.mipmap.icon_right_arrow_gray), null);
    }

    public void setTvTitle(String value) {
        this.tvTitle.setText(value);
    }

    public void setOnClickListener(OnClickListener onClickListener) {
        bnMore.setOnClickListener(onClickListener);
    }
}
