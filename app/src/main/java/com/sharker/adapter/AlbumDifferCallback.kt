package com.sharker.adapter

import androidx.recyclerview.widget.DiffUtil
import com.sharker.bean.AlbumData

class AlbumDifferCallback : DiffUtil.ItemCallback<AlbumData>() {
    override fun areItemsTheSame(oldItem: AlbumData, newItem: AlbumData): Boolean {
        return oldItem.albumId == newItem.albumId
    }

    override fun areContentsTheSame(oldItem: AlbumData, newItem: AlbumData): Boolean {
        return oldItem.accessPermission == newItem.accessPermission
    }
}