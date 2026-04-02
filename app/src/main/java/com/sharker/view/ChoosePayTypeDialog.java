package com.sharker.view;

import android.content.Context;
import android.view.View;
import android.widget.TextView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.sharker.R;

public class ChoosePayTypeDialog {
    private final BottomSheetDialog dialog;
    private final TextView wx;
    private final TextView ali;

    public ChoosePayTypeDialog(Context context) {
        dialog = new BottomSheetDialog(context);
        dialog.setContentView(R.layout.dialog_choose_pay_type);
        wx = dialog.findViewById(R.id.wx);
        ali = dialog.findViewById(R.id.alipay);
        TextView cancel = dialog.findViewById(R.id.cancel);
        if (cancel != null) {
            cancel.setOnClickListener(v -> dialog.dismiss());
        }
        if (dialog.getWindow() != null) {
            dialog.getWindow().findViewById(R.id.design_bottom_sheet)
                    .setBackgroundResource(android.R.color.transparent);
        }
    }

    public ChoosePayTypeDialog setWxPaySelected(View.OnClickListener onClickListener) {
        if (wx == null) {
            return this;
        }
        wx.setOnClickListener(onClickListener);
        return this;
    }

    public ChoosePayTypeDialog setAliPaySelected(View.OnClickListener onClickListener) {
        if (ali == null) {
            return this;
        }
        ali.setOnClickListener(onClickListener);
        return this;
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
}
