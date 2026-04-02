package com.sharker.bean.pay;

/**
 * @description:
 * @author: 79120
 * @date :   2020/10/10 13:25
 */
public class OrderInfo {
    private String outTradeNo;
    private String orderGroupId;
    private String productType;       // 1是会员2是书籍3是直播单课4为直播预约5是充值11
    private String orderType;          //拼团用到（1-普通、2-发起拼团、3-参与拼团、4-补余款）
    private String paymentMethod;

    public String getOutTradeNo() {
        return outTradeNo;
    }

    public String getOrderGroupId() {
        return orderGroupId;
    }

    public String getProductType() {
        return productType;
    }

    public String getOrderType() {
        return orderType;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }
}
