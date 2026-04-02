package com.sharker.view

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.text.TextUtils
import android.util.AttributeSet
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import com.common.anko.ImageView
import com.common.anko.dp
import com.sharker.R
import com.sharker.util.ContextExt.statusBarHeight
import splitties.dimensions.dp
import splitties.views.padding


class TitleBar @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : FrameLayout(context, attrs, defStyleAttr) {
    private var ibNavigation: ImageView? = null
    private var tvTitle: TextView? = null
    private val textColor: Int

    fun create(context: Context): TitleBar {
        return TitleBar(context)
    }

    init {
        val ta = context.obtainStyledAttributes(attrs, R.styleable.TitleBar)
        val navIcon = ta.getDrawable(R.styleable.TitleBar_navigationIcon)
        val title = ta.getText(R.styleable.TitleBar_title)
        textColor = ta.getColor(R.styleable.TitleBar_titleColor, Color.BLACK)
        ta.recycle()
        setPadding(14.dp, context.statusBarHeight(), 14.dp, 0)
        if (background == null) {
            setBackgroundColor(Color.WHITE)
        }
        setTitle(title)
        setNavigationIcon(navIcon)
    }

    /**
     * 设置nav图片的点击回调
     */
    fun setNavigationOnClickListener(block: (View) -> Unit) {
        ibNavigation?.setOnClickListener(block)
    }

    /**
     * 设置nav图片
     */
    fun setNavigationIcon(drawable: Drawable?) {
        drawable?.let {
            if (ibNavigation == null) {
                ibNavigation = ImageView {
                    layoutParams = LayoutParams(30.dp, 30.dp, Gravity.START).apply {
                        topMargin = 12.dp
                        bottomMargin = 12.dp
                    }
                    padding = dp(7)
                }
            }
            ibNavigation?.setImageDrawable(it)
        }
    }

    /**
     * 设置主标题
     */
    fun setTitle(title: CharSequence?) {
        title?.let {
            tvTitle ?: TextView(context).apply {
                setTextColor(textColor)
                textSize = 18F
                gravity = Gravity.CENTER
                maxWidth = 180.dp
                ellipsize = TextUtils.TruncateAt.END
                maxLines = 1
                typeface = Typeface.DEFAULT_BOLD
                tvTitle = this
                val param = LayoutParams(WRAP_CONTENT, 54.dp, Gravity.CENTER)
                addView(tvTitle, param)
                tvTitle = this
            }
            tvTitle?.text = title
        }
    }
}