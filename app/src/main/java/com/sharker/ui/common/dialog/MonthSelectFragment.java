package com.sharker.ui.common.dialog;

import android.content.DialogInterface;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentManager;

import com.sharker.R;
import com.sharker.util.ToastUtils;
import com.sharker.widget.WheelView;

import java.util.Calendar;

import timber.log.Timber;

public class MonthSelectFragment extends DialogFragment {
    private OnEventComingListener onEventComingListener;
    private boolean onlyYear;

    public MonthSelectFragment setOnEventComingListener(OnEventComingListener onEventComingListener) {
        this.onEventComingListener = onEventComingListener;
        return this;
    }

    public static MonthSelectFragment getInstance(boolean onlyYear) {
        MonthSelectFragment fragment = new MonthSelectFragment();
        Bundle bundle = new Bundle();
        bundle.putBoolean("type", onlyYear);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.BottomDialog);
        if (getArguments() != null) {
            onlyYear = getArguments().getBoolean("type");
        }
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        if (getDialog() == null) {
            return;
        }
        Window window = getDialog().getWindow();
        if (window == null) {
            return;
        }
        WindowManager.LayoutParams params = window.getAttributes();
        params.width = WindowManager.LayoutParams.MATCH_PARENT;
        params.height = WindowManager.LayoutParams.WRAP_CONTENT;
        params.gravity = Gravity.BOTTOM;
        window.setAttributes(params);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_fragment_month_select, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        WheelView rvYear = view.findViewById(R.id.rv_year);
        WheelView rvMonth = view.findViewById(R.id.rv_month);
        if (onlyYear) {
            rvMonth.setVisibility(View.GONE);
        }else{
            rvMonth.setVisibility(View.VISIBLE);
        }
        String[] years = getYears();
        rvYear.refreshByNewDisplayedValues(years);
        rvYear.setWrapSelectorWheel(false);
        rvYear.post(() -> rvYear.setValue(year - 2017));
        rvYear.setNormalTextColor(Color.parseColor("#333333"));
        rvYear.setSelectedTextColor(Color.parseColor("#ff654f"));
        if (!onlyYear) {
            rvYear.setOnValueChangedListener((picker, oldVal, newVal) -> {
                try {
                    rvMonth.refreshByNewDisplayedValues(getMonths(Integer.parseInt(years[newVal].substring(0, years[newVal].length() - 1))));
                } catch (Exception e) {
                    Timber.d(e);
                }
            });
            rvMonth.refreshByNewDisplayedValues(getMonths(year));
            rvMonth.setWrapSelectorWheel(false);
            rvMonth.post(() -> rvMonth.setValue(month - 1));
            rvMonth.setNormalTextColor(Color.parseColor("#333333"));
            rvMonth.setSelectedTextColor(Color.parseColor("#ff654f"));
        }
        view.findViewById(R.id.tv_cancel).setOnClickListener(v -> dismiss());
        view.findViewById(R.id.tv_sure).setOnClickListener(v -> {
            if (onEventComingListener != null) {
                try {
                    String yearCur = rvYear.getContentByCurrValue();
                    int year = Integer.parseInt(yearCur.substring(0, yearCur.length() - 1));
                    Integer month = null;
                    if (!onlyYear) {
                        String monthCur = rvMonth.getContentByCurrValue();
                        month = Integer.parseInt(monthCur.substring(0, monthCur.length() - 1));
                    }
                    onEventComingListener.onDateConfirm(year, month);
                } catch (NumberFormatException e) {
                    ToastUtils.show(getContext(), "时间初始化错误");
                }
                dismiss();
            }
        });
    }

    private String[] getYears() {
        Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        String[] strings = new String[year - 2016];
        for (int i = 2017; i <= year; i++) {
            strings[i - 2017] = i + "年";
        }
        return strings;
    }

    private String[] getMonths(int year) {
        String[] strings;
        Calendar c = Calendar.getInstance();
        if (c.get(Calendar.YEAR) == year) {
            strings = new String[c.get(Calendar.MONTH) + 1];
        } else {
            strings = new String[12];
        }
        for (int i = 1; i <= strings.length; i++) {
            strings[i - 1] = i + "月";
        }
        return strings;
    }

    private int year, month;


    public void show(FragmentManager manager, int year, int month) {
        this.year = year;
        this.month = month;
        show(manager, "month");
    }

    @Override
    public void onDismiss(@NonNull DialogInterface dialog) {
        super.onDismiss(dialog);
        if (onEventComingListener != null) {
            onEventComingListener.onDismiss();
        }
    }

    public interface OnEventComingListener {

        void onDismiss();

        void onDateConfirm(int year, Integer month);
    }
}
