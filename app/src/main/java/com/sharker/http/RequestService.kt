package com.sharker.http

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
import okhttp3.ResponseBody
import retrofit2.http.*


/**
 * @description:
 * @author:  79120
 * @date :   2021/11/19 9:07
 */
interface RequestService {
    /**
     * 直播-信息轮询
     */
    @GET("yuzhilaiCommon/version")
    suspend fun getVersionData(): ApiResult<VersionData>

    @Streaming
    @GET
    suspend fun downloadFileWithDynamicUrl(@Url fileUrl: String): ResponseBody

    /**
     * 直播直播信息
     */
    @GET("yuzhilaiMall/live/info/{liveId}")
    suspend fun getLiveInformation(@Path("liveId") liveId: String?): ApiResult<LiveItem>

    /**
     * 直播ppt解锁
     */
    @PUT("ppt/info/lock/{pptId}")
    suspend fun unlock(@Path("pptId") pptId: Int): ApiResult<Nothing>

    /**
     * 顾客群数据
     */
    @GET("/data13/shop/customers/data")
    suspend fun getCustomerData(
        @Query("shopId") shopId: Int, @Query("pageNo") pageNo: Int, @Query("pageSize") pageSize: Int
    ): ApiResult<CustomerDataTable>

    @GET("data13/shop/data13")
    suspend fun getStoreData(
        @Query("shopId") shopId: Int, @Query("year") year: Int
    ): ApiResult<List<StoreData>>

    @GET("data13/shop/staff/list")
    suspend fun getStaffList(@Query("shopId") shopId: Int): ApiResult<List<BeauticianStuff>>

    @GET("data13/shop/staff/data13")
    suspend fun getStaffData(
        @Query("shopId") shopId: Int,
        @Query("staffId") staffId: Int,
        @Query("year") year: Int,
        @Query("month") month: Int?
    ): ApiResult<List<StoreData>>

    @GET("/data13/shop/customers/analysis")
    suspend fun getProfileAnalysis(@Query("shopId") shopId: Int): ApiResult<ProfileAnalysis>

    @GET("/weshow/client/query/tel/{tel}")
    suspend fun getCustomersInfo(@Path("tel") tel: String): ApiResult<CustomerSearch>

    /**
     * 首页
     */
    @GET("yuzhilaiCourse/homepage")
    suspend fun getHomeData(@Header("Cache-Control") header: String?): ApiResult<HomeData>

    /**
     * 直播-专栏信息
     */
    @GET("yuzhilaiMall/column/info/{columnId}")
    suspend fun getColumnInfo(@Path("columnId") columnId: Int): ApiResult<LiveColumnData>

    /**
     * 咨询案例详情
     */
    @GET("yuzhilaiCourse/case/info/{caseId}")
    suspend fun getConsultInfo(@Path("caseId") caseId: String): ApiResult<ConsultCaseData>

    /**
     * 咨询案例收藏
     */
    @POST("yuzhilaiCourse/case/collect/{caseId}")
    suspend fun collectConsult(@Path("caseId") caseId: String): ApiResult<Nothing>

    /**
     * 专辑详情
     */
    @GET("yuzhilaiCourse/album/{albumId}")
    suspend fun getAlbumData(@Path("albumId") albumId: String): ApiResult<AlbumData>

    /**
     * 收藏
     */
    @POST("yuzhilaiCourse/album/collect/{albumId}")
    suspend fun albumCollect(@Path("albumId") albumId: String): ApiResult<Nothing>

    /**
     * 讲书专栏收藏
     */
    @POST("/interpretBook/collect/{interpretId}")
    suspend fun collectTeach(@Path("interpretId") interpretId: String): ApiResult<Nothing>

    /**
     * 上报播放进度
     */
    @POST("yuzhilaiCourse/course/playProgress")
    suspend fun reportProgress(@Body coursePlayProgress: Map<String, @JvmSuppressWildcards Any>): ApiResult<Nothing>

    @POST("/interpretBookVideo/progress/info")
    suspend fun reportBookProgress(@Body coursePlayProgress: Map<String, @JvmSuppressWildcards Any>): ApiResult<Nothing>

    /**
     * 上报专辑停留时间
     */
    @POST("yuzhilaiCourse/album/stayTime")
    suspend fun reportStay(@Body map: Map<String, @JvmSuppressWildcards Any>): ApiResult<Nothing>

    @GET("/counselor/page")
    suspend fun getConsultantData(
        @Query("pageNo") pageNo: Int, @Query("pageSize") pageSize: Int
    ): ApiResult<PageData<Consultant>>

    @GET("/training/list")
    suspend fun getTrainData(
        @Query("pageNo") pageNo: Int, @Query("pageSize") pageSize: Int
    ): ApiResult<PageData<TrainCourse>>

    @GET("/lectureApply/records")
    suspend fun getRecordsData(
        @Query("applyStatus") applyStatus: String,
        @Query("pageNo") pageNo: Int,
        @Query("pageSize") pageSize: Int
    ): ApiResult<PageData<EntryRecords>>

