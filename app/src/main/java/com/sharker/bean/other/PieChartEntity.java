package com.sharker.bean.other;

public class PieChartEntity {
    private final String description;
    private final String title;
    private final float percent;
    private final int color;

    public PieChartEntity(String description,String title, float percent, int color) {
        this.description = description;
        this.title = title;
        this.percent = percent;
        this.color = color;
    }

    public String getDescription() {
        return description;
    }

    public String getTitle() {
        return title;
    }

    public float getPercent() {
        return percent;
    }

    public int getColor() {
        return color;
    }

}
