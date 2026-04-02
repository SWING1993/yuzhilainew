package com.common.view

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import androidx.annotation.ColorInt
import androidx.constraintlayout.widget.ConstraintLayout

class CardConstraintLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr), CardWidget {
    private val helper = CardHelper(context, attrs, this)

    override fun setRadiusAndShadow() {
        helper.setRadiusAndShadow()
    }

    override fun setRadius(radius: Int) {
        helper.setRadius(radius)
    }

    override fun setOutlineInset(left: Int, top: Int, right: Int, bottom: Int) {
        helper.setOutlineInset(left, top, right, bottom)
    }

    override fun setBorderColor(@ColorInt borderColor: Int) {
        helper.setBorderColor(borderColor)
    }

    override fun setBorderWidth(borderWidth: Int) {
        helper.setBorderWidth(borderWidth)
    }

    override fun setShowBorderOnlyBeforeL(showBorderOnlyBeforeL: Boolean) {
        helper.setShowBorderOnlyBeforeL(showBorderOnlyBeforeL)
    }

    override fun setOutlineExcludePadding(outlineExcludePadding: Boolean) {
        helper.setOutlineExcludePadding(outlineExcludePadding)
    }

    override fun setShadowElevation(elevation: Int) {
        helper.setShadowElevation(elevation)
    }

    override fun setShadowAlpha(alpha: Float) {
        helper.setShadowAlpha(alpha)
    }

    override fun setShadowColor(color: Int) {
        helper.setShadowColor(color)
    }

    override fun setOuterNormalColor(color: Int) {
        helper.setOuterNormalColor(color)
    }

    public override fun dispatchDraw(canvas: Canvas) {
        super.dispatchDraw(canvas)
        helper.dispatchDraw(canvas)
    }

    override fun hasBorder(): Boolean {
        return helper.hasBorder()
    }
}