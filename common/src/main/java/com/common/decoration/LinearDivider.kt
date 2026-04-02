package com.common.decoration

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/**
 * @description:
 * @author:  79120
 * @date :   2023/1/30 12:32
 */
class LinearDivider(
    var space: Int = 1,
    color: Int? = null
) : RecyclerView.ItemDecoration() {
    private var mPaint: Paint? = null

    init {
        if (color != null) {
            mPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            mPaint?.style = Paint.Style.FILL
            mPaint?.color = color
        }
    }

    override fun onDrawOver(c: Canvas, parent: RecyclerView, state: RecyclerView.State) {
        super.onDrawOver(c, parent, state)
        mPaint ?: return
        val layoutManager = parent.layoutManager
        if (layoutManager !is LinearLayoutManager) return
        val orientation = layoutManager.orientation
        for (index in 1 until parent.childCount) {
            val child = parent.getChildAt(index)
            if (orientation == LinearLayoutManager.VERTICAL) {
                c.drawRect(
                    child.left.toFloat(),
                    child.top.toFloat() - space,
                    child.right.toFloat(),
                    child.top.toFloat(),
                    mPaint!!
                )
            } else {
                c.drawRect(
                    child.left.toFloat() - space,
                    child.top.toFloat(),
                    child.left.toFloat(),
                    child.bottom.toFloat(),
                    mPaint!!
                )
            }
        }
    }

    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State,
    ) {
        super.getItemOffsets(outRect, view, parent, state)
        val layoutManager = parent.layoutManager
        if (layoutManager !is LinearLayoutManager) return
        val orientation = layoutManager.orientation
        when (parent.getChildAdapterPosition(view)) {
            0 -> outRect.set(0, 0, 0, 0)
            else -> if (orientation == LinearLayoutManager.VERTICAL)
                outRect.set(0, space, 0, 0)
            else outRect.set(space, 0, 0, 0)
        }
    }
}