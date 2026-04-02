package com.sharker.adapter

import androidx.recyclerview.widget.DiffUtil

class StringDifferCallback : DiffUtil.ItemCallback<String>() {

    override fun areItemsTheSame(oldItem: String, newItem: String): Boolean {
        return oldItem == newItem
    }

    override fun areContentsTheSame(oldItem:String, newItem:String): Boolean {
        return true
    }
}