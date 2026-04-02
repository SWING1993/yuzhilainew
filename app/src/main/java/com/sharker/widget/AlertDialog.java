
package com.sharker.widget;


import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.TypedArray;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.annotation.DrawableRes;

import com.sharker.R;
import com.sharker.util.DensityUtils;

public class AlertDialog extends Dialog {
    private boolean mCancelable = true;
    private boolean mCanceledOnTouchOutside = true;
    private boolean mCanceledOnTouchOutsideSet;
    private final Context mBaseContext;

    public AlertDialog(Context context) {
        this(context, R.style.Dialog);
    }

    public AlertDialog(Context context, int styleRes) {
        super(context, styleRes);
        mBaseContext = context;
        init();
    }

    private void init() {
        setCancelable(true);
        setCanceledOnTouchOutside(true);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initDialog();
    }

    private void initDialog() {
        Window window = getWindow();
        if (window == null) {
            return;
        }
        WindowManager.LayoutParams wmlp = window.getAttributes();
        wmlp.width = DensityUtils.dp2px(getContext(), 300);
        wmlp.gravity = Gravity.CENTER;
        window.setAttributes(wmlp);
    }

    @Override
    public void setCancelable(boolean cancelable) {
        super.setCancelable(cancelable);
        mCancelable = cancelable;
    }

    @Override
    public void setCanceledOnTouchOutside(boolean cancel) {
        super.setCanceledOnTouchOutside(cancel);
        if (cancel && !mCancelable) {
            mCancelable = true;
        }
        mCanceledOnTouchOutside = cancel;
        mCanceledOnTouchOutsideSet = true;
    }

    @SuppressLint("ObsoleteSdkInt")
    private boolean shouldWindowCloseOnTouchOutside() {
        if (!mCanceledOnTouchOutsideSet) {
            if (Build.VERSION.SDK_INT < 11) {
                mCanceledOnTouchOutside = true;
            } else {
                TypedArray a = getContext().obtainStyledAttributes(
                        new int[]{android.R.attr.windowCloseOnTouchOutside});
                mCanceledOnTouchOutside = a.getBoolean(0, true);
                a.recycle();
            }
            mCanceledOnTouchOutsideSet = true;
        }
        return mCanceledOnTouchOutside;
    }

    void cancelOutSide() {
        if (mCancelable && isShowing() && shouldWindowCloseOnTouchOutside()) {
            cancel();
        }
    }

    private void showWithImmersiveCheck(Activity activity) {
        // http://stackoverflow.com/questions/22794049/how-to-maintain-the-immersive-mode-in-dialogs
        Window window = getWindow();
        if (window == null) {
            return;
        }

        Window activityWindow = activity.getWindow();
        int activitySystemUi = activityWindow.getDecorView().getSystemUiVisibility();
        if ((activitySystemUi & View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN) == View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN ||
                (activitySystemUi & View.SYSTEM_UI_FLAG_FULLSCREEN) == View.SYSTEM_UI_FLAG_FULLSCREEN) {
            window.setFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
            window.getDecorView().setSystemUiVisibility(
                    activity.getWindow().getDecorView().getSystemUiVisibility());
            super.show();
            window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        } else {
            super.show();
        }
    }

    public void showWithImmersiveCheck() {
        if (!(mBaseContext instanceof Activity)) {
            super.show();
            return;
        }
        Activity activity = (Activity) mBaseContext;
        showWithImmersiveCheck(activity);
    }

    @Override
    public void show() {
        super.show();
    }

    /**
     * 消息类型的对话框 Builder。通过它可以生成一个带标题、文本消息、按钮的对话框。
     */
    public static class MessageBuilder {
        private final AlertDialog dialog;
        TextView tvTitle;
        TextView tvContent;
        TextView tvOk;
        TextView tvCancel;
        View divider;

        public MessageBuilder(Context context) {
            dialog = new AlertDialog(context);
            View view = LayoutInflater.from(context).inflate(R.layout.dialog_confirm, null);
            tvTitle = view.findViewById(R.id.tv_title);
            tvContent = view.findViewById(R.id.tv_content);
            tvOk = view.findViewById(R.id.tv_ok);
            tvCancel = view.findViewById(R.id.tv_cancel);
            divider = view.findViewById(R.id.vertical_divider);
            dialog.setContentView(view);
        }

