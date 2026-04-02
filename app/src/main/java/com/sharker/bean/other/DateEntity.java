package com.sharker.bean.other;

public class DateEntity {
    private int year;
    private int moth;
    private int day;
    private int week;

    public DateEntity() {
        this.year = 0;
        this.moth = 0;
        this.day = 0;
        this.week = 0;
    }

    public DateEntity(int year, int moth, int day, int week) {
        this.year = year;
        this.moth = moth;
        this.day = day;
        this.week = week;
    }

    public String getDateString() {
        String month = this.moth + 1 >= 10 ? Integer.toString(this.moth + 1) : "0" + (this.moth + 1);
        String day = this.day >= 10 ? Integer.toString(this.day) : "0" + this.day;
        return year + "-" + month + "-" + day;
    }

    public void setWeek(int week) {
        this.week = week;
    }

    public int getWeek() {
        return week;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public int getMoth() {
        return moth;
    }

    public void setMoth(int moth) {
        this.moth = moth;
    }

    public int getDay() {
        return day;
    }

    public void setDay(int day) {
        this.day = day;
    }
}