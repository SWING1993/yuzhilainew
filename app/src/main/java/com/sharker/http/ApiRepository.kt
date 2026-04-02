package com.sharker.http

import androidx.collection.ArrayMap
import androidx.collection.arrayMapOf
import com.sharker.bean.*
import com.sharker.bean.Msg.ChatMsgEntity
import com.sharker.bean.book.Address
import com.sharker.bean.course.Rank
import com.sharker.bean.group.Group
import com.sharker.bean.group.GroupMember
import com.sharker.bean.interpretBook.BookTeachBean
import com.sharker.bean.interpretBook.HomeInterperBook
import com.sharker.bean.interpretBook.InterperBookDetails
import com.sharker.bean.lecture.LectureEntity
import com.sharker.bean.other.Notice
import com.sharker.bean.pay.PayResult
import com.sharker.bean.user.ApplyForAgentResult
import com.sharker.bean.user.BeauticianStuff
import com.sharker.bean.user.SelfInfo
import com.sharker.bean.user.StoreData
import com.sharker.bean.user.TeachInfo
import com.sharker.bean.week.WeekEntity

import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import java.util.*

/**
 * @description:
 * @author:  79120
 * @date :   2021/11/22 9:27
 */
class ApiRepository(private val apiService: RequestService) : IRepository {

    suspend fun getVersionData(): ApiResult<VersionData> {
        return withContext(Dispatchers.IO) {
            apiService.getVersionData()
        }
    }

    suspend fun getLiveData(liveId: String): ApiResult<LiveItem> {
        return withContext(Dispatchers.IO) {
            apiService.getLiveInformation(liveId)
        }
    }

    suspend fun unlock(pptId: Int): ApiResult<Nothing> {
        return withContext(Dispatchers.IO) {
            apiService.unlock(pptId)
        }
    }

    suspend fun getCustomerData(
        shopId: Int,
        pageNo: Int,
        pageSize: Int
    ): ApiResult<CustomerDataTable> {
        return withContext(Dispatchers.IO) {
            apiService.getCustomerData(shopId, pageNo, pageSize)
        }
    }

    suspend fun getStaffList(shopId: Int): ApiResult<List<BeauticianStuff>> {
        return withContext(Dispatchers.IO) {
            apiService.getStaffList(shopId)
        }
    }

    suspend fun getStaffData(
        shopId: Int,
        staffId: Int,
        year: Int,
        month: Int?
    ): ApiResult<List<StoreData>> {
        return withContext(Dispatchers.IO) {
            apiService.getStaffData(shopId, staffId, year, month)
        }
    }

    suspend fun getStoreData(shopId: Int, year: Int): ApiResult<List<StoreData>> {
        return withContext(Dispatchers.IO) {
            apiService.getStoreData(shopId, year)
        }
    }

    suspend fun getCustomerAnalysis(shopId: Int): ApiResult<ProfileAnalysis> {
        return withContext(Dispatchers.IO) {
            apiService.getProfileAnalysis(shopId)
        }
    }

    suspend fun getCustomerInfo(tel: String): ApiResult<CustomerSearch> {
        return withContext(Dispatchers.IO) {
            apiService.getCustomersInfo(tel)
        }
    }

    suspend fun getHomeData(cache: String?): ApiResult<HomeData> {
        return withContext(Dispatchers.IO) {
            apiService.getHomeData(cache)
        }
    }

    suspend fun getLiveColumn(columnId: Int): ApiResult<LiveColumnData> {
        return withContext(Dispatchers.IO) {
            apiService.getColumnInfo(columnId)
        }
    }

    suspend fun getConsultInfo(consultId: String): ApiResult<ConsultCaseData> {
        return withContext(Dispatchers.IO) {
            apiService.getConsultInfo(consultId)
        }
    }

    suspend fun collectConsult(consultId: String): ApiResult<Nothing> {
        return withContext(Dispatchers.IO) {
            apiService.collectConsult(consultId)
        }
    }

