package com.sharker.util

import com.bumptech.glide.RequestManager
import com.common.banner.adapter.BannerImageAdapter
import com.common.banner.holder.BannerImageHolder
import com.sharker.R

/**
 * @description:
 * @author:  79120
 * @date :   2022/5/5 17:11
 */
abstract class BannerAdapter<T>(
    val manager: RequestManager,
    data: List<T>? = null
) : BannerImageAdapter<T>(data) {
    override fun onBindView(holder: BannerImageHolder, data: T, position: Int, size: Int) {
        manager.load(getImageUrl(data))
            .placeholder(R.mipmap.icon_default_banner)
            .error(R.mipmap.icon_default_banner)
            .into(holder.view)
    }

    abstract fun getImageUrl(t: T): String
}