package com.sharker.bean.other;

public class YearOrMonth {
    private final int yearOrMonth;
    private final String unit;

    public YearOrMonth(int yearOrMonth, String unit) {
        this.yearOrMonth = yearOrMonth;
        this.unit = unit;
    }

    public int getYearOrMonth() {
        return yearOrMonth;
    }

    public String getUnit() {
        return unit;
    }
}
