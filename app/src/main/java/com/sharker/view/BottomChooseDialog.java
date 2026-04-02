package com.sharker.view;

import android.content.Context;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Space;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.sharker.R;
import com.sharker.util.DensityUtils;

public class BottomChooseDialog {
    private final String[] items;
    private final OnItemClickListener onItemClickListener;
    private BottomSheetDialog dialog;
    private int selectedPosition = -1;

    public BottomChooseDialog(Context context, String[] items, OnItemClickListener onItemClickListener) {
        this.items = items;
        this.onItemClickListener = onItemClickListener;
        initView(context);
    }

    public BottomChooseDialog(Context context, String[] items, int selected, OnItemClickListener onItemClickListener) {
        this.items = items;
        this.selectedPosition = selected;
        this.onItemClickListener = onItemClickListener;
        initView(context);
    }

    private void initView(Context context) {
        int margin = DensityUtils.dp2px(context, 10f);
        ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setLayoutParams(layoutParams);
        container.setPadding(margin, 0, margin, margin);
        LinearLayout top = new LinearLayout(context);
        top.setLayoutParams(layoutParams);
        top.setBackgroundResource(R.drawable.bg_white_8);
        top.setOrientation(LinearLayout.VERTICAL);
        top.setShowDividers(LinearLayout.SHOW_DIVIDER_MIDDLE);
        top.setDividerDrawable(ContextCompat.getDrawable(context, R.drawable.bg_linearlayout_divider));
        LinearLayout.LayoutParams childParam = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, DensityUtils.dp2px(context, 50f));
        for (int i = 0; i < items.length; i++) {
            TextView tv = createTextView(context, i);
            top.addView(tv, i, childParam);
        }
        container.addView(top, 0);
        Space space = new Space(context);
        space.setLayoutParams(new LinearLayout.LayoutParams(0, margin));
        container.addView(space, 1);
        TextView tv = createTextView(context, -1);
        tv.setBackgroundResource(R.drawable.bg_white_8);
        container.addView(tv, 2, childParam);

        dialog = new BottomSheetDialog(context);
        dialog.setContentView(container);
        if (dialog.getWindow() != null) {
            dialog.getWindow().findViewById(R.id.design_bottom_sheet)
                    .setBackgroundResource(android.R.color.transparent);
        }
    }

    private TextView createTextView(Context context, int position) {
        TextView tv = new TextView(context);
        if (selectedPosition == position) {
            tv.setTextColor(ContextCompat.getColor(context, R.color.main_color));
        } else {
            tv.setTextColor(ContextCompat.getColor(context, R.color.mine_shaft));
        }
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        tv.setText(position == -1 ? context.getString(R.string.cancel) : items[position]);
        tv.setGravity(Gravity.CENTER);
        tv.setOnClickListener(v -> {
            dismiss();
            if (onItemClickListener != null) {
                onItemClickListener.onItemClick(tv, position);
            }
        });
        return tv;
    }

    public void dismiss() {
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        }
    }

    public void show() {
        if (dialog != null && !dialog.isShowing()) {
            dialog.show();
        }
    }

    public interface OnItemClickListener {
        void onItemClick(TextView tv, int position);
    }
}
