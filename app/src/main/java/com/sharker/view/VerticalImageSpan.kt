package com.sharker.view

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.drawable.Drawable
import android.text.style.ImageSpan

/**
 * @description:
 * @author:  79120
 * @date :   2022/8/26 9:28
 */
class VerticalImageSpan(drawable: Drawable) : ImageSpan(drawable) {
    override fun draw(
        canvas: Canvas,
        text: CharSequence?,
        start: Int,
        end: Int,
        x: Float,
        top: Int,
        y: Int,
        bottom: Int,
        paint: Paint
    ) {
        val fontMetrics = paint.fontMetrics
        val bound = drawable.bounds
        val transY =
            (y + fontMetrics.ascent + y + fontMetrics.descent - bound.bottom - bound.top) / 2
        canvas.save()
        canvas.translate(x, transY)
        drawable.draw(canvas)
        canvas.restore()
    }
}