    suspend fun getAlbumData(albumId: String): ApiResult<AlbumData> {
        return withContext(Dispatchers.IO) {
            apiService.getAlbumData(albumId)
        }
    }

    suspend fun collectAlbum(albumId: String): ApiResult<Nothing> {
        return withContext(Dispatchers.IO) {
            apiService.albumCollect(albumId)
        }
    }

    suspend fun collectTeach(albumId: String): ApiResult<Nothing> {
        return withContext(Dispatchers.IO) {
            apiService.collectTeach(albumId)
        }
    }

    suspend fun reportProgress(albumId: String, progress: Float): ApiResult<Nothing> {
        return withContext(Dispatchers.IO) {
            apiService.reportProgress(
                mutableMapOf(
                    "courseId" to albumId,
                    "courseProgress" to progress
                )
            )
        }
    }

    suspend fun reportBookProgress(albumId: String, progress: Float): ApiResult<Nothing> {
        return withContext(Dispatchers.IO) {
            apiService.reportBookProgress(
                mutableMapOf(
                    "videoId" to albumId,
                    "progress" to progress
                )
            )
        }
    }


    suspend fun reportStay(albumId: String, staySeconds: Int): ApiResult<Nothing> {
        return withContext(Dispatchers.IO) {
            apiService.reportStay(
                mutableMapOf(
                    "albumId" to albumId,
                    "staySeconds" to staySeconds
                )
            )
        }
    }

    suspend fun getConsultantData(pageNo: Int, pageSize: Int): ApiResult<PageData<Consultant>> {
        return withContext(Dispatchers.IO) {
            apiService.getConsultantData(pageNo, pageSize)
        }
    }

    suspend fun getTrainData(pageNo: Int, pageSize: Int): ApiResult<PageData<TrainCourse>> {
        return withContext(Dispatchers.IO) {
            apiService.getTrainData(pageNo, pageSize)
        }
    }
    suspend fun getRecordsData(lectureStatus:String, pageNo: Int, pageSize: Int): ApiResult<PageData<EntryRecords>> {
        return withContext(Dispatchers.IO) {
            apiService.getRecordsData(lectureStatus,pageNo, pageSize)
        }
    }
    suspend fun getSpellGroupData(lectureStatus:String, pageNo: Int, pageSize: Int): ApiResult<PageData<SpellGroupEntity>> {
        return withContext(Dispatchers.IO) {
            apiService.getSpellGroupData(lectureStatus,pageNo, pageSize)
        }
    }
    suspend fun getInterperBookData( pageNo: Int, pageSize: Int): ApiResult<PageData<HomeInterperBook>> {
        return withContext(Dispatchers.IO) {
            apiService.getInterperBookData(pageNo, pageSize)
        }
    }
    suspend fun getRefreshPagingParamCollect( pageNo: Int, pageSize: Int): ApiResult<PageData<HomeInterperBook>> {
        return withContext(Dispatchers.IO) {
            apiService.getRefreshPagingParamCollect(pageNo, pageSize)
        }
    }

    suspend fun getRefreshPagingParamTeachHistory( pageNo: Int, pageSize: Int): ApiResult<PageData<BookTeachBean>> {
        return withContext(Dispatchers.IO) {
            apiService.getRefreshPagingParamTeachHistory(pageNo, pageSize)
        }
    }

    suspend fun deleteGroupData(groupId:String): ApiResult<Nothing> {
        return withContext(Dispatchers.IO) {
            apiService.deleteGroupData(groupId)
        }
    }
    suspend fun getLectureData(): ApiResult<List<LectureEntity>> {
        return withContext(Dispatchers.IO) {
            apiService.getLectureData()
        }
    }
    suspend fun getInterpretBook(): ApiResult<List<HomeInterperBook>> {
        return withContext(Dispatchers.IO) {
            apiService.getInterpretBook()
        }
    }

