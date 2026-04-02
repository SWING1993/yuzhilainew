package com.sharker.bean

import android.content.Context
import android.content.res.Resources
import android.os.Parcelable
import androidx.annotation.IntDef
import androidx.recyclerview.widget.DiffUtil
import com.sharker.R
import com.sharker.app.Constant
import com.sharker.util.NumberUtils
import kotlinx.parcelize.Parcelize

/**
 * @description: 专辑数据
 * @author:  79120
 * @date :   2020/9/2 16:13
 */
class AlbumData(
    var purchaseStatus: Boolean = false,
    var albumPrice: Int = 0,
    var accessPermission: Boolean = false,
    var albumCover: String?,
    var albumId: String,
    var albumMediaCover: String?,
    var albumMediaType: Int = 0,
    var albumSubtitle: String,
    var albumTitle: String,
    var albumCreateTime:String,

    @College
    var albumType: Int = 0,
    var albumViews: Int = 0,
    var collectStatus: Boolean = false,
    var lecturerIntro: String,
    var lecturerName: String,
    var albumAudioImg: String?,
    var shareUrl: String,
    var lecturerCover: String,
    var albumDesc: List<ImageText> = emptyList(),
    var albumLabels: List<String> = emptyList(),
    var courseList: List<CourseData>,
    var exerciseList: List<Exercises> = emptyList(),
    var albumExerciseDesc: ExerciseDesc? = null,
    var albumGroupPrice: Int = 0,
    var albumGroupMemberLimit: Int = 0,
    val purchaseUrl: String? = null
) {

    /**
     * 返回学院
     */
    fun requireCollege(ctx: Context) =
        when (albumType) {
            COLLEGE_SKILL -> ctx.getString(R.string.skill_college)
            COLLEGE_MANAGEMENT -> ctx.getString(R.string.manage_college)
            COLLEGE_MARKETING -> ctx.getString(R.string.market_college)
            COLLEGE_DATA -> ctx.getString(R.string.data_college)
            COLLEGE_MIDDLE -> ctx.getString(R.string.middle_college)
            else -> ctx.getString(R.string.free_area)
        }

    /**
     * 生成购买年卡的入口text
     */
    fun createOpenEntry(resource: Resources, userData: UserData?): String? {
        return when (albumType) {
            COLLEGE_MIDDLE ->
                if (userData?.vipInfo?.middleVip == true) null else resource.getString(R.string.join_middle)
            //不再显示技能年卡
//            COLLEGE_SKILL ->
//                if ((userData?.vipInfo?.sVip == true && !userData.isNewUser) || purchaseStatus) {
//                    null
//                } else if (userData?.vipInfo?.skillVip == true) {
//                    resource.getString(R.string.upgrade_ssvip)
//                } else {
//                    resource.getString(R.string.join_skill)
//                }
            else -> {
                val access =
                    (userData?.vipInfo?.sVip == true && !userData.isNewUser) || purchaseStatus
                if (access || albumPrice == 0) null else resource.getString(R.string.join_super)
            }
        }
    }

    /**
     * 生成购买课程的入口text
     */
    fun createBuyEntry(resource: Resources, userData: UserData?): String? {
        val isHideBuyEntry = albumType == COLLEGE_MIDDLE
                || (userData?.vipInfo?.sVip == true && !userData.isNewUser)
                || albumPrice == 0
                || purchaseStatus
        return if (isHideBuyEntry) null else String.format(
            resource.getString(R.string.course_pay),
            NumberUtils.changeF2Y(albumPrice.toLong())
        )
    }

    /**
     * 返回学院
     */
    fun accessCardPrice(): String? =
        when (albumType) {
            COLLEGE_SKILL -> Constant.SKILL_PRICE
            COLLEGE_MANAGEMENT -> Constant.MANAGE_PRICE
            COLLEGE_MARKETING -> Constant.MARKET_PRICE
            COLLEGE_DATA -> Constant._58_PRICE
            else -> null
        }

    /**
     * 返回当前下标下的label
     */
    fun accessLabel(index: Int) =
        albumLabels.takeIf { it.size > index }?.get(index)

    /**
     * 获取播放格式是否是音频与视频都有
     */
    fun isMixed(): Boolean {
        return albumMediaType == 0
    }

}

/**
 * 课程数据
 */
class CourseData(
    var courseId: String,
    var coursePlayProgress: Float = 0f,
    var courseStatus: Int = 0,
    var courseSubtitle: String,
    var courseTitle: String,
    var vodPlayInfo: VodPlayInfo,
    var coursePpt: MutableList<String>? = null
) {
    companion object {
        val differ = object : DiffUtil.ItemCallback<CourseData>() {
            override fun areItemsTheSame(oldItem: CourseData, newItem: CourseData): Boolean {
                return oldItem.courseId == newItem.courseId
            }

            override fun areContentsTheSame(oldItem: CourseData, newItem: CourseData): Boolean {
                return oldItem.coursePlayProgress == newItem.coursePlayProgress
            }
        }
    }
}

/**
 * 播放信息
 */
@Parcelize
class VodPlayInfo(
    var duration: Float = 0F,

    /**
     * FD流畅
     */
    var fdPlayUrl: String? = null,

    /**
     * HD超清
     */
    var hdPlayUrl: String? = null,

    /**
     * HQ高音质--如果是音频，此字段必定有值
     */
    var hqPlayUrl: String? = null,

    /**
     * LD标清
     */
    var ldPlayUrl: String? = null,

    /**
     * must be "video" or "audio"
     */
    var mediaType: String? = null,

    /**
     * OD原画
     */
    var odPlayUrl: String? = null,

    /**
     * SD高清--如果是视频，此字段必定有值
     */
    var sdPlayUrl: String? = null
) : Parcelable

/**
 * 练习题简介
 */
class ExerciseDesc {
    var text: String? = null
    var imgUrl: String? = null
    var imgWidth = 0
    var imgHeight = 0
}

/**
 * 练习题
 */
@Parcelize
class Exercises(
    var exerciseTopic: String? = null,
    var exerciseType: Int = 0,
    var exerciseOptions: List<ExerciseOptions>? = null
) : Parcelable

/**
 * 练习题题目选项
 */
@Parcelize
class ExerciseOptions(
    /**
     * 是否选中（客户端自定义）
     */
    var checked: Boolean = false,
    var isRight: Boolean = false,
    var index: String? = null,
    var value: String? = null
) : Parcelable

const val COLLEGE_SKILL = 1
const val COLLEGE_MANAGEMENT = 2
const val COLLEGE_MARKETING = 3
const val COLLEGE_DATA = 4
const val COLLEGE_FREE = 5
const val COLLEGE_MIDDLE = 6
//自定义
const val PAGE_LIVE = 7

@IntDef(
    COLLEGE_SKILL,
    COLLEGE_MANAGEMENT,
    COLLEGE_MARKETING,
    COLLEGE_DATA,
    COLLEGE_FREE,
    COLLEGE_MIDDLE
)
@Retention(AnnotationRetention.SOURCE)
annotation class College