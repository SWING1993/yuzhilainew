package com.sharker.view

import android.content.Context
import android.graphics.Color
import android.graphics.Rect
import com.common.anko.dp
import net.lucode.hackware.magicindicator.buildins.ArgbEvaluatorHolder
import net.lucode.hackware.magicindicator.buildins.commonnavigator.titles.ColorTransitionPagerTitleView

/**
 * 带颜色渐变和缩放的指示器标题
 * 博客: http://hackware.lucode.net
 * Created by hackware on 2016/6/26.
 */
class TabTransitionPagerTitleView(context: Context) : ColorTransitionPagerTitleView(context) {
    private val mSelectColor = Color.parseColor("#FFF1D9")
    private val mUnselectColor = Color.parseColor("#F5F5F5")

    override fun onEnter(index: Int, totalCount: Int, enterPercent: Float, leftToRight: Boolean) {
        super.onEnter(index, totalCount, enterPercent, leftToRight)
        val color = ArgbEvaluatorHolder.eval(enterPercent, mUnselectColor, mSelectColor)
        setBackgroundColor(color)
    }

    override fun onLeave(index: Int, totalCount: Int, leavePercent: Float, leftToRight: Boolean) {
        super.onLeave(index, totalCount, leavePercent, leftToRight) // 实现颜色渐变
        val color = ArgbEvaluatorHolder.eval(leavePercent, mSelectColor, mUnselectColor)
        setBackgroundColor(color)
    }
}