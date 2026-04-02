package com.sharker.ui.common.dialog;


import android.content.DialogInterface;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.sharker.R;
import com.sharker.voice.SpeedValue;

/**
 * A simple {@link Fragment} subclass.
 */
public class SpeedSelectFragment extends DialogFragment implements
        View.OnClickListener {
    private OnItemSelectedListener onItemSelectedListener;
    @SpeedValue
    private int value;

    public SpeedSelectFragment() {
        // Required empty public constructor
    }

    public static SpeedSelectFragment getInstance() {
        return new SpeedSelectFragment();
    }

    public void setOnItemSelectedListener(OnItemSelectedListener onItemSelectedListener) {
        this.onItemSelectedListener = onItemSelectedListener;
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        Window window = getDialog() == null ? null : getDialog().getWindow();
        if (window != null) {
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.gravity = Gravity.BOTTOM;
            lp.width = WindowManager.LayoutParams.MATCH_PARENT;
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        }
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(BottomSheetDialogFragment.STYLE_NORMAL, R.style.BottomDialog);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_speed_timer, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ((TextView) view.findViewById(R.id.description)).setText(getString(R.string.speed_select));
        RadioButton rb1 = view.findViewById(R.id.rb1);
        RadioButton rb2 = view.findViewById(R.id.rb2);
        RadioButton rb3 = view.findViewById(R.id.rb3);
        RadioButton rb4 = view.findViewById(R.id.rb4);
        RadioButton rb5 = view.findViewById(R.id.rb5);
        rb1.setText(getString(R.string.speed_half));
        rb2.setText(getString(R.string.speed_normal));
        rb3.setText(getString(R.string.speed_optf));
        rb4.setText(getString(R.string.speed_opt));
        rb5.setText(getString(R.string.speed_twice));
        rb5.setVisibility(View.VISIBLE);
        view.findViewById(R.id.tv_close).setOnClickListener(v -> dismiss());
//        rb1.setChecked(value == SpeedValue.Half);
//        rb2.setChecked(value == SpeedValue.Normal);
//        rb3.setChecked(value == SpeedValue.OneQuartern);
//        rb4.setChecked(value == SpeedValue.OneHalf);
//        rb5.setChecked(value == SpeedValue.Twice);
        checkButton(view.findViewById(R.id.rg));
        rb1.setOnClickListener(this);
        rb2.setOnClickListener(this);
        rb3.setOnClickListener(this);
        rb4.setOnClickListener(this);
        rb5.setOnClickListener(this);
    }

    private void checkButton(RadioGroup radioGroup) {
        switch (value) {
            case SpeedValue.Half:
                radioGroup.check(R.id.rb1);
                break;
            case SpeedValue.Normal:
                radioGroup.check(R.id.rb2);
                break;
            case SpeedValue.OneQuartern:
                radioGroup.check(R.id.rb3);
                break;
            case SpeedValue.OneHalf:
                radioGroup.check(R.id.rb4);
                break;
            case SpeedValue.Twice:
                radioGroup.check(R.id.rb5);
                break;
        }
    }

    public void show(@NonNull FragmentManager manager, @SpeedValue int value) {
        this.value = value;
        super.show(manager, "speed");
    }

    @Override
    public void onClick(View v) {
        if (onItemSelectedListener != null) {
            switch (v.getId()) {
                case R.id.rb1:
                    onItemSelectedListener.onItemSelected(SpeedValue.Half);
                    break;
                case R.id.rb2:
                    onItemSelectedListener.onItemSelected(SpeedValue.Normal);
                    break;
                case R.id.rb3:
                    onItemSelectedListener.onItemSelected(SpeedValue.OneQuartern);
                    break;
                case R.id.rb4:
                    onItemSelectedListener.onItemSelected(SpeedValue.OneHalf);
                    break;
                case R.id.rb5:
                    onItemSelectedListener.onItemSelected(SpeedValue.Twice);
                    break;
            }
        }
        dismiss();
    }

    public interface OnItemSelectedListener {
        void onItemSelected(@SpeedValue int value);
    }

}
