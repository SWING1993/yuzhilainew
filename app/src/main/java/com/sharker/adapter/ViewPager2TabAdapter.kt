package com.sharker.adapter

import android.content.Context
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import androidx.core.content.ContextCompat
import com.common.anko.dp
import com.common.anko.onClick
import com.sharker.R
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.CommonNavigatorAdapter
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerIndicator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerTitleView
import net.lucode.hackware.magicindicator.buildins.commonnavigator.indicators.LinePagerIndicator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.titles.ColorTransitionPagerTitleView
import splitties.dimensions.dp

/**
 * @description:
 * @author:  79120
 * @date :   2022/5/20 16:43
 */
class ViewPager2TabAdapter(var tabs: List<String>?, private val event: (Int) -> Unit) :
    CommonNavigatorAdapter() {

    override fun getCount(): Int {
        return tabs?.size ?: 0
    }

    override fun getTitleView(context: Context, index: Int): IPagerTitleView {
        return ColorTransitionPagerTitleView(context).apply {
            normalColor = ContextCompat.getColor(context, R.color.mine_shaft)
            selectedColor = ContextCompat.getColor(context, R.color.main_color)
            text = tabs?.get(index)
            textSize = 15F
            onClick = { event.invoke(index) }
        }
    }

    override fun getIndicator(context: Context): IPagerIndicator {
        val indicator = LinePagerIndicator(context)
        indicator.mode = LinePagerIndicator.MODE_EXACTLY
        indicator.roundRadius = 3F.dp
        indicator.lineWidth=context.dp(20F)
        indicator.startInterpolator = AccelerateInterpolator()
        indicator.endInterpolator = DecelerateInterpolator(1.6f)
        indicator.setColors(ContextCompat.getColor(context, R.color.main_color))
        return indicator
    }
}