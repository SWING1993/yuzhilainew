package com.sharker.ui.live.action;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentManager;

import com.sharker.R;
import com.sharker.util.ToastUtils;

import java.util.Objects;

import timber.log.Timber;

public class SoftInputDialogFragment extends DialogFragment {
    private EditText mEditText;
    private OnTextSendListener onTextSendListener;

    public static SoftInputDialogFragment newInstance() {
        return new SoftInputDialogFragment();
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        try {
            Window window = Objects.requireNonNull(getDialog()).getWindow();
            WindowManager.LayoutParams lp = Objects.requireNonNull(window).getAttributes();
            lp.gravity = Gravity.BOTTOM;
            lp.width = WindowManager.LayoutParams.MATCH_PARENT;
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
            Objects.requireNonNull(window).getDecorView().setOnTouchListener((view, event) -> {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    InputMethodManager manager = (InputMethodManager)
                            requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
                    View v = Objects.requireNonNull(getDialog()).getCurrentFocus();
                    if (v != null && v.getWindowToken() != null) {
                        manager.hideSoftInputFromWindow(v.getWindowToken(),
                                InputMethodManager.HIDE_NOT_ALWAYS);
                    }
                }
                return false;
            });
        } catch (NullPointerException e) {
            Timber.e(e);
        }
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.InputDialog);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.dialog_input_text, container, false);
        mEditText = root.findViewById(R.id.et);
        root.findViewById(R.id.sure).setOnClickListener(view -> sendInputMsg());
        mEditText.setOnEditorActionListener((v, actionId, event) -> {
            switch (actionId) {
                case KeyEvent.KEYCODE_ENDCALL:
                case KeyEvent.KEYCODE_ENTER:
                    sendInputMsg();
                    return true;
                case KeyEvent.KEYCODE_BACK:
                    dismiss();
                    return true;
                default:
                    return false;
            }
        });
        return root;
    }

    private void sendInputMsg() {
        String msg = mEditText.getText().toString().trim();
        if (!TextUtils.isEmpty(msg)) {
            onTextSendListener.onTextSend(msg);
            mEditText.setText("");
            dismiss();
        } else {
            ToastUtils.show(getContext(), "输入内容不能为空！");
        }
    }

    @Override
    public void dismiss() {
        try {
            InputMethodManager manager = (InputMethodManager)
                    requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            View v = Objects.requireNonNull(getDialog()).getCurrentFocus();
            if (v != null && v.getWindowToken() != null) {
                manager.hideSoftInputFromWindow(v.getWindowToken(),
                        InputMethodManager.HIDE_NOT_ALWAYS);
            }
        } finally {
            super.dismiss();
        }
    }

    public void show(FragmentManager manager) {
        if (!isAdded() && !isVisible() && !isRemoving()) {
            super.show(manager, "danmuku");
        }
    }

    /**
     * 发送弹幕监听
     */
    public interface OnTextSendListener {
        void onTextSend(String msg);
    }

    void setOnTextSendListener(OnTextSendListener onTextSendListener) {
        this.onTextSendListener = onTextSendListener;
    }

}
