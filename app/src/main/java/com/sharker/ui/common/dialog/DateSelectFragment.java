package com.sharker.ui.common.dialog;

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

public class DateSelectFragment extends DialogFragment {
    private OnDatePickListener onDatePickListener;

    public static DateSelectFragment getInstance() {
        return new DateSelectFragment();
    }

    public void setOnDatePickListener(OnDatePickListener onDatePickListener) {
        this.onDatePickListener = onDatePickListener;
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
        return inflater.inflate(R.layout.dialog_fragment_date_pick, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        WheelView rvStartYear = view.findViewById(R.id.rv_start_year);
        WheelView rvStartMonth = view.findViewById(R.id.rv_start_month);
        WheelView rvStartDay = view.findViewById(R.id.rv_start_day);
        WheelView rvEndYear = view.findViewById(R.id.rv_end_year);
        WheelView rvEndMonth = view.findViewById(R.id.rv_end_month);
        WheelView rvEndDay = view.findViewById(R.id.rv_end_day);
        String[] years = getYears();
        setWheelViewStyle(rvStartYear, years);
        setWheelViewStyle(rvEndYear, years);
        try {
            Calendar calendar = Calendar.getInstance();
            setWheelViewStyle(rvStartMonth, getMonths(calendar.get(Calendar.YEAR)));
            setWheelViewStyle(rvEndMonth, getMonths(calendar.get(Calendar.YEAR)));
            setWheelViewStyle(rvStartDay, getDays(calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH) + 1));
            setWheelViewStyle(rvEndDay, getDays(calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH) + 1));
        } catch (Exception e) {
            Timber.d(e);
        }
        rvStartYear.setOnValueChangedListener((picker, oldVal, newVal) -> {
            try {
                rvStartMonth.refreshByNewDisplayedValues(getMonths(Integer.parseInt(years[newVal])));
                rvStartDay.refreshByNewDisplayedValues(getDays(Integer.parseInt(years[newVal]), 1));
            } catch (Exception e) {
                Timber.d(e);
            }
        });
        rvStartMonth.setOnValueChangedListener((picker, oldVal, newVal) -> {
            try {
                rvStartDay.refreshByNewDisplayedValues(getDays(Integer.parseInt(rvStartYear.getContentByCurrValue()), Integer.parseInt(rvStartMonth.getContentByCurrValue())));
            } catch (Exception e) {
                Timber.d(e);
            }
        });
        rvEndYear.setOnValueChangedListener((picker, oldVal, newVal) -> {
            try {
                rvEndMonth.refreshByNewDisplayedValues(getMonths(Integer.parseInt(years[newVal])));
                rvEndDay.refreshByNewDisplayedValues(getDays(Integer.parseInt(years[newVal]), 1));
            } catch (Exception e) {
                Timber.d(e);
            }
        });
        rvEndMonth.setOnValueChangedListener((picker, oldVal, newVal) -> {
            try {
                rvEndDay.refreshByNewDisplayedValues(getDays(Integer.parseInt(rvEndYear.getContentByCurrValue()), Integer.parseInt(rvEndMonth.getContentByCurrValue())));
            } catch (Exception e) {
                Timber.d(e);
            }
        });
        view.findViewById(R.id.tv_cancel).setOnClickListener(v -> dismiss());
        view.findViewById(R.id.tv_sure).setOnClickListener(v -> {
            if (rvEndYear.getValue() < rvStartYear.getValue()
                    || rvEndMonth.getValue() < rvStartMonth.getValue()
                    || rvEndDay.getValue() < rvStartDay.getValue()) {
                ToastUtils.show(getContext(), "结束时间不能早于开始时间，请重新选择");
                return;
            }
            if (onDatePickListener != null) {
                onDatePickListener.choose(
                        rvStartYear.getContentByCurrValue() + "-" +
                                rvStartMonth.getContentByCurrValue() + "-" +
                                rvStartDay.getContentByCurrValue(),
                        rvEndYear.getContentByCurrValue() + "-" +
                                rvEndMonth.getContentByCurrValue() + "-" +
                                rvEndDay.getContentByCurrValue());
                dismiss();
            }
        });
    }

    private void setWheelViewStyle(WheelView view, String[] data) {
        view.refreshByNewDisplayedValues(data);
        view.setWrapSelectorWheel(false);
        view.post(() -> view.setValue(data.length - 1));
        view.setNormalTextColor(Color.parseColor("#333333"));
        view.setSelectedTextColor(Color.parseColor("#ff654f"));
    }

    public void show(FragmentManager manager) {
        show(manager, "date");
    }

    private String[] getYears() {
        Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        String[] strings = new String[year - 2016];
        for (int i = 2017; i <= year; i++) {
            strings[i - 2017] = String.valueOf(i);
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
            strings[i - 1] = String.valueOf(i);
        }
        return strings;
    }

    private String[] getDays(int year, int month) {
        String[] strings;
        Calendar c = Calendar.getInstance();
        if (c.get(Calendar.YEAR) != year || c.get(Calendar.MONTH) + 1 != month) {
            c.set(year, month, 0);
        }
        strings = new String[c.get(Calendar.DAY_OF_MONTH)];

        for (int i = 1; i <= strings.length; i++) {
            strings[i - 1] = String.valueOf(i);
        }
        return strings;
    }

    public interface OnDatePickListener {
        void choose(String start, String end);
    }
}
