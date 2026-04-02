package com.common.banner.indicator

import android.content.Context
import android.content.res.TypedArray
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.util.AttributeSet
import androidx.annotation.DrawableRes
import com.common.R

/**
 * Drawable指示器
 */
class DrawableIndicator @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
    @DrawableRes normalResId: Int? = null,
    @DrawableRes selectedResId: Int? = null
) : BaseIndicator(context, attrs, defStyleAttr) {
    private val normalBitmap: Bitmap?
    private val selectedBitmap: Bitmap?

    init {
        val a: TypedArray = context.obtainStyledAttributes(attrs, R.styleable.DrawableIndicator)
        val normal: BitmapDrawable? =
            a.getDrawable(R.styleable.DrawableIndicator_normal_drawable) as? BitmapDrawable
        val selected: BitmapDrawable? =
            a.getDrawable(R.styleable.DrawableIndicator_selected_drawable) as? BitmapDrawable
        normalBitmap =if (normalResId!=null){
            BitmapFactory.decodeResource(resources, normalResId)
        }else normal?.bitmap
        selectedBitmap =if (selectedResId!=null){
            BitmapFactory.decodeResource(resources, selectedResId)
        }else selected?.bitmap
        a.recycle()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        val count = config.indicatorSize
        if (count <= 1) {
            return
        }
        setMeasuredDimension(
            (selectedBitmap?.width?:0) * (count - 1) + (selectedBitmap?.width?:0) + config.indicatorSpace * (count - 1),
            (normalBitmap?.height?:0).coerceAtLeast(selectedBitmap?.height?:0)
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val count = config.indicatorSize
        if (count <= 1 || normalBitmap == null || selectedBitmap == null) {
            return
        }
        var left = 0f
        for (i in 0 until count) {
            canvas.drawBitmap(
                if (config.currentPosition == i) selectedBitmap else normalBitmap,
                left,
                0f,
                mPaint
            )
            left += (normalBitmap.width + config.indicatorSpace).toFloat()
        }
    }
}