package com.sharker.bean.user;

import java.util.List;

public class Bonus {
    private int monthlyLivePerformance;                                               //月度直播销售额
    private int monthlyPerformance;                                                     //月度总销售额
    private int monthlyVipPerformance;                                               //月度会员销售额
    private int totalBonus;                                                                     //总提成
    private List<Order> monthlyLiveOrderList;                          //月度直播订单
    private List<Order> monthlyVipOrderList;      //月度会员订单

    public int getMonthlyLivePerformance() {
        return monthlyLivePerformance;
    }

    public int getMonthlyPerformance() {
        return monthlyPerformance;
    }

    public int getMonthlyVipPerformance() {
        return monthlyVipPerformance;
    }

    public int getTotalBonus() {
        return totalBonus;
    }

    public List<Order> getMonthlyLiveOrderList() {
        return monthlyLiveOrderList;
    }

    public List<Order> getMonthlyVipOrderList() {
        return monthlyVipOrderList;
    }
}