    @GET("/lectureApply/group/page")
    suspend fun getSpellGroupData(
        @Query("groupStatus") applyStatus: String,
        @Query("pageNo") pageNo: Int,
        @Query("pageSize") pageSize: Int
    ): ApiResult<PageData<SpellGroupEntity>>

    @GET("/interpretBook/index/page")
    suspend fun getInterperBookData(
        @Query("pageNo") pageNo: Int, @Query("pageSize") pageSize: Int
    ): ApiResult<PageData<HomeInterperBook>>

    @GET("/interpretBook/collect")
    suspend fun getRefreshPagingParamCollect(
        @Query("pageNo") pageNo: Int, @Query("pageSize") pageSize: Int
    ): ApiResult<PageData<HomeInterperBook>>

    @GET("/interpretBookVideo/progress/list")
    suspend fun getRefreshPagingParamTeachHistory(
        @Query("pageNo") pageNo: Int, @Query("pageSize") pageSize: Int
    ): ApiResult<PageData<BookTeachBean>>

    @DELETE("/lectureApply/group/info/{groupId}")
    suspend fun deleteGroupData(@Path("groupId") groupId: String): ApiResult<Nothing>

    @GET("/lecture/index")
    suspend fun getLectureData(
//        @Query("startTime") startTime: String,
//        @Query("endTime") endTime: String,
//        @Query("keyword") keyword: String,
//        @Query("pageNo") pageNo: Int,
//        @Query("pageSize") pageSize: Int
    ): ApiResult<List<LectureEntity>>

    @GET("/interpretBook/index/list")
    suspend fun getInterpretBook(
    ): ApiResult<List<HomeInterperBook>>


    @GET("/interpretBook/index/info/{interpretId}")
    suspend fun getInterpretBookDetails(@Path("interpretId") interpretId: String): ApiResult<InterperBookDetails>

    @GET("/training/purchaseRecord")
    suspend fun purchasedOfflineRecord(
        @Query("pageNo") pageNo: Int, @Query("pageSize") pageSize: Int
    ): ApiResult<PageData<TrainCourse>>

    /**
     * 已购记录
     */
    @GET("yuzhilaiCourse/album/purchase/list")
    suspend fun purchasedOnlineRecord(): ApiResult<List<AlbumData>>

    /**
     * 首页搜索
     */
    @GET("yuzhilaiCourse/homepage/search")
    suspend fun search(@Query("keyword") keyword: String): ApiResult<List<AlbumData>>

    /**
     * 获取用户信息
     */
    @GET("yuzhilaiUser/info")
    suspend fun getUserData(): ApiResult<UserData>

    /**
     * APP购买
    //     * @param productType 商品类型可选值： - 5：余额充值 - 9：线下课程 - 10：录播课程
     */
    @POST("/yuzhilaiMall/order/place")
    suspend fun pay(@Body order: PayField): ApiResult<PayResult>

    /**
     * APP购买 零元购
    //
     */

    @POST("/yuzhilaiMall/column/purchase/{columnId}")
    suspend fun zeroDollarsPay(@Path("columnId") albumId: String): ApiResult<String>

    /**
     * 单课购买
     */
    @POST("yuzhilaiCourse/album/purchase")
    suspend fun coursePay(@Body map: Map<String, @JvmSuppressWildcards Any?>): ApiResult<Nothing>

    /**
     * 单课购买
     */
    @GET("balance/product/list")
    suspend fun rechargeInfo(): ApiResult<List<RechargeInfo>>

    /**
     * 地址列表
     */
    @GET("yuzhilaiUser/address")
    suspend fun getAddress(): ApiResult<List<Address>>

    /**
     * 每周一播
     */
    @GET("yuzhilaiMall/column/weekly/list")
    suspend fun getWeekBroadcast(): ApiResult<WeekEntity>

    /**
     * 查询聊天记录
     */
    @GET("yuzhilaiMall/live/chatMsg/page")
    suspend fun getMsg(
        @Query("liveId") liveId: Int,
        @Query("pageNo") pageNo: Int,
        @Query("pageSize") pageSize: Int
    ): ApiResult<ChatMsgEntity>
    /**
     * 保存聊天记录
     */
    @POST("yuzhilaiMall/live/chatMsg/info")
    suspend fun saveMsg(@Body map: MsgParam): ApiResult<Any>
    /**
     * 首页消息
     */
    @GET("yuzhilaiCourse/dialog")
    suspend fun notice(): ApiResult<Notice>

    /**
     * 登录
     */
    @POST("yuzhilaiUser/login/app")
    suspend fun login(@Body map: LoginParam): ApiResult<UserData>

    /**
     * 申请成为代理商
     */
    @GET("yuzhilaiMall/bonus/applyForAgent")
    suspend fun applyForAgentResult(): ApiResult<ApplyForAgentResult>

    /**
     * 发送验证码
     */
    @POST("yuzhilaiCommon/sms/sendCaptcha")
    suspend fun sendCaptcha(@Body map: Map<String, String>): ApiResult<Nothing>

