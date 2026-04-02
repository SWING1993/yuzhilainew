package com.sharker.ui.common.dialog;


import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.sharker.R;
import com.sharker.voice.TimerValue;

/**
 * A simple {@link Fragment} subclass.
 */
public class TimerSelectFragment extends DialogFragment implements
        View.OnClickListener {
    private OnItemSelectedListener onItemSelectedListener;
    @TimerValue
    private int value;

    public TimerSelectFragment() {
        // Required empty public constructor
    }

    public static TimerSelectFragment getInstance() {
        return new TimerSelectFragment();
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
        ((TextView) view.findViewById(R.id.description)).setText(getString(R.string.timer_select));
        RadioButton rb1 = view.findViewById(R.id.rb1);
        RadioButton rb2 = view.findViewById(R.id.rb2);
        RadioButton rb3 = view.findViewById(R.id.rb3);
        RadioButton rb4 = view.findViewById(R.id.rb4);
        RadioButton rb5 = view.findViewById(R.id.rb5);
        rb1.setText(getString(R.string.timer_close));
        rb2.setText(getString(R.string.timer_complete));
        rb3.setText(getString(R.string.timer_30min));
        rb4.setText(getString(R.string.timer_60min));
        rb5.setVisibility(View.GONE);
        view.findViewById(R.id.tv_close).setOnClickListener(v -> dismiss());
        rb1.setChecked(value == TimerValue.CLOSE);
        rb2.setChecked(value == TimerValue.COMPLETE);
        rb3.setChecked(value == TimerValue.THIRTY);
        rb4.setChecked(value == TimerValue.SIXTY);
        rb1.setOnClickListener(this);
        rb2.setOnClickListener(this);
        rb3.setOnClickListener(this);
        rb4.setOnClickListener(this);
    }


    public void show(@NonNull FragmentManager manager, @TimerValue int value) {
        this.value = value;
        super.show(manager, "timer");
    }

    @Override
    public void onClick(View v) {
        if (onItemSelectedListener != null) {
            switch (v.getId()) {
                default:
                case R.id.rb1:
                    onItemSelectedListener.onItemSelected(TimerValue.CLOSE);
                    break;
                case R.id.rb2:
                    onItemSelectedListener.onItemSelected(TimerValue.COMPLETE);
                    break;
                case R.id.rb3:
                    onItemSelectedListener.onItemSelected(TimerValue.THIRTY);
                    break;
                case R.id.rb4:
                    onItemSelectedListener.onItemSelected(TimerValue.SIXTY);
                    break;
            }
        }
        dismiss();
    }

    public interface OnItemSelectedListener {
        void onItemSelected(@TimerValue int value);
    }
}
