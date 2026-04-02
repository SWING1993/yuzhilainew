package com.sharker.video.view

import android.content.Context
import android.util.AttributeSet
import xyz.doikki.videoplayer.player.VideoView

/**
 * @description:
 * @author:  79120
 * @date :   2022/5/31 15:33
 */
class PlayerView @JvmOverloads constructor(
    context: Context,
    attr: AttributeSet? = null,
    defStyle: Int = 0
) : VideoView(context, attr, defStyle) {
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        var widthSpec = widthMeasureSpec
        var heightSpec = heightMeasureSpec
        //获取宽度的模式和尺寸
        var widthSize = MeasureSpec.getSize(widthMeasureSpec)
        val widthMode = MeasureSpec.getMode(widthMeasureSpec)
        //获取高度的模式和尺寸
        var heightSize = MeasureSpec.getSize(heightMeasureSpec)
        val heightMode = MeasureSpec.getMode(heightMeasureSpec)
        //宽确定，高不确定
        when {
            widthMode == MeasureSpec.EXACTLY -> {
                heightSize = (widthSize * 9 / 16 + 0.5f).toInt()
                heightSpec = MeasureSpec.makeMeasureSpec(heightSize, MeasureSpec.EXACTLY)
            }
            heightMode == MeasureSpec.EXACTLY -> {
                widthSize = (heightSize * 16 / 9 + 0.5f).toInt()
                widthSpec = MeasureSpec.makeMeasureSpec(widthSize, MeasureSpec.EXACTLY)
            }
            else -> throw RuntimeException("无法设定宽高比")
        }
        super.onMeasure(widthSpec, heightSpec)
    }
}