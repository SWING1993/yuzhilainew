package com.sharker.adapter

import androidx.recyclerview.widget.DiffUtil
import com.sharker.bean.LiveColumnData

class LiveColumnDifferCallback : DiffUtil.ItemCallback<LiveColumnData>() {
    override fun areItemsTheSame(oldItem: LiveColumnData, newItem: LiveColumnData): Boolean {
        return oldItem.columnId == newItem.columnId
    }

    override fun areContentsTheSame(oldItem: LiveColumnData, newItem: LiveColumnData): Boolean {
        return oldItem.purchaseStatus == newItem.purchaseStatus
                && oldItem.columnStatus == newItem.columnStatus
    }
}