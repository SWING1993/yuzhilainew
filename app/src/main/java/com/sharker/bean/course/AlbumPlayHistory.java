package com.sharker.bean.course;

import android.os.Parcel;
import android.os.Parcelable;

public class AlbumPlayHistory implements Parcelable {

    private String albumId;
    private String albumPlayProgressCover;
    private String albumTitle;
    private int courseId;
    private int courseNo;
    private double courseProgress;
    private int courseSum;

    protected AlbumPlayHistory(Parcel in) {
        albumId = in.readString();
        albumPlayProgressCover = in.readString();
        albumTitle = in.readString();
        courseId = in.readInt();
        courseNo = in.readInt();
        courseProgress = in.readDouble();
        courseSum = in.readInt();
    }

    public static final Creator<AlbumPlayHistory> CREATOR = new Creator<AlbumPlayHistory>() {
        @Override
        public AlbumPlayHistory createFromParcel(Parcel in) {
            return new AlbumPlayHistory(in);
        }

        @Override
        public AlbumPlayHistory[] newArray(int size) {
            return new AlbumPlayHistory[size];
        }
    };

    public String getAlbumId() {
        return albumId;
    }

    public void setAlbumId(String albumId) {
        this.albumId = albumId;
    }

    public String getAlbumPlayProgressCover() {
        return albumPlayProgressCover;
    }

    public void setAlbumPlayProgressCover(String albumPlayProgressCover) {
        this.albumPlayProgressCover = albumPlayProgressCover;
    }

    public String getAlbumTitle() {
        return albumTitle;
    }

    public void setAlbumTitle(String albumTitle) {
        this.albumTitle = albumTitle;
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public int getCourseNo() {
        return courseNo;
    }

    public void setCourseNo(int courseNo) {
        this.courseNo = courseNo;
    }

    public double getCourseProgress() {
        return courseProgress;
    }

    public void setCourseProgress(double courseProgress) {
        this.courseProgress = courseProgress;
    }

    public int getCourseSum() {
        return courseSum;
    }

    public void setCourseSum(int courseSum) {
        this.courseSum = courseSum;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(albumId);
        dest.writeString(albumPlayProgressCover);
        dest.writeString(albumTitle);
        dest.writeInt(courseId);
        dest.writeInt(courseNo);
        dest.writeDouble(courseProgress);
        dest.writeInt(courseSum);
    }
}