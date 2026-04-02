package com.sharker.bean.other;

import android.os.Parcel;
import android.os.Parcelable;

import com.sharker.bean.Redirect;

public class Notice implements Parcelable {

    private String dialogCreateTime;
    private int dialogId;
    private String dialogImage;
    private Redirect dialogRedirect;
    private int dialogStatus;
    private String dialogTitle;

    public Notice() {
    }

    protected Notice(Parcel in) {
        dialogCreateTime = in.readString();
        dialogId = in.readInt();
        dialogImage = in.readString();
        dialogRedirect = in.readParcelable(Redirect.class.getClassLoader());
        dialogStatus = in.readInt();
        dialogTitle = in.readString();
    }

    public static final Creator<Notice> CREATOR = new Creator<Notice>() {
        @Override
        public Notice createFromParcel(Parcel in) {
            return new Notice(in);
        }

        @Override
        public Notice[] newArray(int size) {
            return new Notice[size];
        }
    };

    public String getDialogCreateTime() {
        return dialogCreateTime;
    }

    public void setDialogCreateTime(String dialogCreateTime) {
        this.dialogCreateTime = dialogCreateTime;
    }

    public int getDialogId() {
        return dialogId;
    }

    public void setDialogId(int dialogId) {
        this.dialogId = dialogId;
    }

    public String getDialogImage() {
        return dialogImage;
    }

    public void setDialogImage(String dialogImage) {
        this.dialogImage = dialogImage;
    }

    public Redirect getDialogRedirect() {
        return dialogRedirect;
    }

    public void setDialogRedirect(Redirect dialogRedirect) {
        this.dialogRedirect = dialogRedirect;
    }

    public int getDialogStatus() {
        return dialogStatus;
    }

    public void setDialogStatus(int dialogStatus) {
        this.dialogStatus = dialogStatus;
    }

    public String getDialogTitle() {
        return dialogTitle;
    }

    public void setDialogTitle(String dialogTitle) {
        this.dialogTitle = dialogTitle;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(dialogCreateTime);
        dest.writeInt(dialogId);
        dest.writeString(dialogImage);
        dest.writeInt(dialogStatus);
        dest.writeString(dialogTitle);
    }
}
