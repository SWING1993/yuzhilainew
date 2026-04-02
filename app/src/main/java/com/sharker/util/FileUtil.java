package com.sharker.util;

import static android.os.Environment.MEDIA_MOUNTED;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Base64;

import androidx.annotation.DrawableRes;
import androidx.annotation.RequiresApi;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.LifecycleOwner;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Objects;

import io.reactivex.Observable;
import io.reactivex.ObservableOnSubscribe;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class FileUtil {

    /**
     * 保存图片到本地,安卓10以下调用，并获取存储权限
     */
    @SuppressWarnings({"ResultOfMethodCallIgnored", "deprecation"})
    public static void saveBitmapToLocal(Context context, String fileName, Bitmap bitmap, LifecycleOwner lifecycle) {
        Observable.create((ObservableOnSubscribe<Boolean>) emitter -> {
                    try {
                        String dirPath = getFilePath(context, Environment.DIRECTORY_PICTURES);
                        File dirFile = new File(dirPath);
                        if (!dirFile.exists()) {
                            dirFile.mkdirs();
                        }
                        final File target = new File(dirPath, fileName);
                        if (target.exists()) {
                            target.delete();
                        }
                        target.createNewFile();
                        FileOutputStream outputStream = new FileOutputStream(target);
                        Objects.requireNonNull(bitmap).compress(Bitmap.CompressFormat.JPEG,
                                100,
                                outputStream);
                        outputStream.flush();
                        outputStream.close();
                        // 其次把文件插入到系统图库
                        MediaStore.Images.Media.insertImage(context.getContentResolver(),
                                target.getAbsolutePath(), fileName, null);
                        // 最后通知图库更新
                        context.sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE,
                                Uri.fromFile(target)));
                        emitter.onNext(true);
                        emitter.onComplete();
                    } catch (IOException e) {
                        emitter.onError(e);
                        emitter.onComplete();
                    }
                }).subscribeOn(Schedulers.io())
                .unsubscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(RxLifecycleUtils.bindLifecycle(lifecycle))
                .subscribe(aBoolean -> ToastUtils.show(context, "保存成功"),
                        throwable -> {
                            Timber.e(throwable);
                            ToastUtils.show(context, "保存失败");
                        });


    }

    /**
     * 安卓10以上直接插入系统图库，无需申请权限
     */
    @RequiresApi(api = Build.VERSION_CODES.Q)
    public static void saveBitmapToLocalByQ(Context context, String fileName,
                                            Bitmap bitmap, LifecycleOwner lifecycle) {
        Observable.create((ObservableOnSubscribe<Boolean>) emitter -> {
                    ContentValues values = new ContentValues();
                    values.put(MediaStore.Images.Media.DESCRIPTION, "预知来下载图片");
                    values.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
                    values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                    values.put(MediaStore.Images.Media.TITLE, "Image.jpg");
                    values.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/");
                    Uri uri = context.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                    try {
                        OutputStream outputStream = context.getContentResolver().openOutputStream(Objects.requireNonNull(uri));
                        Objects.requireNonNull(bitmap).compress(Bitmap.CompressFormat.JPEG, 100, outputStream);
                        Objects.requireNonNull(outputStream).close();
                        emitter.onNext(true);
                        emitter.onComplete();
                    } catch (NullPointerException | IOException e) {
                        emitter.onError(e);
                        emitter.onComplete();
                    }
                }).subscribeOn(Schedulers.io())
                .unsubscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(RxLifecycleUtils.bindLifecycle(lifecycle))
                .subscribe(aBoolean -> ToastUtils.show(context, "保存成功"),
                        throwable -> {
                            Timber.e(throwable);
                            ToastUtils.show(context, "保存失败");
                        });

    }

    public static boolean isExternalStorage() {
        return MEDIA_MOUNTED.equals(Environment.getExternalStorageState());
    }

    /**
     * 如果存在内存卡，则返回外部存储应用文件夹，否则返回内部存储应用文件夹
     */
    @SuppressWarnings("ResultOfMethodCallIgnored")
    public static String getFilePath(Context context, String dir) {
        if (isExternalStorage()) {
            File externalFile = context.getExternalFilesDir(dir);
            if (externalFile != null) {
                if (!externalFile.exists()) {
                    externalFile.mkdirs();
                }
                return externalFile.getAbsolutePath();
            }
        }
        String directoryPath = context.getFilesDir() + File.separator + dir;
        File file = new File(directoryPath);
        if (!file.exists()) {
            file.mkdirs();
        }
        return directoryPath;
    }

    /**
     * 获取APK程序信息
     */
    public static PackageInfo getApkInfo(Context context, String path) {
        if (TextUtils.isEmpty(path)) {
            return null;
        }
        return context.getPackageManager().getPackageArchiveInfo(path, PackageManager.GET_ACTIVITIES);
    }

    /**
     * 根据图片地址转换为base64编码字符串
     * todo 切换子线程处理
     */
    public static String getImageStr(Uri uri, ContentResolver resolver) {
        if (null == uri) {
            return null;
        }
        try {
            InputStream inputStream = Objects.requireNonNull(resolver.openInputStream(uri));
            ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
            int bufferSize = 1024;
            byte[] buffer = new byte[bufferSize];
            int len;
            while ((len = inputStream.read(buffer)) != -1) {
                byteBuffer.write(buffer, 0, len);
            }
            byte[] data = byteBuffer.toByteArray();
            inputStream.close();
            byteBuffer.close();
            return Base64.encodeToString(data, Base64.DEFAULT);
        } catch (IOException e) {
            return null;
        }
    }

    public static String getDrawableStr(Context context, @DrawableRes int drawableRes) {
        Drawable drawable = ContextCompat.getDrawable(context, drawableRes);
        if (drawable == null) return null;
        int width = drawable.getIntrinsicWidth();
        int height = drawable.getIntrinsicHeight();
        Bitmap.Config config = drawable.getOpacity() != PixelFormat.OPAQUE ? Bitmap.Config.ARGB_8888 : Bitmap.Config.RGB_565;
        Bitmap bitmap = Bitmap.createBitmap(width, height, config);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, width, height);
        drawable.draw(canvas);
        ByteArrayOutputStream bos=new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 40, bos);//参数100表示不压缩
        byte[] bytes=bos.toByteArray();
        return Base64.encodeToString(bytes, Base64.DEFAULT);
    }

    /**
     *  
     * bitmap转为base64 
     */
    public static String bitmapToBase64(Bitmap bitmap) {
        if (bitmap == null) return null;
        String result = null;
        ByteArrayOutputStream baos = null;
        try {
            if (bitmap != null) {
                baos = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos);
                baos.flush();
                baos.close();
                byte[] bitmapBytes = baos.toByteArray();
                result = Base64.encodeToString(bitmapBytes, Base64.DEFAULT);
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (baos != null) {
                    baos.flush();
                    baos.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return result;
    }


}
