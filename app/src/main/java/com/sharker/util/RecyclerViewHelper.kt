package com.sharker.util

import androidx.recyclerview.widget.RecyclerView
import com.sharker.util.ContextExt.width
import net.lucode.hackware.magicindicator.MagicIndicator

/**
 * @description:
 * @author:  79120
 * @date :   2022/8/26 11:09
 */
object RecyclerViewHelper {
    @JvmStatic
    fun MagicIndicator.bind(recyclerView: RecyclerView) {

        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            /**
             * 滑块滑动的百分比
             */
            private var positionOffset: Float = 0F

            /**
             * rv累计的偏移值
             */
            private var offset: Int = 0
            private val screenW = recyclerView.context.width()
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
//                val state = when (newState) {
//                    RecyclerView.SCROLL_STATE_IDLE -> ViewPager.SCROLL_STATE_IDLE
//                    RecyclerView.SCROLL_STATE_DRAGGING -> ViewPager.SCROLL_STATE_DRAGGING
//                    RecyclerView.SCROLL_STATE_SETTLING -> ViewPager.SCROLL_STATE_SETTLING
//                }
                this@bind.onPageScrollStateChanged(newState)
                if (newState == RecyclerView.SCROLL_STATE_IDLE && positionOffset == 0F) {
                    val position = offset / screenW
                    this@bind.onPageSelected(position)
                    this@bind.onPageScrolled(position, 0F, 0)
                }
            }

            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                offset += dx
                val mOffset = offset % screenW
                val position = offset / screenW
                positionOffset = mOffset / screenW.toFloat()
                // 滑动的偏移值
                val positionOffsetPixels = if (mOffset == screenW) 0 else mOffset
                this@bind.onPageScrolled(position, positionOffset, positionOffsetPixels)
            }
        })
    }
}