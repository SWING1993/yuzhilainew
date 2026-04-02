package com.sharker.bean.user;

import android.os.Parcel;
import android.os.Parcelable;

import com.chad.library.adapter.base.entity.MultiItemEntity;
import com.sharker.bean.LiveColumnData;
import com.sharker.bean.UserData;
import com.sharker.bean.book.Book;
import com.sharker.bean.pay.PayParams;

public class Order implements MultiItemEntity, Parcelable {
    public static final int ITEM_CARD = 0;
    public static final int ITEM_BOOK = 1;
    public static final int ITEM_LIVE = 2;

    public static final int ITEM_LECTURE = 11;
    private final String outTradeNo;
    private final String inviterId;
    private final String consigneeId;
    private final int productType;        //1是会员2是书籍3是直播单课4为直播预约
    private final String productId;       //如果是会员，则1是技能2是大年卡
    private final int productQuantity;
    private final int totalFee;
    private final int orderType;
    private final String orderGroupId;
    private final int orderStatus;
    private final String orderCreateTime;
    private final String orderFinishTime;
    private final String orderRefundTime;
    private final String orderRemark;
    private final String paymentMethod;
    private final String clientOs;
    private final String orderAddress;
    private final String expressNo;
    private final PayParams.InvoiceInformation invoiceInformation;
    private PayParams.OrderAttachParam orderAttachParam;
    private final Book book;
    private LiveColumnData liveColumn;
    private UserData user;
    private VipRecord vipRecord;

    private  LectureApply lectureApply;

    protected Order(Parcel in) {
        outTradeNo = in.readString();
        inviterId = in.readString();
        consigneeId = in.readString();
        productType = in.readInt();
        productId = in.readString();
        productQuantity = in.readInt();
        totalFee = in.readInt();
        orderType = in.readInt();
        orderGroupId = in.readString();
        orderStatus = in.readInt();
        orderCreateTime = in.readString();
        orderFinishTime = in.readString();
        orderRefundTime = in.readString();
        orderRemark = in.readString();
        paymentMethod = in.readString();
        clientOs = in.readString();
        orderAddress = in.readString();
        expressNo = in.readString();
        invoiceInformation = in.readParcelable(PayParams.InvoiceInformation.class.getClassLoader());
        book = in.readParcelable(Book.class.getClassLoader());
        lectureApply = in.readParcelable(Book.class.getClassLoader());

    }

    public static final Creator<Order> CREATOR = new Creator<Order>() {
        @Override
        public Order createFromParcel(Parcel in) {
            return new Order(in);
        }

        @Override
        public Order[] newArray(int size) {
            return new Order[size];
        }
    };

    public Book getBook() {
        return book;
    }
    public LectureApply getLectureApply() {
        return lectureApply;
    }
    public LiveColumnData getLiveColumn() {
        return liveColumn;
    }

    public int getProductType() {
        return productType;
    }

    public String getProductId() {
        return productId;
    }

    public int getProductQuantity() {
        return productQuantity;
    }

    public String getExpressNo() {
        return expressNo;
    }

    public int getTotalFee() {
        return totalFee;
    }

    public int getOrderStatus() {
        return orderStatus;
    }

    public String getOrderCreateTime() {
        return orderCreateTime;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public UserData getUser() {
        return user;
    }

    public VipRecord getVipRecord() {
        return vipRecord;
    }

    public void setVipRecord(VipRecord vipRecord) {
        this.vipRecord = vipRecord;
    }

    @Override
    public int getItemType() {
        if (productType == 1) {
            return ITEM_CARD;
        } else if (productType == 2) {
            return ITEM_BOOK;
        } else if (productType == 3 || productType == 4) {
            return ITEM_LIVE;
        } else if (productType == 11) {
            return ITEM_LECTURE;
        }
        return -1;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(outTradeNo);
        dest.writeString(inviterId);
        dest.writeString(consigneeId);
        dest.writeInt(productType);
        dest.writeString(productId);
        dest.writeInt(productQuantity);
        dest.writeInt(totalFee);
        dest.writeInt(orderType);
        dest.writeString(orderGroupId);
        dest.writeInt(orderStatus);
        dest.writeString(orderCreateTime);
        dest.writeString(orderFinishTime);
        dest.writeString(orderRefundTime);
        dest.writeString(orderRemark);
        dest.writeString(paymentMethod);
        dest.writeString(clientOs);
        dest.writeString(orderAddress);
        dest.writeString(expressNo);
        dest.writeParcelable(invoiceInformation, flags);
        dest.writeParcelable(book, flags);
        dest.writeParcelable(lectureApply, flags);

    }

    public static class VipRecord {
        private String vipBeginTime;
        private String vipEndTime;

        public String getVipBeginTime() {
            return vipBeginTime;
        }

        public void setVipBeginTime(String vipBeginTime) {
            this.vipBeginTime = vipBeginTime;
        }

        public String getVipEndTime() {
            return vipEndTime;
        }

        public void setVipEndTime(String vipEndTime) {
            this.vipEndTime = vipEndTime;
        }
    }
}
