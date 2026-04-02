package com.sharker.view

import android.content.Context
import android.graphics.Typeface
import android.text.TextUtils
import android.util.AttributeSet
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.sharker.R
import com.sharker.bean.AlbumData
import com.sharker.util.AppUtil
import splitties.dimensions.dp
import splitties.views.*
import splitties.views.dsl.core.add
import splitties.views.dsl.core.imageView
import splitties.views.dsl.core.lParams
import splitties.views.dsl.core.textView

/**
 * @description:
 * @author:  79120
 * @date :   2023/1/30 14:56
 */
class LessonHotspot @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {
    private val coverV: ImageView
    private val labelV: ImageView
    private val titleV: TextView
    private val subtitleV: TextView
    private var currentData: AlbumData? = null

    init {
        topPadding = dp(8)
        coverV = imageView { contentDescription = null }
        add(coverV, lParams(dp(44), dp(58)) { topMargin = dp(10) })
        labelV = imageView {
            contentDescription = null
            scaleType = ImageView.ScaleType.CENTER_CROP
        }
        add(labelV, lParams(dp(24), dp(24)) { marginStart = dp(30) })
        titleV = textView {
            textSize = 13F
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            setTypeface(typeface, Typeface.BOLD)
            textColorResource = R.color.mine_shaft
        }
        add(titleV, lParams {
            topMargin = dp(20)
            marginStart = dp(54)
        })
        subtitleV = textView {
            textSize = 11F
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            textColorResource = R.color.color909090
        }
        add(subtitleV, lParams {
            bottomMargin = dp(10)
            marginStart = dp(54)
            gravity = gravityBottom
        })
    }

    fun bindData(album: AlbumData, rank: Int) {
        currentData = album
        labelV.imageResource = when (rank) {
            0 -> R.drawable.ic_top_no1
            1 -> R.drawable.ic_top_no2
            else -> R.drawable.ic_top_no3
        }
        titleV.text = album.albumTitle
        subtitleV.text = "${album.lecturerName}   ${album.lecturerIntro}"
        Glide.with(context).load(AppUtil.unitUrl(album.albumCover))
            .placeholder(R.mipmap.icon_default_album)
            .error(R.mipmap.icon_default_album)
            .transform(RoundedCorners(dp(4)))
            .into(coverV)
    }

    fun click(data: AlbumData?.() -> Unit) {
        onClick { currentData?.let(data) }
    }
}