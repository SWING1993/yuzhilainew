package com.sharker.adapter

import androidx.recyclerview.widget.DiffUtil
import java.util.*

/**
 * @description:
 * @author:  79120
 * @date :   2022/5/6 16:27
 */
class StringArrayDifferCallback : DiffUtil.ItemCallback<List<String>>() {

    override fun areItemsTheSame(oldItem: List<String>, newItem: List<String>): Boolean {
        return oldItem.toTypedArray().contentEquals(newItem.toTypedArray())
    }

    override fun areContentsTheSame(oldItem:List<String>, newItem:List<String>): Boolean {
        return true
    }
}