package com.sharker.http;

import com.sharker.app.Constant;
import com.sharker.bean.AlbumData;
import com.sharker.bean.ApiResult;
import com.sharker.bean.BaseEntity;
import com.sharker.bean.ConsultCaseData;
import com.sharker.bean.HomeData;
import com.sharker.bean.LiveColumnData;
import com.sharker.bean.LiveItem;
import com.sharker.bean.PageData;
import com.sharker.bean.ShortCourseData;
import com.sharker.bean.UserData;
import com.sharker.bean.book.Address;
import com.sharker.bean.book.BookType;
import com.sharker.bean.course.AlbumPlayHistory;
import com.sharker.bean.course.CourseTestHistory;
import com.sharker.bean.course.Rank;
import com.sharker.bean.group.ApplyGroup;
import com.sharker.bean.group.GroupMessage;
import com.sharker.bean.other.AppUpdate;
import com.sharker.bean.other.KD;
import com.sharker.bean.other.Notice;
import com.sharker.bean.pay.AlipayInfo;
import com.sharker.bean.pay.PayParams;
import com.sharker.bean.pay.WXpayInfo;
import com.sharker.bean.user.ApplyForAgentResult;
import com.sharker.bean.user.Assemble;
import com.sharker.bean.user.BeauticianStuff;
import com.sharker.bean.user.Bonus;
import com.sharker.bean.user.Consumption;
import com.sharker.bean.user.InviteRecord;
import com.sharker.bean.user.InviteSite;
import com.sharker.bean.user.LearnRecord;
import com.sharker.bean.user.LiveTestHistory;
import com.sharker.bean.user.Message;
import com.sharker.bean.user.Order;
import com.sharker.bean.user.PushMessage;
import com.sharker.bean.user.SignData;
import com.sharker.bean.user.Store;
import com.sharker.bean.user.StoreData;
import com.sharker.util.ImageUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import io.reactivex.Observable;
import retrofit2.Response;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.HEAD;
import retrofit2.http.Header;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;
import retrofit2.http.QueryMap;
import retrofit2.http.Url;

public interface ApiService {

    /**
     * 学院专辑列表
     */
    @GET("yuzhilaiCourse/album/listByType")
    Observable<BaseEntity<List<AlbumData>>> getCollegeCourse(@Query("albumType") int albumType);

    /**
     * 专辑详情
     */
    @GET("yuzhilaiCourse/album/{albumId}")
    Observable<BaseEntity<AlbumData>> getCourseData(@Path("albumId") String albumId);

    /**
     * 收藏
     */
    @POST("yuzhilaiCourse/album/collect/{albumId}")
    Observable<BaseEntity> collect(@Path("albumId") String albumId);

    /**
     * 我的收藏
     */
    @GET("yuzhilaiCourse/album/collect/list")
    Observable<BaseEntity<PageData<AlbumData>>> getCollect(@Query("pageNo") int pageNo, @Query("pageSize") int pageSize);

    /**
     * 首页搜索
     */
    @GET("yuzhilaiCourse/homepage/search")
    Observable<BaseEntity<List<AlbumData>>> search(@Query("keyword") String keyword);

    /**
     * 热门知识点
     */
    @GET("yuzhilaiCourse/shortVideo/list")
    Observable<BaseEntity<PageData<ShortCourseData>>> getShortVideo(@Query("pageNo") int pageNo, @Query("pageSize") int pageSize);

    /**
     * 热门知识点收藏
     */
    @POST("yuzhilaiCourse/shortVideo/collect/{shortVideoId}")
    Observable<BaseEntity> collectShortVideo(@Path("shortVideoId") int shortVideoId);

    /**
     * 热门知识点收藏列表
     */
    @GET("yuzhilaiCourse/shortVideo/collect")
    Observable<BaseEntity<PageData<ShortCourseData>>> getShortCollectList();

    /**
     * 发送验证码
     */
    @POST("yuzhilaiCommon/sms/sendCaptcha")
    Observable<BaseEntity> sendCaptcha(@Body Map<String, String> map);

    /**
     * 登录
     */
    @POST("yuzhilaiUser/login/app")
    Observable<BaseEntity<UserData>> login(@Body Map<String, String> map);

    /**
     * 更新用户信息
     */
    @PUT("yuzhilaiUser/info")
    Observable<BaseEntity> updateUserData(@Body Map<String, String> map);

    /**
     * 获取用户信息
     */
    @GET("yuzhilaiUser/info")
    Observable<BaseEntity<UserData>> getUserData();