        public MessageBuilder setTitle(String title) {
            if (!TextUtils.isEmpty(title)) {
                tvTitle.setVisibility(View.VISIBLE);
                tvTitle.setText(title);
            } else {
                tvTitle.setVisibility(View.GONE);
            }
            return this;
        }

        public MessageBuilder setContent(String confirm) {
            if (!TextUtils.isEmpty(confirm)) {
                tvContent.setVisibility(View.VISIBLE);
                tvContent.setText(confirm);
            } else {
                tvContent.setVisibility(View.GONE);
            }
            return this;
        }

        public MessageBuilder setTitleColor(int titleColor) {
            if (titleColor != -1) {
                tvTitle.setTextColor(titleColor);
            }
            return this;
        }

        public MessageBuilder setContentColor(int confirmColor) {
            if (confirmColor != -1) {
                tvContent.setTextColor(confirmColor);
            }
            return this;
        }

        /**
         * 设置取消按钮的字
         */
        public MessageBuilder setCancelText(String text) {
            if (!TextUtils.isEmpty(text)) {
                tvCancel.setVisibility(View.VISIBLE);
                divider.setVisibility(View.VISIBLE);
                tvCancel.setText(text);
            } else {
                divider.setVisibility(View.GONE);
                tvCancel.setVisibility(View.GONE);
            }
            return this;
        }

        /**
         * 设置确定按钮的字
         */
        public MessageBuilder setConfirmText(String text) {
            if (!TextUtils.isEmpty(text)) {
                tvOk.setVisibility(View.VISIBLE);
                divider.setVisibility(View.VISIBLE);
                tvOk.setText(text);
            } else {
                divider.setVisibility(View.GONE);
                tvOk.setVisibility(View.GONE);
            }
            return this;
        }

        /**
         * 设置取消按钮的字体颜色
         */
        public MessageBuilder setCancelTextColor(int colorRes) {
            if (colorRes != -1) {
                tvCancel.setTextColor(colorRes);
            }
            return this;
        }

        public MessageBuilder setOkTextColor(int colorRes) {
            if (colorRes != -1) {
                tvOk.setTextColor(colorRes);
            }
            return this;
        }

        public MessageBuilder setCanceledOnTouchOutside(boolean isCanceledOnTouchOutside) {
            dialog.setCanceledOnTouchOutside(isCanceledOnTouchOutside);
            return this;
        }

        public MessageBuilder setCancelDrawable(@DrawableRes int res) {
            if (res != -1) {
                tvCancel.setBackgroundResource(res);
            }

            return this;
        }

        public MessageBuilder setConfirmDrawable(@DrawableRes int res) {
            if (res != -1) {
                tvOk.setBackgroundResource(res);
            }
            return this;
        }

        public MessageBuilder setOnConfirmClickListener(View.OnClickListener onClickListener) {
            tvOk.setOnClickListener(v -> {
                dialog.dismiss();
                if (onClickListener == null) {
                    return;
                }
                onClickListener.onClick(v);
            });
            return this;
        }

        public MessageBuilder setOnCancelClickListener(View.OnClickListener onClickListener) {
            tvCancel.setOnClickListener(v -> {
                dialog.dismiss();
                if (onClickListener == null) {
                    return;
                }
                onClickListener.onClick(v);
            });
            return this;
        }

        public AlertDialog create() {
            dialog.create();
            return dialog;
        }

        public AlertDialog show() {
            dialog.show();
            return dialog;
        }

    }


    /**
     * 带CheckBox的单选对话框
     */
    public static class CustomBuilder {
        private final AlertDialog dialog;

        public CustomBuilder(Context context) {
            dialog = new AlertDialog(context);
        }

        public CustomBuilder setContentView(View view) {
            if (view != null) {
                dialog.setContentView(view);
            }
            return this;
        }

        public AlertDialog show() {
            dialog.show();
            return dialog;

        }
    }

}
