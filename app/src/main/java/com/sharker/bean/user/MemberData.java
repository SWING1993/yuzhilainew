package com.sharker.bean.user;

import androidx.annotation.DrawableRes;

/**
 * @description:
 * @author: 79120
 * @date :   2020/9/24 14:32
 */
public class MemberData {
    @DrawableRes
    private int drawable;
    private String tip1;
    private String tip2;
    private String title;
    private String endTime;
    private String price;

    public MemberData(int drawable, String tip1, String tip2, String title,String price) {
        this.drawable = drawable;
        this.tip1 = tip1;
        this.tip2 = tip2;
        this.title = title;
        this.price=price;
    }

    public int getDrawable() {
        return drawable;
    }

    public void setDrawable(int drawable) {
        this.drawable = drawable;
    }

    public String getTip1() {
        return tip1;
    }

    public void setTip1(String tip1) {
        this.tip1 = tip1;
    }

    public String getTip2() {
        return tip2;
    }

    public void setTip2(String tip2) {
        this.tip2 = tip2;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

}
