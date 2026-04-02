package com.sharker.bean.book;

import android.os.Parcel;
import android.os.Parcelable;

public class Area implements Parcelable {
    private String province;
    private String city;
    private String district;
    private String detail;

    public Area(String province, String city, String district, String details) {
        this.province = province;
        this.city = city;
        this.district = district;
        this.detail = details;
    }

    protected Area(Parcel in) {
        province = in.readString();
        city = in.readString();
        district = in.readString();
        detail = in.readString();
    }

    public static final Creator<Area> CREATOR = new Creator<Area>() {
        @Override
        public Area createFromParcel(Parcel in) {
            return new Area(in);
        }

        @Override
        public Area[] newArray(int size) {
            return new Area[size];
        }
    };

    public String getProvince() {
        return province;
    }

    public void setProvince(String provice) {
        this.province = provice;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getDetail() {
        return detail;
    }

    public void setDetails(String details) {
        this.detail = details;
    }

    public String getArea() {
        return String.format("%s%s%s", province, city, district);
    }

    public String getTotalAddress() {
        return String.format("%s%s%s%s", province, city, district, detail);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(province);
        dest.writeString(city);
        dest.writeString(district);
        dest.writeString(detail);
    }
}
