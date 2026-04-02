package com.common.tools

import android.graphics.drawable.Drawable
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import androidx.annotation.ColorInt
import androidx.annotation.DrawableRes
import androidx.annotation.FloatRange
import androidx.core.content.ContextCompat
import com.common.R
import com.common.anko.corner
import com.common.anko.dp
import com.common.anko.updateLayoutParams
import com.google.android.material.snackbar.Snackbar

object SnackbarUtils {
    /**
     * 设置Snackbar背景色
     */
    fun Snackbar.background(@ColorInt color: Int): Snackbar {
        view.setBackgroundColor(color)
        return this
    }

    /**
     * 设置Snackbar背景色
     */
    fun Snackbar.background(drawable: Drawable?): Snackbar {
        view.background = drawable
        return this
    }

    /**
     * 设置Snakebar的按钮文字颜色
     */
    fun Snackbar.actionColor(@ColorInt actionTextColor: Int): Snackbar {
        view.findViewById<Button>(R.id.snackbar_action).setTextColor(actionTextColor)
        return this
    }

    /**
     * 设置Snackbar背景色、文字颜色、按钮的文字颜色
     */
    fun Snackbar.colors(
        @ColorInt backgroundColor: Int,
        @ColorInt messageColor: Int,
        @ColorInt actionTextColor: Int,
    ): Snackbar {
        return background(backgroundColor)
            .setTextColor(messageColor)
            .actionColor(actionTextColor)
    }

    /**
     * 设置Snackbar 背景透明度
     */
    fun Snackbar.alpha(@FloatRange(from = 0.0, to = 1.0) alpha: Float): Snackbar {
        view.alpha = alpha
        return this
    }

    /**
     * 设置Snackbar显示的位置
     *  ps.这是Snackbar+FrameLayout的情况，还有一种情况是Snackbar+CoordinatorLayout,自行实现
     */
    fun Snackbar.gravity(gravity: Int): Snackbar {
        view.updateLayoutParams<FrameLayout.LayoutParams> { this.gravity = gravity }
        return this
    }

    /**
     * 设置文本左右两侧的图片
     */
    fun Snackbar.compoundDrawable(
        @DrawableRes startDrawable: Int,
        @DrawableRes endDrawable: Int,
    ): Snackbar {
        view.findViewById<TextView>(R.id.snackbar_text).apply {
            compoundDrawablePadding = 10.dp
            setCompoundDrawablesWithIntrinsicBounds(
                ContextCompat.getDrawable(context, startDrawable), null,
                ContextCompat.getDrawable(context, endDrawable), null
            )
        }
        return this
    }

    /**
     * 设置文字的对齐方式 居中,其他方式自行实现
     */
    fun Snackbar.center(): Snackbar {
        view.findViewById<TextView>(R.id.snackbar_text).apply {
            textAlignment = View.TEXT_ALIGNMENT_GRAVITY
            gravity = Gravity.CENTER
        }
        return this
    }

    fun Snackbar.layout(width: Int? = null, height: Int? = null): Snackbar {
        val param = view.layoutParams as FrameLayout.LayoutParams
        width?.let {
            param.width = it
            param.gravity = param.gravity or Gravity.CENTER_HORIZONTAL
        }
        height?.let { param.height = it }
        view.layoutParams = param
        return this
    }

    /**
     * 设置Snackbar布局的圆角半径值
     */
    fun Snackbar.radius(radius: Float): Snackbar {
        view.corner = radius
        return this
    }

}