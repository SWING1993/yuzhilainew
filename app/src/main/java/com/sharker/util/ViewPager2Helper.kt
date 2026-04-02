package com.sharker.util

import androidx.viewpager2.widget.ViewPager2
import net.lucode.hackware.magicindicator.MagicIndicator

/**
 * @description:
 * @author:  79120
 * @date :   2022/5/7 10:55
 */
object ViewPager2Helper {
    @JvmStatic
    fun MagicIndicator.bind(viewPager: ViewPager2) {
        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
                this@bind.onPageScrolled(position, positionOffset, positionOffsetPixels)
            }

            override fun onPageSelected(position: Int) {
                this@bind.onPageSelected(position)
            }

            override fun onPageScrollStateChanged(state: Int) {
                this@bind.onPageScrollStateChanged(state)
            }
        })
    }
}