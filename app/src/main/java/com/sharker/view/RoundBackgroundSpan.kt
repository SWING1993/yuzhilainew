package com.sharker.view

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.text.style.ReplacementSpan


/**
 * @description:
 * @author:  79120
 * @date :   2021/4/2 17:13
 */
class RoundBackgroundSpan(private val radius: Int, private val margin: Int) : ReplacementSpan() {
    private val mBgPaint: Paint = Paint()
    private val mStrokeWidth = 2F
    private var expectedSize = 0

    init {
        mBgPaint.color = Color.WHITE
        mBgPaint.style = Paint.Style.STROKE
        mBgPaint.strokeWidth = mStrokeWidth
        mBgPaint.isAntiAlias = true
    }

    override fun getSize(
        paint: Paint,
        text: CharSequence?,
        start: Int,
        end: Int,
        fm: Paint.FontMetricsInt?,
    ): Int {
        val paintFontMetrics = paint.fontMetrics
        fm?.apply {
            ascent = paintFontMetrics.ascent.toInt()
            bottom = paintFontMetrics.bottom.toInt() + radius
            descent = paintFontMetrics.descent.toInt()
            leading = paintFontMetrics.leading.toInt()
            top = paintFontMetrics.top.toInt() - radius
        }

        val height = fm?.let { it.bottom - it.top } ?: 0
        val expectedWidth = paint.measureText(text, start, end) + 2 * radius
        expectedSize = if (expectedWidth > height && expectedWidth - height > 3) {
            margin * 2 + 2 * mStrokeWidth.toInt() + expectedWidth.toInt()
        } else {
            margin * 2 + 2 * mStrokeWidth.toInt() + height
        }
        return expectedSize
    }

    override fun draw(
        canvas: Canvas,
        text: CharSequence,
        start: Int,
        end: Int,
        x: Float,
        top: Int,
        y: Int,
        bottom: Int,
        paint: Paint,
    ) {
        val textWidth = paint.measureText(text, start, end)
        val bgRect = RectF(
            x + margin,
            top.toFloat(),
            x + expectedSize - margin,
            bottom.toFloat()
        )
        canvas.drawRoundRect(bgRect, radius.toFloat(), radius.toFloat(), mBgPaint)
        canvas.drawText(text, start, end, x + margin  + (bgRect.width() - textWidth) / 2, y.toFloat(), paint)
    }
}