    @GET("yuzhilaiMall/book/indexList")
    suspend fun getBooks(): ApiResult<BookList>

    /**
     * 学院专辑列表
     */
    @GET("yuzhilaiCourse/album/listByType")
    suspend fun getCollegeCourse(@Query("albumType") albumType: Int): ApiResult<List<AlbumData>>

    @GET("course/column/list")
    suspend fun getPositionList(): ApiResult<List<CourseColumn>>

    @GET("course/column/info/{columnType}")
    suspend fun getPositionDetail(@Path("columnType") columnType: Int): ApiResult<CourseColumnDetail>

    @GET("/yuzhilaiUser/info/base")
    suspend fun getSelfInfo(): ApiResult<UserData>

    @POST("/yuzhilaiUser/info/delete")
    suspend fun deleteSelf(): ApiResult<Nothing>

    @DELETE("/yuzhilaiUser/info/delete")
    suspend fun cancelDeleteSelf(): ApiResult<Nothing>

    @GET("yuzhilaiMall/column/index")
    suspend fun liveList(
        @Query("columnStatus") columnStatus: Int?
    ): ApiResult<List<LiveColumnData>>

    @GET("yuzhilaiCourse/album/index")
    suspend fun getHotCourse(
        @Query("pageNo") pageNo: Int, @Query("pageSize") pageSize: Int
    ): ApiResult<PageData<AlbumData>>


    @GET("shortcut/index")
    suspend fun getShow(): ApiResult<List<HomeShow>>

    @GET("yuzhilaiCourse/homepage/search/hot")
    suspend fun getHotSearch(): ApiResult<List<SearchKeyword>>

    //添加笔记
    @POST("course/note/info")
    suspend fun addNote(@Body map: Map<String, String>): ApiResult<Note>

    //获取全部 笔记
    @GET("course/note/page/album")
    suspend fun getAllNote(
        @Query("pageNo") pageNo: Int, @Query("pageSize") pageSize: Int
    ): ApiResult<PageData<NoteByAlbum>>

    //删除笔记
    @DELETE("course/note/info/{noteId}")
    suspend fun deleteNote(@Path("noteId") noteId: String): ApiResult<Nothing>

    //获取对应专辑笔记
    @GET("course/note/list/album/{albumId}")
    suspend fun getTargetNote(@Path("albumId") albumId: String): ApiResult<List<NoteByCourse>>

    /**
     * 获取学习时长排行榜
     */
    @GET("yuzhilaiCourse/album/stayTime/{albumType}")
    suspend fun getStay(@Path("albumType") albumType: Int): ApiResult<List<Rank>>

    /**
     * 小组详情
     */
    @GET("yuzhilaiUser/group/info/{groupId}")
    suspend fun groupInfo(@Path("groupId") groupId: Int): ApiResult<Group>

    /**
     * 小组踢人
     */
    @DELETE("yuzhilaiUser/group/quit")
    suspend fun groupQuit(@QueryMap map: Map<String, String>): ApiResult<Nothing>

    /**
     * 新建小组
     */
    @POST("yuzhilaiUser/group")
    suspend fun newGroup(@Body map: Map<String, @JvmSuppressWildcards Any>): ApiResult<Group>

    /**
     * 小组加人
     */
    @POST("yuzhilaiUser/group/addMember")
    suspend fun groupAdd(@Body map: Map<String, @JvmSuppressWildcards Any>): ApiResult<GroupMember>

    /**
     * 获取用户信息
     */
    @GET("yuzhilaiUser/info/byTel/{userTel}")
    suspend fun getUserData(@Path("userTel") userTel: String): ApiResult<UserData>

    /**
     * 小组列表
     */
    @GET("yuzhilaiUser/group/list")
    suspend fun getGroupList(): ApiResult<List<Group>>

    /**
     * 编辑小组
     */
    @PUT("yuzhilaiUser/group")
    suspend fun editGroup(@Body map: Map<String, @JvmSuppressWildcards Any>): ApiResult<*>

    @GET("columnShortcut/index")
    suspend fun getLiveTopic(): ApiResult<List<HomeLiveTopic>>

    @GET("yuzhilaiMall/column/info3/{columnId}")
    suspend fun getLiveTopicDetail(@Path("columnId") columnId: Int): ApiResult<LiveTopicCatalog>

    @POST("live/statistics/play/{liveId}")
    suspend fun playConfirm(@Path("liveId") liveId: String): ApiResult<Nothing>

    @POST("live/statistics/stay")
    suspend fun reportLiveTime(@Body map: Map<String, @JvmSuppressWildcards Any>): ApiResult<Nothing>

    @GET("offline/parkingCode/list")
    suspend fun getParkCode(): ApiResult<List<ParkInfo>>
    @GET("offline/menu/list")
    suspend fun getMenuList(): ApiResult<SelfInfo>

    @GET("offline/teachVideo/list")
    suspend fun getTeachVideo(): ApiResult<List<TeachInfo>>

}