    /**
     * 获取用户信息
     */
    @GET("yuzhilaiUser/info/byTel/{userTel}")
    Observable<BaseEntity<UserData>> getUserData(@Path("userTel") String userTel);

    /**
     * 邀请外链
     */
    @GET("yuzhilaiUser/invite/registerUrl")
    Observable<BaseEntity<InviteSite>> getInviteSite();

    /**
     * 邀请记录
     */
    @GET("yuzhilaiUser/invite/list")
    Observable<BaseEntity<PageData<InviteRecord>>> getInviteRecord(
            @Query("pageNo") int pageNo,
            @Query("pageSize") int pageSize,
            @Query("newUserTel") String newUserTel,
            @Query("startTime") String startTime,
            @Query("endTime") String endTime
    );

    /**
     * 地址列表
     */
    @GET("yuzhilaiUser/address")
    Observable<BaseEntity<List<Address>>> getAddress();

    /**
     * 新建地址
     */
    @POST("yuzhilaiUser/address")
    Observable<BaseEntity> addAddress(@Body Map<String, Object> map);

    /**
     * 编辑地址
     */
    @PUT("yuzhilaiUser/address")
    Observable<BaseEntity> editAddress(@Body Map<String, Object> map);

    /**
     * 删除地址
     */
    @DELETE("yuzhilaiUser/address/{addressId}")
    Observable<BaseEntity> deleteAddress(@Path("addressId") int addressId);

    /**
     * 已购记录
     */
    @GET("yuzhilaiMall/book/listByType")
    Observable<BaseEntity<List<BookType>>> getBook();

    /**
     * 获取订单列表
     */
    @GET("yuzhilaiMall/book/order")
    Observable<BaseEntity<PageData<Order>>> getOrder(@Query("orderStatus") int orderStatus, @Query("pageNo") int pageNo, @Query("pageSize") int pageSize);

    /**
     * 微信下单
     */
    @POST("yuzhilaiMall/order/place")
    Observable<BaseEntity<WXpayInfo>> orderWx(@Body PayParams order);

    /**
     * 支付宝下单
     */
    @POST("yuzhilaiMall/order/place")
    Observable<BaseEntity<AlipayInfo>> orderAlipay(@Body PayParams order);

    /**
     * 已购记录
     */
    @GET("yuzhilaiCourse/album/purchase/list")
    Observable<BaseEntity<ArrayList<AlbumData>>> purchaseRecord();

    /**
     * 消息列表
     */
    @GET("yuzhilaiUser/message/list")
    Observable<BaseEntity<PageData<Message>>> getMessage(@Query("pageNo") String pageNo, @Query("pageSize") String pageSize);
    /**
     * 消息列表
     */
    @GET("common/push/page")
    Observable<BaseEntity<PageData<PushMessage>>> getPush(@Query("pageNo") String pageNo, @Query("pageSize") String pageSize);


    @GET("yuzhilaiMall/column/info/{columnId}")
    Observable<BaseEntity<LiveColumnData>> getLive(@Path("columnId") String columnId);

    /**
     * 首页消息
     */
    @GET("yuzhilaiCourse/dialog")
    Observable<BaseEntity<Notice>> notice();

    /**
     * 上报播放进度
     */
    @POST("yuzhilaiCourse/course/playProgress")
    Observable<BaseEntity> reportProgress(@Body Map<String, Object> coursePlayProgress);

    /**
     * 获取播放历史
     */
    @GET("yuzhilaiCourse/album/playProgress")
    Observable<BaseEntity<PageData<AlbumPlayHistory>>> getProgress(@Query("pageNo") String pageNo, @Query("pageSize") String pageSize);

    /**
     * 上报短视频播放历史
     */
    @POST("yuzhilaiCourse/shortVideo/playHistory/{shortVideoId}")
    Observable<BaseEntity> reportHistory(@Path("shortVideoId") int shortVideoId);

    /**
     * 获取短视频播放历史
     */
    @GET("yuzhilaiCourse/shortVideo/playHistory")
    Observable<BaseEntity<PageData<ShortCourseData>>> getHistory(@Query("pageNo") int pageNo, @Query("pageSize") int pageSize);

    /**
     * 上报专辑停留时间
     */
    @POST("yuzhilaiCourse/album/stayTime")
    Observable<BaseEntity> reportStay(@Body Map<String, Object> map);

