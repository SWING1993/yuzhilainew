package com.sharker.view

import android.content.Context
import android.graphics.Outline
import android.graphics.Typeface
import android.text.TextUtils
import android.util.AttributeSet
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.sharker.R
import com.sharker.bean.LiveColumnData
import com.sharker.util.AppUtil
import splitties.dimensions.dp
import splitties.resources.color
import splitties.views.*
import splitties.views.dsl.core.add
import splitties.views.dsl.core.imageView
import splitties.views.dsl.core.lParams
import splitties.views.dsl.core.textView

/**
 * @description:
 * @author:  79120
 * @date :   2023/1/31 12:52
 */
class LiveHotspot @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {
    private val coverV: ImageView
    private val labelV: ImageView
    private val titleV: TextView
    private val subtitleV: TextView
    private var currentData: LiveColumnData? = null

    init {
        topPadding = dp(8)
        coverV = imageView { contentDescription = null }
        add(coverV, lParams(dp(60), dp(54)) { topMargin = dp(10) })
        labelV = imageView {
            contentDescription = null
            scaleType = ImageView.ScaleType.CENTER_CROP
        }
        add(labelV, lParams(dp(24), dp(24)) { marginStart = dp(46) })
        titleV = textView {
            textSize = 13F
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            setTypeface(typeface, Typeface.BOLD)
            textColorResource = R.color.mine_shaft
        }
        add(titleV, lParams {
            topMargin = dp(12)
            marginStart = dp(70)
        })
        subtitleV = textView {
            textSize = 11F
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            textColorResource = R.color.color909090
        }
        add(subtitleV, lParams {
            topMargin = dp(4)
            marginStart = dp(70)
            gravity = gravityCenterVertical
        })
        add(textView {
            text = "回看"
            textSize = 10F
            gravity = gravityCenter
            horizontalPadding = dp(6)
            textColorResource = R.color.white
            backgroundColor = color(R.color.colorFFAC21)
            setCompoundDrawables(end = R.drawable.ic_playback_white)
            clipToOutline = true
            outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(p0: View, p1: Outline) {
                    p1.setRoundRect(0, 0, p0.width, p0.height, dp(8F))
                }
            }
        }, lParams(height = dp(15)) {
            bottomMargin = dp(4)
            marginStart = dp(70)
            gravity = gravityBottom
        })
    }

    fun bindData(column: LiveColumnData, rank: Int) {
        currentData = column
        labelV.imageResource = when (rank) {
            0 -> R.drawable.ic_top_no1
            1 -> R.drawable.ic_top_no2
            else -> R.drawable.ic_top_no3
        }
        titleV.text = column.columnTitle
        subtitleV.text = column.columnSubtitle
        Glide.with(context).load(AppUtil.unitUrl(column.columnCoverImg))
            .placeholder(R.mipmap.icon_default_album)
            .error(R.mipmap.icon_default_album)
            .transform(RoundedCorners(dp(2)))
            .into(coverV)
    }

    fun click(data: LiveColumnData?.() -> Unit) {
        onClick { currentData?.let(data) }
    }
}