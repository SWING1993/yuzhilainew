package com.sharker.view;

import android.content.Context;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;

import com.sharker.R;
import com.sharker.ui.common.dialog.DateSelectFragment;
import com.sharker.widget.AttachPopupView;

public class ScreenPopupView extends AttachPopupView {
    private TextView tvStart;
    private TextView tvEnd;
    private EditText etPhone;
    private DateSelectFragment dateSelectFragment;
    private OnScreenListener onScreenListener;

    public ScreenPopupView(@NonNull Context context) {
        super(context);
    }

    public void setOnScreenListener(OnScreenListener onScreenListener) {
        this.onScreenListener = onScreenListener;
    }

    @Override
    protected int getImplLayoutId() {
        return R.layout.view_screen_condition;
    }

    @Override
    protected void onCreate() {
        dateSelectFragment = DateSelectFragment.getInstance();
        dateSelectFragment.setOnDatePickListener((start, end) -> {
            tvStart.setText(start);
            tvEnd.setText(end);
        });
        tvStart = findViewById(R.id.tv_start);
        tvEnd = findViewById(R.id.tv_end);
        etPhone = findViewById(R.id.et_phone);
        tvStart.setOnClickListener(v -> dateSelectFragment.show(((FragmentActivity) getContext()).getSupportFragmentManager()));
        tvEnd.setOnClickListener(v -> dateSelectFragment.show(((FragmentActivity) getContext()).getSupportFragmentManager()));
        findViewById(R.id.tv_sure).setOnClickListener(v -> {
            if (onScreenListener != null) {
                onScreenListener.onScreen(tvStart.getText().toString().trim(),
                        tvEnd.getText().toString().trim(),
                        etPhone.getText().toString().trim());
            }
            dismiss();
        });
        findViewById(R.id.tv_reset).setOnClickListener(v -> {
            tvStart.setText("");
            tvEnd.setText("");
            etPhone.setText("");
            if (onScreenListener != null) {
                onScreenListener.onScreen(tvStart.getText().toString().trim(),
                        tvEnd.getText().toString().trim(),
                        etPhone.getText().toString().trim());
            }
            dismiss();
        });
    }

    @Override
    protected void onDismiss() {
        InputMethodManager imm = (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(etPhone.getWindowToken(), 0);
    }

    public interface OnScreenListener {
        void onScreen(String start, String end, String phone);
    }
}