    suspend fun getInterpretBookDetails(interpretId:String): ApiResult<InterperBookDetails> {
        return withContext(Dispatchers.IO) {
            apiService.getInterpretBookDetails(interpretId)
        }
    }
    suspend fun purchasedOfflineRecord(
        pageNo: Int,
        pageSize: Int
    ): ApiResult<PageData<TrainCourse>> {
        return withContext(Dispatchers.IO) {
            apiService.purchasedOfflineRecord(pageNo, pageSize)
        }
    }

    suspend fun purchasedOnlineRecord(): ApiResult<List<AlbumData>> {
        return withContext(Dispatchers.IO) {
            apiService.purchasedOnlineRecord()
        }
    }

    suspend fun search(keyword: String): ApiResult<List<AlbumData>> {
        return withContext(Dispatchers.IO) {
            apiService.search(keyword)
        }
    }

    suspend fun getUserData(): ApiResult<UserData> {
        return withContext(Dispatchers.IO) {
            apiService.getUserData()
        }
    }

    /**
     * 支付，赋值支付方式便于后续支付调起
     */
    suspend fun pay(order: PayField): ApiResult<PayResult> {
        return withContext(Dispatchers.IO) {
            apiService.pay(order).also { it.result?.paymentMethod = order.paymentMethod }
        }
    }
    /**
     * 零元购接口
     */
    suspend fun zeroDollarsPay(order: String): ApiResult<String> {
        return withContext(Dispatchers.IO) {
            apiService.zeroDollarsPay(order)
        }
    }

    suspend fun coursePay(albumId: String): ApiResult<Nothing> {
        return withContext(Dispatchers.IO) {
            apiService.coursePay(mutableMapOf("albumId" to albumId))
        }
    }

    suspend fun rechargeInfo(): ApiResult<List<RechargeInfo>> {
        return withContext(Dispatchers.IO) {
            apiService.rechargeInfo()
        }
    }

    suspend fun getAddress(): ApiResult<List<Address>> {
        return withContext(Dispatchers.IO) {
            apiService.getAddress()
        }
    }

    suspend fun getNoticeData(): ApiResult<Notice> {
        return withContext(Dispatchers.IO) {
            apiService.notice()
        }
    }

    suspend fun login(loginParam: LoginParam): ApiResult<UserData> {
        return withContext(Dispatchers.IO) {
            apiService.login(loginParam)
        }
    }

    suspend fun applyAgentState(): ApiResult<ApplyForAgentResult> {
        return withContext(Dispatchers.IO) {
            apiService.applyForAgentResult()
        }
    }

    suspend fun sendCaptcha(tel: String, type: String): ApiResult<Nothing> {
        val map = hashMapOf("tel" to tel, "type" to type)
        return withContext(Dispatchers.IO) {
            apiService.sendCaptcha(map)
        }
    }

    suspend fun getBooks(): ApiResult<BookList> {
        return withContext(Dispatchers.IO) {
            apiService.getBooks()
        }
    }

    suspend fun getCollegeData(type: Int): ApiResult<List<AlbumData>> {
        return withContext(Dispatchers.IO) {
            apiService.getCollegeCourse(type)
        }
    }

    suspend fun getPositionList(): ApiResult<List<CourseColumn>> {
        return withContext(Dispatchers.IO) {
            apiService.getPositionList()
        }
    }

    suspend fun getPositionData(columnType: Int): ApiResult<CourseColumnDetail> {
        return withContext(Dispatchers.IO) {
            apiService.getPositionDetail(columnType)
        }
    }

    suspend fun getLiveList(columnStatus: Int? = null): ApiResult<List<LiveColumnData>> {
        return withContext(Dispatchers.IO) {
            apiService.liveList(columnStatus)
        }
    }

    suspend fun getHotCourse(
        pageNo: Int = 1,
        pageSize: Int = 3
    ): ApiResult<PageData<AlbumData>> {
        return withContext(Dispatchers.IO) {
            apiService.getHotCourse(pageNo, pageSize)
        }
    }

