package com.sharker.util

import android.view.View
import androidx.recyclerview.widget.LinearSnapHelper
import androidx.recyclerview.widget.OrientationHelper
import androidx.recyclerview.widget.RecyclerView
import kotlin.math.abs

class LeftSnapHelper : LinearSnapHelper() {
    /**
     * 水平方向的度量
     */
    private var mHorizontalHelper: OrientationHelper? = null

    private fun getHorizontalHelper(layoutManager: RecyclerView.LayoutManager): OrientationHelper {
        if (mHorizontalHelper == null) {
            mHorizontalHelper = OrientationHelper.createHorizontalHelper(layoutManager)
        }
        return mHorizontalHelper!!
    }

    /**
     * 计算出View对齐到指定位置，所需的x、y轴上的偏移量。
     */
    override fun calculateDistanceToFinalSnap(
        layoutManager: RecyclerView.LayoutManager,
        targetView: View
    ): IntArray {
        // 水平方向滑动时计算x方向，否则偏移为0
        val outX = if (layoutManager.canScrollHorizontally()) {
            distanceToStart(layoutManager, targetView, getHorizontalHelper(layoutManager))
        } else {
            0
        }
        // 垂直方向禁止滑动
        return intArrayOf(outX, 0)
    }

    private fun distanceToStart(
        layoutManager: RecyclerView.LayoutManager,
        targetView: View,
        helper: OrientationHelper
    ): Int {
        // RecyclerView的边界x值,也就是左侧Padding值
        val start: Int = if (layoutManager.clipToPadding) {
            helper.startAfterPadding
        } else {
            0
        }
        return helper.getDecoratedStart(targetView) - start
    }

    /**
     * 查找需要对齐的View（只能左右滑动）
     */
    override fun findSnapView(layoutManager: RecyclerView.LayoutManager): View? {
        return findStartView(layoutManager, getHorizontalHelper(layoutManager))
    }

    private fun findStartView(
        layoutManager: RecyclerView.LayoutManager,
        helper: OrientationHelper
    ): View? {
        val childCount = layoutManager.childCount
        if (childCount == 0) {
            return null
        }
        var closestChild: View? = null
        val start: Int = if (layoutManager.clipToPadding) {
            helper.startAfterPadding
        } else {
            0
        }
        var absClosest = Int.MAX_VALUE
        for (i in 0 until childCount) {
            val child = layoutManager.getChildAt(i)
            // ItemView 的左侧坐标
            val childStart = helper.getDecoratedStart(child)
            // 计算此ItemView 与 RecyclerView左侧的距离
            val absDistance = abs(childStart - start)

            // 找到那个最靠近左侧的ItemView然后返回
            if (absDistance < absClosest) {
                absClosest = absDistance
                closestChild = child
            }
        }
        return closestChild
    }

    /**
     * 找到需要对齐的View的position，主要用于fling 操作
     */
    override fun findTargetSnapPosition(
        layoutManager: RecyclerView.LayoutManager,
        velocityX: Int,
        velocityY: Int
    ): Int {
        // 左对齐和居中对齐一样，无需自定义处理
        return super.findTargetSnapPosition(layoutManager, velocityX, velocityY)
    }
}