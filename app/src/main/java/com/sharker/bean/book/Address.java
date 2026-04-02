package com.sharker.bean.book;

import android.os.Parcel;
import android.os.Parcelable;

public class Address implements Parcelable {
    private Area addressBody;
    private String addressCreateTime;
    private int addressId;
    private int addressStatus;
    private String name;
    private String tel;
    private String userId;

    protected Address(Parcel in) {
        addressBody = in.readParcelable(Area.class.getClassLoader());
        addressCreateTime = in.readString();
        addressId = in.readInt();
        addressStatus = in.readInt();
        name = in.readString();
        tel = in.readString();
        userId = in.readString();
    }

    public static final Creator<Address> CREATOR = new Creator<Address>() {
        @Override
        public Address createFromParcel(Parcel in) {
            return new Address(in);
        }

        @Override
        public Address[] newArray(int size) {
            return new Address[size];
        }
    };

    public Area getAddressBody() {
        return addressBody;
    }

    public void setAddressBody(Area addressBody) {
        this.addressBody = addressBody;
    }

    public String getAddressCreateTime() {
        return addressCreateTime;
    }

    public void setAddressCreateTime(String addressCreateTime) {
        this.addressCreateTime = addressCreateTime;
    }

    public int getAddressId() {
        return addressId;
    }

    public void setAddressId(int addressId) {
        this.addressId = addressId;
    }

    public int getAddressStatus() {
        return addressStatus;
    }

    public void setAddressStatus(int addressStatus) {
        this.addressStatus = addressStatus;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTel() {
        return tel;
    }

    public void setTel(String tel) {
        this.tel = tel;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeParcelable(addressBody, flags);
        dest.writeString(addressCreateTime);
        dest.writeInt(addressId);
        dest.writeInt(addressStatus);
        dest.writeString(name);
        dest.writeString(tel);
        dest.writeString(userId);
    }
}
