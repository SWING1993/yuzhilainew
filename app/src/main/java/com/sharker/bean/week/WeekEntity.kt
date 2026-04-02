package com.sharker.bean.week

import android.content.Context
import androidx.recyclerview.widget.DiffUtil
import com.sharker.bean.REDIRECT_ALBUM
import com.sharker.bean.REDIRECT_LIVE
import com.sharker.bean.REDIRECT_TOPIC
import com.sharker.bean.REDIRECT_URL
import com.sharker.bean.Redirect
import com.sharker.bean.RedirectType
import com.sharker.bean.lecture.LectureEntity
import com.sharker.ui.LiveTopicActivity
import com.sharker.ui.lesson.activity.VideoCourseActivity
import com.sharker.ui.main.H5Activity
import splitties.intents.start
import timber.log.Timber

data class WeekEntity(
    val pushIsOpen: Boolean,
    val weeklyLiveColumn: WeeklyLiveColumn,
    val  purchaseStatus:Int
)

data class WeeklyLiveColumn(
    val columnDescUrl: String,
    val columnId: Int,
    val columnSubtitle: String,
    val purchaseStatus: String,
    val columnTitle: String,
    val liveList: List<WeekLive>

)

data class WeekLive(
    val columnId: Int,
    val liveCoverImg2: String,
    val liveId: Int,
    val livePreviewUrl: String,
    val liveStartTime: String,
    val liveStatus: Int,
    val liveSubtitle: String,
    val liveTime: String,
    val liveTitle: String,
    var bannerRedirect: Redirect? = null
){
    companion object{
        val differ=object : DiffUtil.ItemCallback<WeekLive>() {
            override fun areItemsTheSame(oldItem: WeekLive, newItem: WeekLive): Boolean {
                return oldItem.columnId == newItem.columnId
            }

            override fun areContentsTheSame(oldItem: WeekLive, newItem: WeekLive): Boolean {
                return oldItem.liveCoverImg2 == newItem.liveCoverImg2
                        && oldItem.livePreviewUrl == newItem.livePreviewUrl
                        && oldItem.liveStartTime == newItem.liveStartTime
                        && oldItem.liveTime == newItem.liveTime
            }
        }
    }
}

/**
 * 图片点击信息
 */
class Redirect(
    var redirectId: String,
    @RedirectType
    var redirectType: Int
) {
    fun jump(context: Context?, liveEvent: ((Int) -> Unit)? = null) {
        try {
            when (redirectType) {
                REDIRECT_ALBUM ->//默认视频专辑（音频专辑不在更新）
                    VideoCourseActivity.launch(context, redirectId)
                REDIRECT_URL ->
                    H5Activity.launch(context, redirectId)
                REDIRECT_LIVE ->
                    liveEvent?.invoke(redirectId.toInt())
                REDIRECT_TOPIC ->
                    context?.start(LiveTopicActivity) { _, extrasSpec -> extrasSpec.topicColumnId = redirectId.toInt() }
            }
        } catch (e: Exception) {
            Timber.e(e)
        }
    }
}
