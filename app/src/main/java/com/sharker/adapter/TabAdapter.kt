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

class TabAdapter(
    var tabTitles: List<String>? = emptyList(),
    private val event: ((Int) -> Unit)? = null
) : CommonNavigatorAdapter() {

    override fun getCount(): Int {
        return tabTitles?.size ?: 0
    }

    override fun getTitleView(context: Context, index: Int): IPagerTitleView {
        return ColorTransitionPagerTitleView(context).apply {
            normalColor = ContextCompat.getColor(context, R.color.color909090)
            selectedColor = ContextCompat.getColor(context, R.color.main_color)
            text = tabTitles?.get(index)
            textSize = 14F
            onClick = { event?.invoke(index) }
        }
    }

    override fun getIndicator(context: Context): IPagerIndicator {
        val indicator = LinePagerIndicator(context)
        indicator.mode = LinePagerIndicator.MODE_WRAP_CONTENT
        indicator.lineHeight = 2F.dp
        indicator.roundRadius = 3F.dp
        indicator.xOffset = 8F.dp
        indicator.yOffset = 3F.dp
        indicator.startInterpolator = AccelerateInterpolator()
        indicator.endInterpolator = DecelerateInterpolator(1.6f)
        indicator.setColors(ContextCompat.getColor(context, R.color.main_color))
        return indicator
    }
}
