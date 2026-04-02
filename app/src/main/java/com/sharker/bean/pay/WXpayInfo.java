package com.sharker.bean.pay;

/**
 * @description:
 * @author: 79120
 * @date :   2020/10/10 13:26
 */
public class WXpayInfo {
    private WxBuilder payParam;
    private OrderInfo orderInfo;

    public WxBuilder getPayParam() {
        return payParam;
    }

    public OrderInfo getOrderInfo() {
        return orderInfo;
    }
}
