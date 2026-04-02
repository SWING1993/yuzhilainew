package com.sharker.ui.user.fragment

import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout.SHOW_DIVIDER_MIDDLE
import com.common.anko.*
import com.sharker.R
import com.sharker.util.ContextExt.drawable

/**
 * @description:
 * @author:  79120
 * @date :   2021/12/28 9:43
 */
interface IStoreTableTitle {

    //表格标题的滑动监听，由表格内容来响应滑动
    fun getContentScrollX(position: Int, offset: Int): Pair<Int, Int> {
        return if (position < 2) {
            position to offset
        } else if (position == 2) {
            if (offset > 90.dp) {
                2 to (offset - 90.dp)
            } else {
                3 to offset
            }
        } else if (position < 8) {
            (position + 1) to offset
        } else if (position == 8) {
            if (offset > 90.dp) {
                9 to (offset - 90.dp)
            } else {
                10 to offset
            }
        } else if (position == 9) {
            if (offset > 180.dp) {
                11 to (offset - 180.dp)
            } else if (offset > 90.dp) {
                12 to (offset - 90.dp)
            } else {
                13 to offset
            }
        } else if (position == 10) {
            if (offset > 90.dp) {
                14 to (offset - 90.dp)
            } else {
                15 to offset
            }
        } else {
            (position + 5) to offset
        }
    }

    //表格内容的滑动监听，由表格标题来响应滑动
    fun getTitleScrollX(position: Int, offset: Int): Pair<Int, Int> {
        return when {
            position > 14 -> position - 4
            position > 12 -> position - 3
            position == 12 -> position - 2
            position > 9 -> position - 1
            position > 2 -> position
            else -> position + 1
        } to when (position) {
            2, 9, 12, 14 -> offset + 90.dp
            11 -> offset + 180.dp
            else -> offset
        }
    }
}