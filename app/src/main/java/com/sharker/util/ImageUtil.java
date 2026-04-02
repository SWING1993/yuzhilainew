package com.sharker.util;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.bumptech.glide.signature.ObjectKey;
import com.sharker.app.PersistentStorage;
import com.sharker.http.RetrofitFactory;
import com.sharker.image.loader.GlideApp;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * Glide加载同一URL下的最新图片
 * 简书：https://www.jianshu.com/p/24d8f671c9e6?utm_campaign=maleskine&utm_content=note&utm_medium=seo_notes&utm_source=recommendation
 * github：https://github.com/czblse/SameUrl4Image
 */
public class ImageUtil {
    public static final String ETAG = "ETag";
    public static final String IF_NONE_MATCH = "If-None-Match";
//    public static final String LAST_MODIFIED = "Last-Modified";
//    public static final String IF_MODIFIED_SINCE = "If-Modified-Since";

    public static void loaderHeadImgWithHead(ImageView iv, String url, Drawable defaultImage) {
        Context context = iv.getContext();
        if (url.isEmpty()) {
            //当url为空时，不请求网络,加载默认图片
            iv.setImageDrawable(defaultImage);
            return;
        }
        if (iv.getDrawable() == null) {
            iv.setImageDrawable(defaultImage);
        }
        //获取url对应存储在sp中的Last-Modified或Etag
        String key = "";
//                SpUtils.getString(context, url);
        if (!TextUtils.isEmpty(key)) {
            //key非空，即本地存在缓存，先加载本地缓存
            glideLoadImg(context, key, url, iv, defaultImage);
        } else {
            //key为空，不存在缓存，加载默认图片
            Glide.with(context).load(defaultImage).into(iv);
        }
        RetrofitFactory.getInstance().getApiService()
                .getImg(url, key)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(RxLifecycleUtils.bindLifecycle(iv))
                .subscribe(it -> {
                    if (it.code() == 304) {
                        //304的时候返回的lastModified或者Etag为null，此时使用上次存储的key来加载图片
                        glideLoadImg(context, key, url, iv, defaultImage);
                    } else if (it.code() == 200) {
                        //获取响应头中的Last-Modified或Etag
                        String head = it.headers().get(ETAG);
                        //保存最新的lastModified或者Etag
//                        SpUtils.putString(context, url, head);
                        glideLoadImg(context, head, url, iv, defaultImage);
                    }
                }, Timber::e);
    }

    /**
     * 使用Glide加载图片
     *
     * @param context 上下文
     * @param key     Last-Modified或Etag
     * @param url     图片url
     * @param iv      图片控件
     */
    private static void glideLoadImg(Context context, String key, String url, ImageView iv, Drawable defaultImage) {
        GlideApp.with(context)
                .load(url)
                //图片签名信息，相同url下如果需要刷新图片，signature不同则会加载网络端的图片资源
                .signature(new ObjectKey(key))
                .placeholder(defaultImage)
                .error(defaultImage)
                .transition(DrawableTransitionOptions.withCrossFade())
                .into(iv);
    }
}