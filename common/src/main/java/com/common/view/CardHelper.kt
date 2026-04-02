package com.common.view

import android.annotation.SuppressLint
import android.annotation.TargetApi
import android.content.Context
import android.graphics.*
import android.os.Build
import android.util.AttributeSet
import android.view.View
import android.view.ViewOutlineProvider
import androidx.annotation.ChecksSdkIntAtLeast
import androidx.annotation.ColorInt
import com.common.R
import java.lang.ref.WeakReference

/**
 * @description:
 * @author: 79120
 * @date :   2020/10/10 20:53
 */
class CardHelper(context: Context, attrs: AttributeSet?, owner: View) : CardWidget {
    private val mOwner: WeakReference<View> = WeakReference(owner)
    private val mMode: PorterDuffXfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
    private val mClipPaint: Paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val mBorderRect: RectF = RectF()
    private var mBorderColor = 0
    private var mBorderWidth = 1
    private var mOuterNormalColor = 0
    private var mIsShowBorderOnlyBeforeL = true
    private var mOutlineInsetRight = 0
    private var mOutlineInsetTop = 0
    private var mOutlineInsetBottom = 0
    private var mOutlineInsetLeft = 0
    private var mIsOutlineExcludePadding = false
    private var mRadius: Int = 5
    private var mShadowElevation: Int = 3
    private var mShadowAlpha: Float = 0.25F
    private var mShadowColor: Int = Color.BLACK

    override fun setRadius(radius: Int) {
        this.mRadius = radius
        setRadiusAndShadow()
    }

    override fun setShadowElevation(elevation: Int) {
        this.mShadowElevation = elevation
        if (useFeature()) {
            val owner = mOwner.get() ?: return
            owner.elevation = mShadowElevation.toFloat()
            owner.invalidateOutline()
        }
    }

    override fun setShadowAlpha(alpha: Float) {
        this.mShadowAlpha = alpha
        mOwner.get()?.invalidateOutline()
    }

    override fun setShadowColor(color: Int) {
        this.mShadowColor = color
        setShadowColorInner(color)
    }

    override fun setRadiusAndShadow() {
        val owner = mOwner.get() ?: return
        if (useFeature()) {
            owner.elevation = mShadowElevation.toFloat()
            setShadowColorInner(mShadowColor)
            owner.outlineProvider = object : ViewOutlineProvider() {
                @TargetApi(21)
                override fun getOutline(view: View, outline: Outline) {
                    val w = view.width
                    val h = view.height
                    if (w == 0 || h == 0) {
                        return
                    }
                    var mRadius = getRealRadius().toFloat()
                    val min = w.coerceAtMost(h)
                    if (mRadius * 2 > min) {
                        // 解决 OnePlus 3T 8.0 上显示变形
                        mRadius = (min shr 1).toFloat()
                    }
                    var top = mOutlineInsetTop
                    var bottom = (top + 1).coerceAtLeast(h - mOutlineInsetBottom)
                    var left = mOutlineInsetLeft
                    var right = w - mOutlineInsetRight
                    if (mIsOutlineExcludePadding) {
                        left += view.paddingLeft
                        top += view.paddingTop
                        right = (left + 1).coerceAtLeast(right - view.paddingRight)
                        bottom = (top + 1).coerceAtLeast(bottom - view.paddingBottom)
                    }
                    // outline.setAlpha will work even if shadowElevation == 0
                    outline.alpha = if (mShadowElevation == 0) 1F else mShadowAlpha
                    if (mRadius <= 0) {
                        outline.setRect(left, top, right, bottom)
                    } else {
                        outline.setRoundRect(left, top, right, bottom, mRadius)
                    }
                }
            }
            owner.clipToOutline = this.mRadius == RADIUS_OF_HALF_VIEW_WIDTH
                    || this.mRadius == RADIUS_OF_HALF_VIEW_HEIGHT
                    || this.mRadius > 0
        }
        owner.invalidate()
    }

    override fun setOutlineInset(left: Int, top: Int, right: Int, bottom: Int) {
        if (useFeature()) {
            val owner = mOwner.get() ?: return
            mOutlineInsetLeft = left
            mOutlineInsetRight = right
            mOutlineInsetTop = top
            mOutlineInsetBottom = bottom
            owner.invalidateOutline()
        }
    }

    @SuppressLint("ObsoleteSdkInt")
    @ChecksSdkIntAtLeast(api = Build.VERSION_CODES.LOLLIPOP)
    private fun useFeature(): Boolean {
        return Build.VERSION.SDK_INT >= 21
    }

    override fun setBorderColor(@ColorInt borderColor: Int) {
        mBorderColor = borderColor
        mOwner.get()?.invalidate()
    }

    override fun setBorderWidth(borderWidth: Int) {
        mBorderWidth = borderWidth
        mOwner.get()?.invalidate()
    }

    override fun setShowBorderOnlyBeforeL(showBorderOnlyBeforeL: Boolean) {
        mIsShowBorderOnlyBeforeL = showBorderOnlyBeforeL
        mOwner.get()?.invalidate()
    }

    override fun setOutlineExcludePadding(outlineExcludePadding: Boolean) {
        if (useFeature()) {
            val owner = mOwner.get() ?: return
            mIsOutlineExcludePadding = outlineExcludePadding
            owner.invalidateOutline()
        }
    }

