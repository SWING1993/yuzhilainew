package com.sharker.view

import android.content.Context
import android.util.AttributeSet
import android.view.ViewGroup
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.sharker.R
import com.youth.banner.Banner
import com.youth.banner.adapter.BannerAdapter
import com.youth.banner.holder.BannerImageHolder
import com.youth.banner.indicator.RectangleIndicator
import splitties.views.dsl.core.imageView
import splitties.views.dsl.core.lParams
import splitties.views.dsl.core.matchParent

/**
 * @description:
 * @author:  79120
 * @date :   2023/2/2 9:46
 */
class CommonBanner<T> @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : Banner<T, BannerAdapter<T, BannerImageHolder>>(context, attrs, defStyleAttr) {

    init {
        indicator = RectangleIndicator(context)
    }

    fun setBannerLoader(loader:(T) -> String?) {
        setAdapter(ImageAdapter(context, loader))
    }

    inner class ImageAdapter(private val ctx: Context, private val loader: T.() -> String?) : BannerAdapter<T, BannerImageHolder>(null) {
        override fun onCreateHolder(parent: ViewGroup, viewType: Int): BannerImageHolder {
            return BannerImageHolder(parent.imageView {
                layoutParams = lParams(matchParent, matchParent)
                contentDescription = null
                adjustViewBounds = true
                scaleType = ImageView.ScaleType.CENTER_CROP
            })
        }

        override fun onBindView(holder: BannerImageHolder, data: T, position: Int, size: Int) {
            Glide.with(ctx)
                .load(data.loader())
                .placeholder(R.mipmap.icon_default_banner)
                .error(R.mipmap.icon_default_banner)
                .into(holder.imageView)
        }
    }
}