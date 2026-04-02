package com.sharker.util

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import com.sharker.R
import com.sharker.util.ContextExt.color
import java.math.BigDecimal

object NumberUtils {
    @JvmStatic
    fun isEven(num: Int) = num % 2 == 0

    /**
     * 手机格式
     */
    @JvmStatic
    fun isPhone(phone: String?): Boolean =
        phone?.matches(Regex("^(1)\\d{10}$")) ?: false

    /**
     * 将分为单位的转换为元 （除100）
     */
    @JvmStatic
    fun changeF2Y(amount: Long): String {
        return BigDecimal(amount).divide(BigDecimal(100), 2, BigDecimal.ROUND_HALF_UP).toString()
    }

    @JvmStatic
    fun format(context: Context, amount: Long): CharSequence {
        val total = String.format(context.getString(R.string.total_price), changeF2Y(amount))
        val span = SpannableString(total)
        span.setSpan(
            ForegroundColorSpan(Color.BLACK),
            0, 3, Spanned.SPAN_INCLUSIVE_EXCLUSIVE
        )
        span.setSpan(
            ForegroundColorSpan(context.color(R.color.main_color)),
            3, span.length, Spanned.SPAN_INCLUSIVE_EXCLUSIVE
        )
        span.setSpan(StyleSpan(Typeface.BOLD), 4, span.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        return span
    }

    /**
     * 方法描述 隐藏手机号中间位置字符，显示前三后三个字符
     */
    @JvmStatic
    fun hidePhoneNo(phoneNo: String): String {
        val length = phoneNo.length
        val beforeLength = 3
        val afterLength = 4
        //替换字符串，当前使用“*”
        val replaceSymbol = "*"
        val sb = StringBuffer()
        for (i in 0 until length) {
            if (i < beforeLength || i >= (length - afterLength)) {
                sb.append(phoneNo[i])
            } else {
                sb.append(replaceSymbol)
            }
        }
        return sb.toString()
    }
}