    /**
     * 获取学习时长排行榜
     */
    @GET("yuzhilaiCourse/album/stayTime/{albumType}")
    Observable<BaseEntity<List<Rank>>> getStay(@Path("albumType") int albumType);

    /**
     * 获取签到信息
     */
    @GET("yuzhilaiUser/signIn")
    Observable<BaseEntity<SignData>> getSign();

    /**
     * 签到
     */
    @POST("yuzhilaiUser/signIn")
    Observable<BaseEntity> sign();

    /**
     * 小组审核列表
     */
    @GET("yuzhilaiUser/group/review/{groupId}")
    Observable<BaseEntity<List<ApplyGroup>>> groupReviewList(
            @Path("groupId") int groupId);

    /**
     * 小组审核
     */
    @POST("yuzhilaiUser/group/review/exec")
    Observable<BaseEntity> groupReview(@Body Map<String, Object> map);

    /**
     * 小组消息
     */
    @GET("yuzhilaiUser/group/message/list")
    Observable<BaseEntity<List<GroupMessage>>> groupMessage(
            @Query("groupId") int groupId);

    /**
     * 应用检测更新
     */
    @GET("yuzhilaiCommon/version")
    Observable<BaseEntity<AppUpdate>> checkUpdate();

    /**
     * 用户更换手机号
     */
    @PUT("yuzhilaiUser/info/changeTel")
    Observable<BaseEntity> modifyPhone(@Body Map<String, String> map);

    /**
     * 物流更新
     */
    @Headers({"base_url: https://wuliu.market.alicloudapi.com",
            "Authorization: APPCODE " + Constant.ALI_APPCODE,
            "Content-Type: application/x-www-form-urlencoded;charset=utf-8"})
    @GET("/kdi")
    Observable<KD> getExpress(@QueryMap Map<String, String> map);

    /**
     * 直播-专栏信息
     */
    @GET("yuzhilaiMall/column/info/{columnId}")
    Observable<BaseEntity<LiveColumnData>> getColumnInfo(@Path("columnId") String columnId);

    /**
     * 直播直播信息
     */
    @GET("yuzhilaiMall/live/info/{liveId}")
    Observable<BaseEntity<LiveItem>> getRoomStatus(@Path("liveId") String liveId);

    /**
     * 直播ppt解锁
     */
    @PUT("ppt/info/lock/{pptId}")
    Observable<BaseEntity<Void>> unlock(@Path("pptId") int pptId);

    /**
     * 支付宝绑定
     */
    @POST("yuzhilaiUser/info/bindAlipay")
    Observable<BaseEntity> bindAlipay(@Body Map<String, String> map);

    /**
     * 查询直播产品列表
     */
    @GET("yuzhilaiMall/column/index")
    Observable<BaseEntity<List<LiveColumnData>>> liveList(
            @Query("columnStatus") int columnStatus);

    /**
     * 咨询案例分页
     */
    @GET("yuzhilaiCourse/case/index")
    Observable<BaseEntity<PageData<ConsultCaseData>>> consultList(
            @Query("pageNo") int pageNo,
            @Query("pageSize") int pageSize);

    /**
     * 咨询案例详情
     */
    @GET("yuzhilaiCourse/case/info/{caseId}")
    Observable<BaseEntity<ConsultCaseData>> consultInfo(
            @Path("caseId") String caseId);

    /**
     * 咨询案例收藏
     */
    @POST("yuzhilaiCourse/case/collect/{caseId}")
    Observable<BaseEntity> collectConsult(@Path("caseId") String caseId);

    /**
     * 咨询案例收藏
     */
    @GET("yuzhilaiCourse/case/collect/list")
    Observable<BaseEntity<PageData<ConsultCaseData>>> getConsultCaseCollect(
            @Query("pageNo") int pageNo,
            @Query("pageSize") int pageSize);

    /**
     * 咨询案例历史
     */
    @GET("yuzhilaiCourse/case/playHistory/list")
    Observable<BaseEntity<PageData<ConsultCaseData>>> getConsultCaseHistory(
            @Query("pageNo") int pageNo,
            @Query("pageSize") int pageSize);

    /**
     * 退款
     */
    @POST("yuzhilaiMall/order/refund")
    Observable<BaseEntity> refund(@Body Map<String, Object> map);

    /**
     * 拼团订单
     */
    @GET("yuzhilaiMall/order/group/list1")
    Observable<BaseEntity<List<Assemble>>> assembleList(@Query("orderStatus") int orderStatus);

