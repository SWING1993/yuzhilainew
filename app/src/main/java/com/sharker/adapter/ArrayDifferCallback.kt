package com.sharker.adapter

import androidx.recyclerview.widget.DiffUtil

/**
 * @description:
 * @author:  79120
 * @date :   2021/12/23 14:04
 */
class ArrayDifferCallback : DiffUtil.ItemCallback<Array<String>>()  {
    override fun areItemsTheSame(oldItem: Array<String>, newItem: Array<String>): Boolean {
        return oldItem.contentEquals(newItem)
    }

    override fun areContentsTheSame(oldItem: Array<String>, newItem: Array<String>): Boolean {
        return false
    }

}