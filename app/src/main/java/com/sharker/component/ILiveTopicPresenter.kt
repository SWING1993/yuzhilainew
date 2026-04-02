package com.sharker.component

import androidx.viewpager2.adapter.FragmentStateAdapter

/**
 * @description:
 * @author:  79120
 * @date :   2023/2/8 17:45
 */
interface ILiveTopicPresenter {
    fun onBackPressed()
    fun generateFragmentAdapter():FragmentStateAdapter
    fun pay(way:String)
    fun share()
    fun zeroDollarsPay()
}