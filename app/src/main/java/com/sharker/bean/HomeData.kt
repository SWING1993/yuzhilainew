package com.sharker.bean

import android.content.Context
import androidx.annotation.IntDef
import androidx.room.PrimaryKey
import com.sharker.ui.LiveTopicActivity
import com.sharker.ui.lesson.activity.VideoCourseActivity
import com.sharker.ui.main.H5Activity
import splitties.intents.start
import timber.log.Timber

/**
 * @description: 首页数据
 * @author:  79120
 * @date :   2020/9/2 16:07
 */
data class HomeData(
    @PrimaryKey(autoGenerate = false)
    var id: Int,
    var freeAlbumCover: String?,
//    var advertisingList: List<Advertising>?,
    var bannerList: List<BannerData>?,
    var latestAlbumList: List<AlbumData>?,
    var shortVideoList: List<ShortCourseData>?,
//    var liveColumnList: List<LiveColumnData>?,
    var caseList: List<ConsultCaseData>?,
    var counselorList: List<Consultant>?,
//    var trainingList: List<TrainCourse>?
    var courseBadgeVersion: String?,
    //custom
    var homeShows: List<HomeShow>?
) {
    fun setupCustom(shows: List<HomeShow>?) {
        this.homeShows = shows
    }
}

/**
 * 首页banner信息
 */
class BannerData(
    var bannerImg: String?,
    var bannerRedirect: Redirect? = null
)

/**
 * 广告信息
 */
//class Advertising(
//    var advertisingImg: String?,
//    var advertisingRedirect: Redirect? = null
//)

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

const val REDIRECT_ALBUM = 1
const val REDIRECT_URL = 2
const val REDIRECT_LIVE = 3
const val REDIRECT_TOPIC = 4

@IntDef(
    REDIRECT_ALBUM,
    REDIRECT_URL,
    REDIRECT_LIVE,
    REDIRECT_TOPIC
)
@Retention(AnnotationRetention.SOURCE)
annotation class RedirectType