package com.sharker.bean.other;

import android.os.Parcel;
import android.os.Parcelable;

public class AppUpdate implements Parcelable {
    private String androidDownloadUrl;
    private String fileDomain;
    private String latestVersionDesc;
    private String latestVersionId;
    private boolean reviewControl;
    private int updateStrategy;//0不弹窗1推荐2强制更新
    private int versionType;

    public AppUpdate() {
    }

    protected AppUpdate(Parcel in) {
        androidDownloadUrl = in.readString();
        fileDomain = in.readString();
        latestVersionDesc = in.readString();
        latestVersionId = in.readString();
        reviewControl = in.readByte() != 0;
        updateStrategy = in.readInt();
        versionType = in.readInt();
    }

    public static final Creator<AppUpdate> CREATOR = new Creator<AppUpdate>() {
        @Override
        public AppUpdate createFromParcel(Parcel in) {
            return new AppUpdate(in);
        }

        @Override
        public AppUpdate[] newArray(int size) {
            return new AppUpdate[size];
        }
    };

    public String getAndroidDownloadUrl() {
        return androidDownloadUrl;
    }

    public void setAndroidDownloadUrl(String androidDownloadUrl) {
        this.androidDownloadUrl = androidDownloadUrl;
    }

    public String getFileDomain() {
        return fileDomain;
    }

    public void setFileDomain(String fileDomain) {
        this.fileDomain = fileDomain;
    }

    public String getLatestVersionDesc() {
        return latestVersionDesc;
    }

    public void setLatestVersionDesc(String latestVersionDesc) {
        this.latestVersionDesc = latestVersionDesc;
    }

    public String getLatestVersionId() {
        return latestVersionId;
    }

    public void setLatestVersionId(String latestVersionId) {
        this.latestVersionId = latestVersionId;
    }

    public boolean isReviewControl() {
        return reviewControl;
    }

    public void setReviewControl(boolean reviewControl) {
        this.reviewControl = reviewControl;
    }

    public int getUpdateStrategy() {
        return updateStrategy;
    }

    public void setUpdateStrategy(int updateStrategy) {
        this.updateStrategy = updateStrategy;
    }

    public int getVersionType() {
        return versionType;
    }

    public void setVersionType(int versionType) {
        this.versionType = versionType;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(androidDownloadUrl);
        dest.writeString(fileDomain);
        dest.writeString(latestVersionDesc);
        dest.writeString(latestVersionId);
        dest.writeByte((byte) (reviewControl ? 1 : 0));
        dest.writeInt(updateStrategy);
        dest.writeInt(versionType);
    }


}
