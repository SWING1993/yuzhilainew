package com.sharker.widget;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.sharker.R;

public class TopBar extends FrameLayout {
    ImageButton ivNavigation;
    TextView tvTitle;
    TextView tvRight;

    public TopBar(@NonNull Context context) {
        this(context, null);
    }

    public TopBar(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public TopBar(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        View view = LayoutInflater.from(context).inflate(R.layout.layout_toolbar, this, true);
        ivNavigation = view.findViewById(R.id.ib_navigation);
        tvTitle = view.findViewById(R.id.tv_title);
        tvRight = view.findViewById(R.id.tv_right);
    }

    public void setNavigationOnClickListener(OnClickListener onClickListener) {
        ivNavigation.setOnClickListener(onClickListener);
    }

    public TopBar setNavigationIcon(@DrawableRes int resId) {
        if (resId == 0) {
            ivNavigation.setImageDrawable(null);
        }
        ivNavigation.setImageResource(resId);
        return this;
    }

    public TopBar setTitle(CharSequence title) {
        if (title != null) {
            tvTitle.setText(title);
        }
        return this;
    }

    public TopBar setRightTitle(CharSequence title) {
        if (title != null) {
            tvRight.setText(title);
        }
        return this;
    }

    public TopBar setRightIcon(Drawable drawable) {
        tvRight.setCompoundDrawablesWithIntrinsicBounds(drawable, null, null, null);
        return this;
    }

    public TopBar setEndButtonOnClickListener(OnClickListener onClickListener) {
        tvRight.setOnClickListener(onClickListener);
        return this;
    }

}
