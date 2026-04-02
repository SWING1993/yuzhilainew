package com.sharker.bean

import androidx.recyclerview.widget.DiffUtil

/**
 * @description:
 * @author:  79120
 * @date :   2022/9/16 9:35
 */
class HomeShow(
    val id: Int,
    val title: String,
    val subject: String,
    val subtitle: String,
    val image: String,
    val type: Int,//- 1：专辑 - 2：直播
    val redirect: Redirect,
    val startTime: String?,
    val status: Int,//- 0：下架中 - 1：上架中
    val createTime: String,
    // - 0：未上架，页面上不显示 其他同直播
    val metaStatus: Int,
) {
    companion object {
        val differ = object : DiffUtil.ItemCallback<HomeShow>() {
            override fun areItemsTheSame(oldItem: HomeShow, newItem: HomeShow): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: HomeShow, newItem: HomeShow): Boolean {
                return oldItem.title == newItem.title
                        && oldItem.subtitle == newItem.subtitle
                        && oldItem.subject == newItem.subject
                        && oldItem.image == newItem.image
                        && oldItem.metaStatus == newItem.metaStatus
            }
        }
    }
}

//下架
const val UNDER = 0

//上架
const val OVER = 1

//专辑
const val ALBUM = 1

//直播
const val LIVE = 2

//专辑预告
const val ALBUM_PREVIEW = 0

//专辑已上架
const val ALBUM_UPDATE = 10
