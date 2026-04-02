package com.sharker.widget


import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ItemDecoration
import com.common.anko.px

class RecyclerLinearDivider @JvmOverloads constructor(
    private val space: Int = 1.px,
    color: Int = Color.parseColor("#ECECEC"),
) : ItemDecoration() {
    private val mPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.style = Paint.Style.FILL
        this.color = color
    }

    override fun onDrawOver(c: Canvas, parent: RecyclerView, state: RecyclerView.State) {
        super.onDrawOver(c, parent, state)
        val manager = parent.layoutManager ?: return
        if (manager !is LinearLayoutManager) return
        for (index in 1 until parent.childCount) {
            val child = parent.getChildAt(index)
            when (manager.orientation) {
                RecyclerView.HORIZONTAL ->
                    c.drawRect(
                        child.left.toFloat() - space,
                        parent.paddingTop.toFloat(),
                        child.left.toFloat(),
                        parent.height.toFloat() - parent.paddingBottom,
                        mPaint
                    )
                RecyclerView.VERTICAL ->
                    c.drawRect(
                        parent.paddingStart.toFloat(),
                        child.top.toFloat() - space,
                        parent.width.toFloat() - parent.paddingEnd,
                        child.top.toFloat(),
                        mPaint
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
        val manager = parent.layoutManager ?: return
        if (manager !is LinearLayoutManager) return
        when (parent.getChildAdapterPosition(view)) {
            0 -> outRect.set(0, 0, 0, 0)
            else -> when (manager.orientation) {
                RecyclerView.HORIZONTAL ->
                    outRect.set(space, 0, 0, 0)
                RecyclerView.VERTICAL ->
                    outRect.set(0, space, 0, 0)
            }
        }
    }
}