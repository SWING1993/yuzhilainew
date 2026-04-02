package com.sharker.view

import android.content.Context
import android.graphics.Color
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.text.style.TypefaceSpan
import android.util.AttributeSet
import android.widget.FrameLayout
import com.common.anko.*
import com.sharker.R

/**
 * @description:
 * @author:  79120
 * @date :   2022/4/21 16:42
 */
class HomePageView @JvmOverloads constructor(
    context: Context,
    attr: AttributeSet? = null,
    def: Int = 0
) : FrameLayout(context, attr, def) {

    init {
        background_res = android.R.color.white
        setPadding(15.dp, 18.dp, 15.dp, 15.dp)
    }

    fun addHeader(title: String, mark: String?, res: Int?, event: (() -> Unit)? = null) {
        TextView {
            textSize = 20F
            compoundDrawablePadding = 8.dp
            layoutParams = LayoutParams(wrap_content, wrap_content)
            res?.let { drawable_start = it }
            if (mark != null) {
                val midSize = title.length
                text = SpannableString(title.plus(mark)).apply {
                    setSpan(StyleSpan(bold), 0, midSize, span_format)
                    val foreSpan = ForegroundColorSpan(Color.parseColor("#333333"))
                    setSpan(foreSpan, 0, midSize, span_format)
                    val typefaceSpan = TypefaceSpan("serif")
                    setSpan(typefaceSpan, midSize.inc(), length, span_format)
                }
            } else {
                text = title
                textStyle = bold
                text_color_res = R.color.mine_shaft
            }
        }

        TextView {
            text = context.getString(R.string.look_more)
            textSize = 12F
            text_color_res = R.color.color666666
            compoundDrawablePadding = 5.dp
            drawable_end = R.mipmap.icon_right_arrow_gray
            layoutParams = LayoutParams(wrap_content, wrap_content).apply {
                gravity = gravity_center_vertical or gravity_right
            }
            visibility = event?.let { ev ->
                onClick = { ev() }
                visible
            } ?: gone
        }
    }
}