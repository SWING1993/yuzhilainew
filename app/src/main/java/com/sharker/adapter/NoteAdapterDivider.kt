package com.sharker.adapter

import android.graphics.*
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ItemDecoration
import com.common.anko.dp

/**
 * 定制适配笔记详情的分割线
 */
class NoteAdapterDivider : ItemDecoration() {
    private val mPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
    }
    private val mPath = Path()

    override fun onDraw(c: Canvas, parent: RecyclerView, state: RecyclerView.State) {
        super.onDraw(c, parent, state)
        for (index in 0 until parent.childCount) {
            val child = parent.getChildAt(index)
            when (parent.getChildAdapterPosition(child)) {
                1 -> {
                    mPath.reset()
                    mPath.addRoundRect(
                        RectF(
                            child.left.toFloat(),
                            child.top.toFloat() - 5.dp,
                            child.right.toFloat(),
                            child.top.toFloat()
                        ),
                        floatArrayOf(4F.dp, 4F.dp, 4F.dp, 4F.dp, 0F, 0F, 0F, 0F),
                        Path.Direction.CW
                    )
                    c.drawPath(mPath, mPaint)
                }
                parent.adapter?.itemCount?.dec() -> {
                    mPath.reset()
                    mPath.addRoundRect(
                        RectF(
                            child.left.toFloat(),
                            child.bottom.toFloat(),
                            child.right.toFloat(),
                            child.bottom.toFloat() + 15.dp
                        ),
                        floatArrayOf(0F, 0F, 0F, 0F, 4F.dp, 4F.dp, 4F.dp, 4F.dp),
                        Path.Direction.CW
                    )
                    c.drawPath(mPath, mPaint)
                }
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
        when (parent.getChildAdapterPosition(view)) {
            1 -> {
                outRect.set(0, 15.dp, 0, 0)
            }
            parent.adapter?.itemCount?.dec() -> {
                outRect.set(0, 0, 0, 15.dp)
            }
        }
    }
}