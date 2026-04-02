package com.common.banner.indicator

import android.view.View
import com.common.banner.config.IndicatorConfig
import com.common.banner.listener.OnPageChangeListener

interface Indicator : OnPageChangeListener {
    fun getIndicatorView(): View
    fun getIndicatorConfig(): IndicatorConfig
    fun onPageChanged(count: Int, currentPosition: Int)
}