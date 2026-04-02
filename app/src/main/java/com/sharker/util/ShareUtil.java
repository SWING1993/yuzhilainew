package com.sharker.util;

import android.app.Activity;
import android.graphics.Bitmap;
import android.text.TextUtils;

import com.sharker.R;
import com.umeng.socialize.ShareAction;
import com.umeng.socialize.UMShareAPI;
import com.umeng.socialize.bean.SHARE_MEDIA;
import com.umeng.socialize.media.UMImage;
import com.umeng.socialize.media.UMWeb;


/**
 * Created by Administrator on 2017/5/21.
 */

public class ShareUtil {

    public static void openShare(Activity activity, String url, String title, String des, String image, SHARE_MEDIA platform) {
        if (!UMShareAPI.get(activity).isInstall(activity, platform)) {
            ToastUtils.show(activity, "您的手机尚未安装该应用");
        }
        UMImage thumb;
        if (TextUtils.isEmpty(image)) {
            thumb = new UMImage(activity, R.mipmap.icon_yuzhilai_normal);
        } else {
            thumb = new UMImage(activity, image);
        }
        if (TextUtils.isEmpty(title)) {
            title = "预知来";
        }
        if (TextUtils.isEmpty(des)) {
            des = "学习更多美业知识";
        }
        UMWeb web = new UMWeb(url);
        web.setTitle(title);//标题
        web.setThumb(thumb);  //缩略图
        web.setDescription(des);//描述
        try {
            new ShareAction(activity)
                    .withMedia(web)
                    .setPlatform(platform)
                    .share();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void openImage(Activity activity, Bitmap bitmap, SHARE_MEDIA platform) {
        UMImage image = new UMImage(activity, bitmap);//bitmap文件
        UMImage thumb = new UMImage(activity, bitmap);
        image.setThumb(thumb);
        new ShareAction(activity).withMedia(image)
                .setPlatform(platform)
                .share();
    }
}
