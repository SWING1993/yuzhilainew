package com.sharker.bean.live;

public class LiveReserve {
    private String productId;
    private OrderAttachParam orderAttachParam;

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public OrderAttachParam getOrderAttachParam() {
        return orderAttachParam;
    }

    public void setOrderAttachParam(OrderAttachParam orderAttachParam) {
        this.orderAttachParam = orderAttachParam;
    }

    public static class OrderAttachParam {
        private String storeType;
        private String storeNum;
        private String storeAge;
    }
}
