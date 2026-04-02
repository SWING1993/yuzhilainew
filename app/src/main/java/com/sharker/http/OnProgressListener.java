package com.sharker.http;

/**
 * 成功回调处理
 * Created by WZG on 2016/10/20.
 */
public interface OnProgressListener {
    /**
     * 下载进度
     *
     * @param read  当前进度
     * @param count 总进度
     * @param done  是否完成
     */
    void onProgress(long read, long count, boolean done);
}