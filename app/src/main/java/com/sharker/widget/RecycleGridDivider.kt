package com.sharker.widget

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

/**
 * Created by dzh on 02.22.022.
 * 网格布局分割线
 * 默认的，垂直方向 横纵1px 的分割线 颜色透明
 */
class RecycleGridDivider @JvmOverloads constructor(
    private val space: Int = 1
) : RecyclerView.ItemDecoration() {
    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {
        val manager = parent.layoutManager ?: return
        if (manager !is GridLayoutManager) return
        val span = manager.spanCount
        //为了Item大小均匀，将设定分割线平均分给左右两边Item各一半
        val offset = space / 2
        //得到View的位置
        val childPosition = parent.getChildAdapterPosition(view)
        val currentSpan = manager.spanSizeLookup.getSpanSize(childPosition)
        outRect.top = if (childPosition < span) 0 else space//第一排，顶部不画
        outRect.bottom = 0
        outRect.left = if (currentSpan < span) {
            //最左边的，左边不画
            if (childPosition % span == 0) 0 else offset
        } else 0
        outRect.right = if (currentSpan < span) {
            //最右边，右边不画
            if (childPosition % span == span - 1) 0 else offset
        } else 0
    }
}