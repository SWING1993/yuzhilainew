package com.common.banner.listener

fun interface OnBannerListener<T> {
    /**
     * 点击事件
     *
     * @param data     数据实体
     * @param position 当前位置
     */
    fun onBannerClick(data: T, position: Int)
}