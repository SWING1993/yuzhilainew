package com.sharker.bean.pay;

import android.os.Parcel;
import android.os.Parcelable;


import com.google.gson.JsonObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PayParams {
    private String inviterId;
    private String openid;
    private String consigneeId;
    //@see Product
    @Deprecated
    private String productType;                                       // 1是会员2是书籍3是直播单课4为直播预约5是充值
    //@see Product
    @Deprecated
    private String productId;
    //    private int productQuantity;
    private String orderType;                                           //拼团用到（1-普通、2-发起拼团、3-参与拼团、4-补余款）
    private String orderGroupId;                                      //拼团用到（3-参与拼团、4-补余款）
    private String addressId;
    private String orderRemark;
    private String paymentMethod;                                  //alipay    ---wxpay
    private InvoiceInformation invoiceInformation;
    private JsonObject  orderAttachParam;  //修改为后台返回什么就传什么
    private List<Product> productList;

    public PayParams() {
    }

    /**
     * @param productType //1是会员、2是书籍、3是直播单课、4为直播预约
     * @param productId   产品id
     * @param consigneeId 开通会员用到,用户id,是自己就不传
     */
    public PayParams(String productType, String productId, String consigneeId) {
        this.consigneeId = consigneeId;
        this.productType = productType;
        this.productId = productId;
    }

    public String getInviterId() {
        return inviterId;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public void setInviterId(String inviterId) {
        this.inviterId = inviterId;
    }

    public void setProductList(List<Product> productList) {
        this.productList = productList;
    }

    public String getOpenid() {
        return openid;
    }

    public void setOpenid(String openid) {
        this.openid = openid;
    }

    public String getConsigneeId() {
        return consigneeId;
    }

    public void setConsigneeId(String consigneeId) {
        this.consigneeId = consigneeId;
    }

    public String getProductType() {
        return productType;
    }

    public void setProductType(String productType) {
        this.productType = productType;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getOrderType() {
        return orderType;
    }

    public void setOrderType(String orderType) {
        this.orderType = orderType;
    }

    public String getOrderGroupId() {
        return orderGroupId;
    }

    public void setOrderGroupId(String orderGroupId) {
        this.orderGroupId = orderGroupId;
    }

    public String getAddressId() {
        return addressId;
    }

    public void setAddressId(String addressId) {
        this.addressId = addressId;
    }

    public String getOrderRemark() {
        return orderRemark;
    }

    public void setOrderRemark(String orderRemark) {
        this.orderRemark = orderRemark;
    }

    public InvoiceInformation getInvoiceInformation() {
        return invoiceInformation;
    }

    public void setInvoiceInformation(InvoiceInformation invoiceInformation) {
        this.invoiceInformation = invoiceInformation;
    }

    public JsonObject getOrderAttachParam() {
        return orderAttachParam;
    }

    public void setOrderAttachParam(JsonObject orderAttachParam) {
        this.orderAttachParam = orderAttachParam;
    }

    public static class InvoiceInformation implements Parcelable {
        private final String invoiceTitle;
        private final String invoiceNumber;

        public InvoiceInformation(String invoiceTitle, String invoiceNumber) {
            this.invoiceTitle = invoiceTitle;
            this.invoiceNumber = invoiceNumber;
        }

        protected InvoiceInformation(Parcel in) {
            invoiceTitle = in.readString();
            invoiceNumber = in.readString();
        }

        public static final Creator<InvoiceInformation> CREATOR = new Creator<InvoiceInformation>() {
            @Override
            public InvoiceInformation createFromParcel(Parcel in) {
                return new InvoiceInformation(in);
            }

            @Override
            public InvoiceInformation[] newArray(int size) {
                return new InvoiceInformation[size];
            }
        };

        public String getInvoiceTitle() {
            return invoiceTitle;
        }

        public String getInvoiceNumber() {
            return invoiceNumber;
        }

        @Override
        public int describeContents() {
            return 0;
        }

        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeString(invoiceTitle);
            dest.writeString(invoiceNumber);
        }
    }

    public static class OrderAttachParam {
        private String storeType;
        private String storeNum;
        private String storeAge;
        private int lectureApplyId;
    }

    public static class Product {
        private final String productType;     // 1是会员2是书籍3是直播单课4为直播预约5是充值
        private final int productQuantity;
        private final int productId;

        public Product(String productType, int productQuantity, int productId) {
            this.productType = productType;
            this.productQuantity = productQuantity;
            this.productId = productId;
        }
    }
}
