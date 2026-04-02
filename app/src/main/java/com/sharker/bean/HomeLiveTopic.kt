package com.sharker.bean

import androidx.recyclerview.widget.DiffUtil

/**
 * @description:
 * @author:  79120
 * @date :   2023/2/15 9:35
 */
class HomeLiveTopic(
    //直播专栏ID,
    var columnId: Int,

    //直播标题,
    var title: String,

    //直播简介,
    var about: String,
    // 直播人员,
    var owner: String,

    //封面图,
    var cover: String,

    // 标签,
    var tag: List<String>,

    //课程总数,
    var liveTotalCount: Int,

    //已学习数,
    var liveFinishCount: Int,

    // 专栏状态,
    var columnStatus: Int,

    //购买状态,
    var purchaseStatus: Int,

    //    开播时间,
    var columnStartTime: String
) {
    companion object {
        const val DifferTitle = 1
        const val DifferCover = 2
        const val DifferSubtitle = 3
        const val DifferLiveStatus = 4
        const val DifferTags = 5
        const val DifferAuthor = 6
        val differ = object : DiffUtil.ItemCallback<HomeLiveTopic>() {
            override fun areItemsTheSame(oldItem: HomeLiveTopic, newItem: HomeLiveTopic): Boolean {
                return oldItem.columnId == newItem.columnId
            }

            override fun areContentsTheSame(oldItem: HomeLiveTopic, newItem: HomeLiveTopic): Boolean {
                return oldItem.title == newItem.title
                        && oldItem.cover == newItem.cover
                        && oldItem.about == newItem.about
                        && oldItem.owner == newItem.owner
                        && oldItem.columnStatus == newItem.columnStatus
                        && oldItem.liveTotalCount == newItem.liveTotalCount
                        && oldItem.liveFinishCount == newItem.liveFinishCount
                        && oldItem.purchaseStatus == newItem.purchaseStatus
                        && oldItem.columnStartTime == newItem.columnStartTime
                        && (oldItem.tag.size == newItem.tag.size && oldItem.tag.containsAll(newItem.tag))
            }

            override fun getChangePayload(oldItem: HomeLiveTopic, newItem: HomeLiveTopic): Any? {
                val differs = mutableListOf<Int>()
                if (oldItem.title != newItem.title || oldItem.columnStartTime != newItem.columnStartTime) {
                    differs.add(DifferTitle)
                }
                if (oldItem.about != newItem.about || oldItem.liveTotalCount != newItem.liveTotalCount || oldItem.liveFinishCount != newItem.liveFinishCount) {
                    differs.add(DifferSubtitle)
                }
                if (oldItem.owner != newItem.owner) {
                    differs.add(DifferAuthor)
                }
                if (oldItem.cover != newItem.cover) {
                    differs.add(DifferCover)
                }
                if (oldItem.columnStatus != newItem.columnStatus || oldItem.purchaseStatus != newItem.purchaseStatus) {
                    differs.add(DifferLiveStatus)
                }
                if (oldItem.tag.size != newItem.tag.size || !oldItem.tag.containsAll(newItem.tag)) {
                    differs.add(DifferTags)
                }
                return if (differs.isEmpty()) {
                    super.getChangePayload(oldItem, newItem)
                } else differs
            }
        }
    }
}