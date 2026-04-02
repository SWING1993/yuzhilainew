package com.sharker.view

import com.sharker.bean.College

/**
 * @description:
 * @author:  79120
 * @date :   2022/9/15 17:01
 */
interface OnTabChanged {
    fun onTabChange(@College tab: Int)

    fun setupCollege(setup: TabSetup?)

    interface TabSetup {
        fun setupTab(@College tab: Int)
        fun getCurrentTab(): Int
    }
}