    suspend fun getHomeShow(): ApiResult<List<HomeShow>> {
        return withContext(Dispatchers.IO) {
            apiService.getShow()
        }
    }

    suspend fun getHotSearch(): ApiResult<List<SearchKeyword>> {
        return withContext(Dispatchers.IO) {
            apiService.getHotSearch()
        }
    }

    suspend fun addNote(courseId: String, noteContent: String): ApiResult<Note> {
        return withContext(Dispatchers.IO) {
            apiService.addNote(
                hashMapOf(
                    "courseId" to courseId,
                    "noteContent" to noteContent
                )
            )
        }
    }

    suspend fun getAllNote(pageNo: Int, pageSize: Int): ApiResult<PageData<NoteByAlbum>> {
        return withContext(Dispatchers.IO) {
            apiService.getAllNote(pageNo, pageSize)
        }
    }

    suspend fun deleteNote(noteId: String): ApiResult<Nothing> {
        return withContext(Dispatchers.IO) {
            apiService.deleteNote(noteId)
        }
    }

    //获取对应专辑笔记
    suspend fun getTargetNote(albumId: String): ApiResult<List<NoteByCourse>> {
        return withContext(Dispatchers.IO) {
            apiService.getTargetNote(albumId)
        }
    }

    //获取学习时长
    suspend fun getStay(): List<List<Rank>?> {
        return withContext(Dispatchers.IO) {
            val first = async { apiService.getStay(COLLEGE_SKILL).result }
            val second = async { apiService.getStay(COLLEGE_MANAGEMENT).result }
            val third = async { apiService.getStay(COLLEGE_MARKETING).result }
            val fourth = async { apiService.getStay(COLLEGE_DATA).result }
            val fifth = async { apiService.getStay(COLLEGE_FREE).result }
            mutableListOf(
                first.await(),
                second.await(),
                third.await(),
                fourth.await(),
                fifth.await()
            )
        }
    }

    //推荐+上新
    suspend fun homeData(): ApiResult<HomeData> {
        return withContext(Dispatchers.IO) {
            val asyncRecommendData = async { apiService.getHomeData("") }
            val asyncShowData = async { apiService.getShow() }
            asyncRecommendData.await().merge(asyncShowData.await()) { setupCustom(it) }
        }
    }

    //每周一播
    suspend fun weekBroadcastData(): ApiResult<WeekEntity> {
        return withContext(Dispatchers.IO) {
            apiService.getWeekBroadcast()
        }
    }
    //查询聊天
    suspend fun getMsg(liveId: Int,pageNo: Int,pageSize: Int): ApiResult<ChatMsgEntity> {
        return withContext(Dispatchers.IO) {
            apiService.getMsg(liveId,pageNo,pageSize)
        }
    }
    suspend fun saveMsg(loginParam: MsgParam): ApiResult<Any> {
        return withContext(Dispatchers.IO) {
            apiService.saveMsg(loginParam)
        }
    }

    //获取小组详情
    suspend fun getGroupDetail(groupId: Int): ApiResult<Group> {
        return withContext(Dispatchers.IO) {
            val detail = apiService.groupInfo(groupId)

            detail.result?.groupMembers?.also { data ->
                val leaderIndex = data.indexOfFirst { it.groupMemberId == detail.result.groupLeaderId }
                if (leaderIndex != -1) {
                    Collections.swap(data, leaderIndex, 0)
                }
            }
            detail
        }
    }

    //小组加人
    suspend fun joinGroup(groupId: Int, tel: String): ApiResult<GroupMember> {
        val map = hashMapOf("groupId" to groupId.toString(), "newGroupMemberTel" to tel)
        return withContext(Dispatchers.IO) {
            apiService.groupAdd(map)
        }
    }

    //小组踢人
    suspend fun quitGroup(groupId: Int, memberId: String? = null): ApiResult<Nothing> {
        val map = hashMapOf("groupId" to groupId.toString())
        if (memberId != null) {
            map["groupMemberId"] = memberId
        }
        return withContext(Dispatchers.IO) {
            apiService.groupQuit(map)
        }
    }

