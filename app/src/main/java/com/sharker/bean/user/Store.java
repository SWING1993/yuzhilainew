package com.sharker.bean.user;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @description:
 * @author: 79120
 * @date :   2021/7/29 10:45
 */
public class Store implements Parcelable {
    private final Integer shopId;
    private final String shopName;

    protected Store(Parcel in) {
        if (in.readByte() == 0) {
            shopId = null;
        } else {
            shopId = in.readInt();
        }
        shopName = in.readString();
    }

    public static final Creator<Store> CREATOR = new Creator<Store>() {
        @Override
        public Store createFromParcel(Parcel in) {
            return new Store(in);
        }

        @Override
        public Store[] newArray(int size) {
            return new Store[size];
        }
    };

    public Integer getShopId() {
        return shopId;
    }

    public String getShopName() {
        return shopName;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        if (shopId == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeInt(shopId);
        }
        dest.writeString(shopName);
    }
}
