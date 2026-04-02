package com.sharker.adapter

import androidx.recyclerview.widget.RecyclerView

fun interface OnRecyclerViewScrolledListener {
    fun onScrolled(rv: RecyclerView?, position: Int, offset: Int)
}