    private fun setShadowColorInner(shadowColor: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val owner = mOwner.get() ?: return
            owner.outlineAmbientShadowColor = shadowColor
            owner.outlineSpotShadowColor = shadowColor
        }
    }

    override fun setOuterNormalColor(color: Int) {
        mOuterNormalColor = color
        mOwner.get()?.invalidate()
    }

    fun dispatchDraw(canvas: Canvas) {
        val owner = mOwner.get() ?: return
        val radius = getRealRadius()
        val needCheckFakeOuterNormalDraw = radius > 0 && !useFeature() && mOuterNormalColor != 0
        val needDrawBorder = mBorderWidth > 0 && mBorderColor != 0
        if (!needCheckFakeOuterNormalDraw && !needDrawBorder) {
            return
        }
        if (mIsShowBorderOnlyBeforeL && useFeature() && mShadowElevation != 0) {
            return
        }
        val width = canvas.width
        val height = canvas.height
        canvas.save()
        canvas.translate(owner.scrollX.toFloat(), owner.scrollY.toFloat())

        // react
        val halfBorderWith = mBorderWidth / 2f
        if (mIsOutlineExcludePadding) {
            mBorderRect[owner.paddingLeft + halfBorderWith, owner.paddingTop + halfBorderWith, width - owner.paddingRight - halfBorderWith] =
                height - owner.paddingBottom - halfBorderWith
        } else {
            mBorderRect[halfBorderWith, halfBorderWith, width - halfBorderWith] =
                height - halfBorderWith
        }
        if (needCheckFakeOuterNormalDraw) {
            val layerId = canvas.saveLayer(
                0f,
                0f,
                width.toFloat(),
                height.toFloat(),
                null
            )
            canvas.drawColor(mOuterNormalColor)
            mClipPaint.color = mOuterNormalColor
            mClipPaint.style = Paint.Style.FILL
            mClipPaint.xfermode = mMode
            canvas.drawRoundRect(mBorderRect, radius.toFloat(), radius.toFloat(), mClipPaint)
            mClipPaint.xfermode = null
            canvas.restoreToCount(layerId)
        }
        if (needDrawBorder) {
            mClipPaint.color = mBorderColor
            mClipPaint.strokeWidth = mBorderWidth.toFloat()
            mClipPaint.style = Paint.Style.STROKE
            if (radius <= 0) {
                canvas.drawRect(mBorderRect, mClipPaint)
            } else {
                canvas.drawRoundRect(mBorderRect, radius.toFloat(), radius.toFloat(), mClipPaint)
            }
        }
        canvas.restore()
    }

    override fun hasBorder(): Boolean {
        return mBorderWidth > 0
    }

    private fun getRealRadius(): Int {
        val owner = mOwner.get() ?: return mRadius
        return when (mRadius) {
            RADIUS_OF_HALF_VIEW_HEIGHT -> owner.height / 2
            RADIUS_OF_HALF_VIEW_WIDTH -> owner.width / 2
            else -> mRadius
        }
    }

    companion object {
        const val RADIUS_OF_HALF_VIEW_HEIGHT = -1
        const val RADIUS_OF_HALF_VIEW_WIDTH = -2
    }

    init {
        if (null != attrs) {
            val ta = context.obtainStyledAttributes(attrs, R.styleable.CardWidget)
            val count = ta.indexCount
            for (i in 0 until count) {
                when (val index = ta.getIndex(i)) {
                    R.styleable.CardWidget_card_borderColor -> mBorderColor =
                        ta.getColor(index, mBorderColor)
                    R.styleable.CardWidget_card_borderWidth -> mBorderWidth =
                        ta.getDimensionPixelSize(index, mBorderWidth)
                    R.styleable.CardWidget_card_radius -> mRadius =
                        ta.getDimensionPixelSize(index, 0)
                    R.styleable.CardWidget_card_outerNormalColor -> mOuterNormalColor =
                        ta.getColor(index, mOuterNormalColor)
                    R.styleable.CardWidget_card_showBorderOnlyBeforeL -> mIsShowBorderOnlyBeforeL =
                        ta.getBoolean(index, mIsShowBorderOnlyBeforeL)
                    R.styleable.CardWidget_card_shadowElevation -> mShadowElevation =
                        ta.getDimensionPixelSize(index, mShadowElevation)
                    R.styleable.CardWidget_card_shadowAlpha -> mShadowAlpha =
                        ta.getFloat(index, mShadowAlpha)
                    R.styleable.CardWidget_card_shadowColor -> mShadowColor =
                        ta.getColor(index, mShadowColor)
                    R.styleable.CardWidget_card_outlineInsetLeft -> mOutlineInsetLeft =
                        ta.getDimensionPixelSize(index, 0)
                    R.styleable.CardWidget_card_outlineInsetRight -> mOutlineInsetRight =
                        ta.getDimensionPixelSize(index, 0)
                    R.styleable.CardWidget_card_outlineInsetTop -> mOutlineInsetTop =
                        ta.getDimensionPixelSize(index, 0)
                    R.styleable.CardWidget_card_outlineInsetBottom -> mOutlineInsetBottom =
                        ta.getDimensionPixelSize(index, 0)
                    R.styleable.CardWidget_card_outlineExcludePadding -> mIsOutlineExcludePadding =
                        ta.getBoolean(index, false)
                }
            }
            ta.recycle()
        }
        setRadiusAndShadow()
    }
}