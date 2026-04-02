package com.sharker.dialog.loading;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.iinqu.inqu.dialog.loading.ILoadingDialog;
import com.sharker.R;
import com.sharker.app.SophixStubApplication;


public class AndroidLoadingDialog extends Dialog implements ILoadingDialog {

    private String mText = "";

    public AndroidLoadingDialog(Context context) {
       super(context, R.style.AppLoadingDialogStyle);
    }

    @SuppressLint("NewApi")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setCancelable(false);
        setContentView(R.layout.dialog_loading_android);
        ProgressBar progressBar = findViewById(R.id.pb_android);
      getWindow().setDimAmount(0f);

        progressBar.setIndeterminateTintList(createDefaultProgressDrawableColor());
        TextView textView = findViewById(R.id.tv_text);
        if (textView != null) {
            if (!TextUtils.isEmpty(mText)) {
                textView.setVisibility(View.VISIBLE);
                textView.setText(mText);
            } else {
                textView.setVisibility(View.GONE);
            }
        }
    }

    @SuppressWarnings("unused")
    public static AndroidLoadingDialog create(Context context) {
        //创建
        AndroidLoadingDialog dialog = new AndroidLoadingDialog(context);
        dialog.setCancelable(false);
        return dialog;
    }

    public AndroidLoadingDialog setText(String text) {
        mText = text;
        return this;
    }

    private static ColorStateList createDefaultProgressDrawableColor() {
        return ColorStateList.valueOf(ContextCompat.getColor(SophixStubApplication.mInstance, android.R.color.white));
    }

    @Override
    public void show() {
        super.show();
    }

    @Override
    public void hide() {
        super.hide();
    }

    @Override
    public boolean isShowing() {
        return super.isShowing();
    }

    @Override
    public void dismiss() {
        super.dismiss();
    }

}