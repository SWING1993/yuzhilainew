package com.sharker.bean

/**
 * @description:
 * @author:  79120
 * @date :   2023/2/10 9:40
 */
class LiveTopicCatalog(
    var columnId: Int = 0,

    //标题
    var columnTitle: String = "",

    //副标题
    var columnSubtitle: String = "",

    //价格
    var columnPrice: Int = 0,

    //封面图(列表上用)
    var columnCoverImg: String = "",

    //背景图(播放器上用)
    var columnBgImg: String = "",

    //结束图(直播结束页面用)
    var columnEndImg: String = "",

    //图文结构
    var columnDesc: List<ImageText> = emptyList(),

    //页面购买人数
    var columnPurchaseNum: Int = 0,

    //状态
    var columnStatus: Int = 0,

    //开播时间
    var columnStartTime: String = "",

    //章节列表
    var chapterList: List<LiveTopicChapter> = emptyList(),

    //购买状态
    var purchaseStatus: Int = 0,

    //介绍页面
    var columnDescUrl: String = "",

    //结束页面
    var columnEndUrl: String = "",
)