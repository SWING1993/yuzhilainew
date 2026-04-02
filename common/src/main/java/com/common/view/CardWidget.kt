package com.common.view

import androidx.annotation.ColorInt

/**
 * @description:
 * @author: 79120
 * @date :   2020/10/10 20:09
 */
interface CardWidget {
    fun setRadius(radius: Int)
    fun setShadowElevation(elevation: Int)
    fun setShadowAlpha(alpha: Float)
    fun setShadowColor(color: Int)
    fun setRadiusAndShadow()
    fun setOutlineInset(left: Int, top: Int, right: Int, bottom: Int)
    fun setBorderColor(@ColorInt borderColor: Int)
    fun setBorderWidth(borderWidth: Int)
    fun setShowBorderOnlyBeforeL(showBorderOnlyBeforeL: Boolean)
    fun setOutlineExcludePadding(outlineExcludePadding: Boolean)
    fun setOuterNormalColor(color: Int)
    fun hasBorder(): Boolean
}