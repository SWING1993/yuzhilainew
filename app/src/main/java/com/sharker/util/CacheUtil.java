package com.sharker.util;

import android.content.Context;
import android.os.Build;
import android.os.Environment;

import java.io.File;
import java.text.DecimalFormat;

public class CacheUtil {

    /**
     * 获取缓存大小
     */
    public static String getTotalCacheSize(Context context) {
        long cacheSize = getFolderSize(context.getCacheDir());
        if (Environment.getExternalStorageState().equals(
                Environment.MEDIA_MOUNTED)) {
            cacheSize += getFolderSize(context.getExternalCacheDir());
        }
        return formatFileSize(cacheSize);
    }

    public static String formatFileSize(long fileS) {
        DecimalFormat df = new DecimalFormat("#.00");
        String fileSizeString = "";
        String wrongSize = "0B";
        if (fileS == 0) {
            return wrongSize;
        }
        if (fileS < 1024) {
            fileSizeString = df.format((double) fileS) + "B";
        } else if (fileS < 1048576) {
            fileSizeString = df.format((double) fileS / 1024) + "KB";
        } else if (fileS < 1073741824) {
            fileSizeString = df.format((double) fileS / 1048576) + "MB";
        } else {
            fileSizeString = df.format((double) fileS / 1073741824) + "GB";
        }
        return fileSizeString;
    }


    /**
     * 删除缓存
     */
    public static void clearAllCache(Context context) {
        deleteDir(context.getCacheDir());
        if (Environment.getExternalStorageState().equals(
                Environment.MEDIA_MOUNTED)) {
            deleteDir(context.getExternalCacheDir());
        }
    }

    private static boolean deleteDir(File dir) {
        if (dir != null && dir.isDirectory()) {
            String[] children = dir.list();
            for (String item : children) {
                boolean success = deleteDir(new File(dir, item));
                if (!success) {
                    return false;
                }
            }
        }
        if (dir == null) {
            return true;
        } else {
            return dir.delete();
        }
    }

    // 获取文件
    // Context.getExternalFilesDir() --> SDCard/Android/data/你的应用的包名/files/
    // 目录，一般放一些长时间保存的数据
    // Context.getExternalCacheDir() -->
    // SDCard/Android/data/你的应用包名/cache/目录，一般存放临时缓存数据
    private static long getFolderSize(File file) {
        long size = 0;
        try {
            File[] fileList = file.listFiles();
            for (File fileItem : fileList) {
                if (fileItem.isDirectory()) {
                    size = size + getFolderSize(fileItem);
                } else {
                    size = size + fileItem.length();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return size;
    }

//    /**
//     * 格式化单位
//     * 计算缓存的大小
//     *
//     * @param size
//     * @return
//     */
//    public static String getFormatSize(Context context, long size) {
//        return Formatter.formatFileSize(context, size);
////        double kiloByte = size / 1024;
////        if (kiloByte < 1) {
////            // return size + "Byte";
////            return "0K";
////        }
////
////        double megaByte = kiloByte / 1024;
////        if (megaByte < 1) {
////            BigDecimal result1 = new BigDecimal(Double.toString(kiloByte));
////            return result1.setScale(2, BigDecimal.ROUND_HALF_UP)
////                    .toPlainString() + "KB";
////        }
////
////        double gigaByte = megaByte / 1024;
////        if (gigaByte < 1) {
////            BigDecimal result2 = new BigDecimal(Double.toString(megaByte));
////            return result2.setScale(2, BigDecimal.ROUND_HALF_UP)
////                    .toPlainString() + "MB";
////        }
////
////        double teraBytes = gigaByte / 1024;
////        if (teraBytes < 1) {
////            BigDecimal result3 = new BigDecimal(Double.toString(gigaByte));
////            return result3.setScale(2, BigDecimal.ROUND_HALF_UP)
////                    .toPlainString() + "GB";
////        }
////        BigDecimal result4 = new BigDecimal(teraBytes);
////        return result4.setScale(2, BigDecimal.ROUND_HALF_UP).toPlainString()
////                + "TB";
//    }

    /**
     * * 清除本应用SharedPreference(/data/data/com.xxx.xxx/shared_prefs) * * @param
     * context
     */
    public static void cleanSharedPreference(Context context) {
        deleteDir(new File(context.getFilesDir().getPath()
                + context.getPackageName() + "/shared_prefs"));
    }
}