    //小组加人（群加）
    suspend fun groupJoin(groupId: Int, tels: List<String>): List<ApiResult<GroupMember>> {
        val map = hashMapOf("groupId" to groupId.toString())
        return withContext(Dispatchers.IO) {
            val asyncList = mutableListOf<Deferred<ApiResult<GroupMember>>>()
            tels.forEach { tel ->
                asyncList.add(async { apiService.groupAdd(map.also { it["newGroupMemberTel"] = tel }) })
            }
            asyncList.map { it.await() }
        }
    }

    //小组踢人(群踢)
    suspend fun groupKicks(groupId: Int, members: List<GroupMember>): List<ApiResult<Nothing>> {
        val map = hashMapOf("groupId" to groupId.toString())
        return withContext(Dispatchers.IO) {
            val asyncList = mutableListOf<Deferred<ApiResult<Nothing>>>()
            members.forEach { item ->
                item.groupMemberId?.let { id ->
                    map["groupMemberId"] = id
                    asyncList.add(async { apiService.groupQuit(map).also { it.ext = item } })
                }
            }
            asyncList.map { it.await() }
        }
    }

    //创建小组
    suspend fun createGroup(
        groupName: String,
        groupAvatar: String,
        ids: Array<String>
    ): ApiResult<Group> {
        val map: MutableMap<String, Any> = ArrayMap()
        map["groupName"] = groupName
        map["groupAvatar"] = groupAvatar
        map["newGroupMemberIds"] = ids
        return withContext(Dispatchers.IO) {
            apiService.newGroup(map)
        }
    }

    //获取指定手机号的用户
    suspend fun getUserInfo(userTel: String): ApiResult<UserData> {
        return withContext(Dispatchers.IO) {
            apiService.getUserData(userTel)
        }
    }

    //获取小组列表
    suspend fun getGroups(): ApiResult<List<Group>> {
        return withContext(Dispatchers.IO) {
            apiService.getGroupList()
        }
    }

    //编辑小组信息
    suspend fun editGroup(groupId: Int, name: String?, avatar: String?): ApiResult<*> {
        val map: MutableMap<String, Any> = ArrayMap()
        map["groupId"] = groupId
        name?.let { map["groupName"] = it }
        avatar?.let { map["groupAvatar"] = it }
        return withContext(Dispatchers.IO) {
            apiService.editGroup(map)
        }
    }

    suspend fun getHomeLiveTopic(): ApiResult<List<HomeLiveTopic>> {
        return withContext(Dispatchers.IO) {
            apiService.getLiveTopic()
        }
    }

    suspend fun getLiveTopicDetail(columnId: Int): ApiResult<LiveTopicCatalog> {
        return withContext(Dispatchers.IO) {
            apiService.getLiveTopicDetail(columnId)
        }
    }

    suspend fun playConfirm(liveId: String): ApiResult<Nothing> {
        return withContext(Dispatchers.IO) {
            apiService.playConfirm(liveId)
        }
    }

    suspend fun reportLiveTime(liveId: Int, startTime: String, endTime: String): ApiResult<Nothing> {
        return withContext(Dispatchers.IO) {
            val map = arrayMapOf<String, Any>()
            map["liveId"] = liveId
            map["startTime"] = startTime
            map["endTime"] = endTime
            apiService.reportLiveTime(map)
        }
    }

    suspend fun getParkCode(): ApiResult<List<ParkInfo>> {
        return withContext(Dispatchers.IO) {
            apiService.getParkCode()
        }
    }
    suspend fun getMenuList(): ApiResult<SelfInfo> {
        return withContext(Dispatchers.IO) {
            apiService.getMenuList()
        }
    }

    suspend fun getTeachVideo(): ApiResult<List<TeachInfo>> {
        return withContext(Dispatchers.IO) {
            apiService.getTeachVideo()
        }
    }

}