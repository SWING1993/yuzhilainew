package com.sharker.bean.course

import androidx.recyclerview.widget.DiffUtil

class Rank {
    var albumType = 0
    var staySeconds = 0
    var userAvatar: String? = null
    var userId: String? = null
    var userNickname: String? = null

    //当前排行（自定义）
    var userRank: Int = 0

    companion object {
        const val PAYLOAD = 0x005
        val differ = object : DiffUtil.ItemCallback<Rank>() {
            override fun areItemsTheSame(oldItem: Rank, newItem: Rank): Boolean {
                return oldItem.userId == newItem.userId
            }

            override fun areContentsTheSame(oldItem: Rank, newItem: Rank): Boolean {
                return oldItem.staySeconds == newItem.staySeconds
                        && oldItem.userRank == newItem.userRank
            }

            override fun getChangePayload(oldItem: Rank, newItem: Rank): Any {
                return PAYLOAD
            }
        }
    }
}