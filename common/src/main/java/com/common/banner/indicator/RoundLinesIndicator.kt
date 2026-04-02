package com.common.banner.indicator

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet

class RoundLinesIndicator @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : BaseIndicator(context, attrs, defStyleAttr) {
    private val oval = RectF(0F, 0F, width.toFloat(), config.height.toFloat())
    private val rectF: RectF
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        val count = config.indicatorSize
        if (count <= 1) return
        setMeasuredDimension((config.selectedWidth * count), config.height)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val count = config.indicatorSize
        if (count <= 1) return
        mPaint.color = config.normalColor
        canvas.drawRoundRect(oval, config.radius.toFloat(), config.radius.toFloat(), mPaint)
        mPaint.color = config.selectedColor
        canvas.drawRoundRect(rectF, config.radius.toFloat(), config.radius.toFloat(), mPaint)
    }

    init {
        mPaint.style = Paint.Style.FILL
        val left = config.currentPosition * config.selectedWidth.toFloat()
        rectF = RectF(left, 0F, left + config.selectedWidth, config.height.toFloat())
    }
}