    /**
     * 受邀用户订单
     */
    @GET("yuzhilaiMall/order/listByType")
    Observable<BaseEntity<List<Order>>> listByType(
            @Query("newUserId") String newUserId,
            @Query("productType") int productType);

    /**
     * 分类查询列表
     */
    @GET("yuzhilaiMall/order/listByOldUser")
    Observable<BaseEntity<List<Order>>> listByOldUser();

    /**
     * 查询用户学习记录
     */
    @GET("yuzhilaiCourse/album/stayTime/learnRecord")
    Observable<BaseEntity<List<LearnRecord>>> learnRecord(
            @Query("userId") String userId);

    /**
     * 当月提成概览
     */
    @GET("yuzhilaiMall/bonus/overview/{month}")
    Observable<BaseEntity<Bonus>> bonusOverview(@Path("month") String month);

    /**
     * 月度消费统计
     */
    @GET("yuzhilaiMall/order/monthlyAmount")
    Observable<BaseEntity<Consumption>> monthlyOrder(@Query("userId") String userId,
                                                     @Query("month") String month);

    /**
     * 保存课程测试成绩
     */
    @POST(" yuzhilaiCourse/exercise/score")
    Observable<BaseEntity> saveAlbumTest(@Body CourseTestHistory history);

    /**
     * 获取自己课程测试成绩
     */
    @GET(" yuzhilaiCourse/exercise/score")
    Observable<BaseEntity<List<CourseTestHistory>>> getAlbumTest();

    /**
     * 获取好友课程测试成绩
     *
     * @param inviteeUserId 好友用户Id
     */
    @GET("yuzhilaiCourse/exercise/score/invitee/{inviteeUserId}")
    Observable<BaseEntity<List<CourseTestHistory>>> getAlbumTest(@Path("inviteeUserId") String inviteeUserId);

    /**
     * 获取自己直播测试题成绩列表
     */
    @GET("yuzhilaiCourse/quiz/score/list")
    Observable<BaseEntity<List<LiveTestHistory>>> getLiveTest();

    /**
     * 获取好友直播测试成绩
     *
     * @param inviteeUserId 好友用户Id
     */
    @GET("yuzhilaiCourse/quiz/score/invitee/{inviteeUserId}")
    Observable<BaseEntity<List<LiveTestHistory>>> getLiveTest(@Path("inviteeUserId") String inviteeUserId);

    /**
     * 申请成为代理商
     */
    @POST("yuzhilaiMall/bonus/applyForAgent")
    Observable<BaseEntity> applyForAgent();

    /**
     * 申请成为代理商
     */
    @GET("yuzhilaiMall/bonus/applyForAgent")
    Observable<BaseEntity<ApplyForAgentResult>> applyForAgentResult();

    /**
     * 申请成为代理商
     */
    @DELETE("yuzhilaiMall/bonus/applyForAgent")
    Observable<BaseEntity> cancelApplyForAgent();

    /**
     * 大年卡拼团id
     */
    @GET("yuzhilaiMall/vip/info/{vipType}")
    Observable<BaseEntity<Integer>> getVipGroupId(@Path("vipType") int vipType);

    /**
     * HEAD请求，只会返回响应头，没有返回响应体，节省流量
     * HEAD请求，带上Last-Modified或Etag的请求头
     */
    @Headers("base_url: " + Constant.DOMAIN_URL)
    @HEAD
    Observable<Response<Void>> getImg(@Url String url,
                                      @Header(ImageUtil.IF_NONE_MATCH) String lastModify);


    @POST("data13/shop/bind")
    Observable<BaseEntity<String>> accountBind(@Body Map<String, String> map);

    @GET("data13/shop/list")
    Observable<BaseEntity<List<Store>>> getStoreList();

    @GET("data13/shop/data13")
    Observable<BaseEntity<List<StoreData>>> getStoreData(@Query("shopId") int shopId,
                                                         @Query("year") int year);

    @GET("data13/shop/staff/data13")
    Observable<BaseEntity<List<StoreData>>> getStaffData(@Query("shopId") Integer shopId,
                                                         @Query("staffId") Integer staffId,
                                                         @Query("year") Integer year,
                                                         @Query("month") Integer month);

    @GET("data13/shop/staff/list")
    Observable<BaseEntity<List<BeauticianStuff>>> getStaffList(@Query("shopId") int shopId);

    @GET("data13/shop/analysis")
    Observable<BaseEntity<Map<String, StoreData>>> getHealth(@Query("shopId") int shopId,
                                                             @Query("year") Integer year,
                                                             @Query("month") Integer month);

}
