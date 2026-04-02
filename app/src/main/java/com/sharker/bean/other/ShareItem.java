package com.sharker.bean.other;

import android.graphics.Bitmap;

/**
 * 有bitmap不宜用Intent传递数据
 */
public class ShareItem {
    private String title;
    private String desc;
    private String link;
    private String imgUrl;
    private Bitmap bitmap;

    public ShareItem(String title, String desc, String link, String imgUrl) {
        this.title = title;
        this.desc = desc;
        this.link = link;
        this.imgUrl = imgUrl;
    }

    public ShareItem(Bitmap bitmap) {
        this.bitmap = bitmap;
    }

    public String getTitle() {
        return title;
    }

    public String getDesc() {
        return desc;
    }

    public String getLink() {
        return link;
    }

    public String getImgUrl() {
        return imgUrl;
    }

    public Bitmap getBitmap() {
        return bitmap;
    }

}
