package com.sharker.bean

import android.content.Context
import android.os.Parcelable
import androidx.annotation.IntDef
import com.sharker.bean.live.Ppt
import com.sharker.ui.live.action.LiveBrowseActivity
import com.sharker.ui.main.H5Activity
import kotlinx.parcelize.Parcelize
import java.util.*

/**
 * @description: 直播专栏
 * @author:  79120
 * @date :   2020/9/2 16:52
 */
class LiveColumnData {
    /**
     * columnId<0  是单课专栏，columnId>0是多课专栏
     */
    var columnId = 0
    var columnStartTime: String? = null
    var columnSubtitle: String? = null

    /** 0-未购买 1-已购买 -1-拼团中*/
    var purchaseStatus: Int = 0
    var topicColumn: Boolean? = false
    var columnStatus = OFF_SHELF
    var columnCoverImg: String? = null
    var columnBgImg: String? = null
    var columnGroupPrice = 0
    var columnPrice = 0
    var columnPurchaseNum = 0
    var columnTitle: String? = null
    var columnDescUrl: String? = null
    var liveEndUrl: String? = null

    var columnEndUrl: String? = null
    var purchaseGroupId: String? = null
    var liveList: MutableList<LiveItem>? = null
    var columnDesc: MutableList<ImageText>? = null

    fun purchased(): Boolean {
        return purchaseStatus == PURCHASED
    }

    fun jump(context: Context) {
        if (columnId < 0) { //单课
            if ((columnStatus == AVAILABLE_PLAYBACK || columnStatus == LIVING)
                && (columnPrice == 0 || purchased())
            ) { //可会看 | 直播中 && 免费 | 已购
                LiveBrowseActivity.launch(context, liveList?.getOrNull(0)?.liveId)
            } else {
                if (columnStatus== LIVE_OVER){
                    H5Activity.launch(context, columnEndUrl)
                }else{
                    H5Activity.launch(context, columnDescUrl)
                }
            }
        } else if (columnId > 0) { //是专栏
            if (columnStatus == LIVING && (purchased() || columnPrice == 0)) {
                val liveId = liveList?.first { it.liveStatus == LIVING }?.liveId
                LiveBrowseActivity.launch(context, liveId)
            } else {
                if (columnStatus == LIVE_OVER){
                    H5Activity.launch(context, columnEndUrl)
                }else{
                    H5Activity.launch(context, columnDescUrl)
                }
            }
        }
    }
}

/**
 * 直播课程
 */
@Parcelize
class LiveItem(
    /** 0-未购买 1-已购买 -1-拼团中*/
    var purchaseStatus: Int,
    var livePlayUrl: String?,
    var liveSubtitle: String?,
    var liveTitle: String?,
    var liveId: String?,
    var liveLikeNum: Int,
    var liveOnlineNum: Int,
    var livePrice: Int,
    var liveTime: String?,
    var assistantUserId: String?,
    var liveBgImg: String?,
    var liveShareUrl: String?,
    var columnEndUrl: String?,
    //var liveReplayUrl: List<String>?,
    var liveDesc: List<ImageText>?,
    var liveExtends: List<ImageText>?,
    var liveCoverImg: String?,
    var liveCoverImg2: String?,
    var pptList: List<Ppt>?,
    var liveCatalog: List<ImageText>?,
    var liveExtendsButton: ExtendInfo?,
    var liveFloatingButtonList: List<LiveFloatingButton>?,
    var liveStatus: Int,
    var learnStatus: Int,
    var columnDescUrl: String? = null,
    var livePreviewUrl: String? = null,
    var liveEndUrl: String? = null,
    var anonymousComment:Boolean =false,
    var columnId: Int = 0,
    var replayList: List<ReplayList>?  //视频地址 音频地址
) : Parcelable {
    fun purchased(): Boolean {
        return purchaseStatus == PURCHASED
    }

    fun jump(context: Context) {
        if (columnId < 0) { //单课
            if ((liveStatus == AVAILABLE_PLAYBACK || liveStatus == LIVING)
                && (livePrice == 0 || purchased())
            ) { //可会看 | 直播中 && 免费 | 已购

                LiveBrowseActivity.launch(context, liveId)
            } else {
                if (liveStatus== LIVE_OVER){
                        H5Activity.launch(context,liveEndUrl)
                }else{
                    H5Activity.launch(context, columnDescUrl)
                }
            }
        } else if (columnId > 0) { //是专栏

            if ((liveStatus == AVAILABLE_PLAYBACK || liveStatus == LIVING)&& (purchased() || livePrice == 0)) {
                val liveId = liveId
                LiveBrowseActivity.launch(context, liveId)
            } else {
                if (liveStatus == LIVE_OVER){
                    H5Activity.launch(context,liveEndUrl)
                }else{
                    H5Activity.launch(context, columnDescUrl)
                }
            }
        }
    }
}
@Parcelize
class ReplayList(
    var audioId: String,//标清播放链接
    val sdPlayUrl: String,//标清播放链接
    val hqPlayUrl: String,//音频播放链接
    var duration: Float = 0F,
    var audioTitle: String,
) : Parcelable

/**
 * 扩展按钮
 */
@Parcelize
class ExtendInfo(
    var liveExtendsButtonText: String?,
    var liveExtendsButtonUrl: String?,
    var liveExtendsButtonUrlShare: Boolean
) : Parcelable

@Parcelize
class LiveFloatingButton(
    val buttonImg: String,
    val redirectUrl: String,
    val columnId: Int,
) : Parcelable

/**下架*/
const val OFF_SHELF = 0

/**结束*/
const val LIVE_OVER = 1

/**可会看*/
const val AVAILABLE_PLAYBACK = 2

/**可预约*/
const val AVAILABLE_RESERVE = 3

/**直播中*/
const val LIVING = 4

/**已购买*/
const val PURCHASED = 1

/**未购买*/
const val NOT_PURCHASE = 0

/**团购中*/
const val MAKE_GROUP = -1

/**未学习*/
const val UNLEARN = -1

/**已学习*/
const val LEARNED = 1

@IntDef(
    OFF_SHELF,
    LIVE_OVER,
    AVAILABLE_PLAYBACK,
    AVAILABLE_RESERVE,
    LIVING
)
@Retention(AnnotationRetention.SOURCE)
annotation class LiveState

@IntDef(
    PURCHASED,
    NOT_PURCHASE,
    MAKE_GROUP
)
@Retention(AnnotationRetention.SOURCE)
annotation class PurchaseState

@IntDef(
    UNLEARN,
    LEARNED
)
@Retention(AnnotationRetention.SOURCE)
annotation class LearnState