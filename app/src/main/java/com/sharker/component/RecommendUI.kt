package com.sharker.component

import android.app.ActionBar
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.isVisible
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.common.anko.corner
import com.common.anko.dp
import com.common.anko.drawable_padding
import com.common.decoration.LinearDivider
import com.common.view.ShimmerFrameLayout
import com.scwang.smart.refresh.header.ClassicsHeader
import com.scwang.smart.refresh.layout.SmartRefreshLayout
import com.scwang.smart.refresh.layout.util.SmartUtil.dp2px
import com.sharker.R
import com.sharker.adapter.*
import com.sharker.bean.*
import com.sharker.bean.interpretBook.HomeInterperBook
import com.sharker.bean.lecture.LectureEntity
import com.sharker.bean.week.WeekEntity
import com.sharker.bean.week.WeekLive
import com.sharker.util.AppUtil
import com.sharker.util.DateUtils
import com.sharker.util.dragfooterview.DragContainer
import com.sharker.util.dragfooterview.DragListener
import com.sharker.view.CommonBanner
import com.sharker.view.LessonHotspot
import com.sharker.view.LiveHotspot
import splitties.dimensions.dp
import splitties.resources.color
import splitties.resources.dimenPxSize
import splitties.views.*
import splitties.views.dsl.core.*
import splitties.views.dsl.recyclerview.recyclerView
import splitties.views.recyclerview.horizontalLayoutManager
import splitties.views.recyclerview.verticalLayoutManager


class RecommendUI(override val ctx: Context, val presenter: IRecommendPresenter) : Ui,
    DragListener {
    private val colleges = intArrayOf(
        COLLEGE_SKILL, COLLEGE_MANAGEMENT, COLLEGE_MARKETING, COLLEGE_DATA, COLLEGE_FREE, PAGE_LIVE
    )
    private val liveTopicAdapter by lazy { LiveTopicHomeAdapter { presenter.visitLiveTopicDetail(it) } }
    private val lectureEntryAdapter by lazy { LectureEntryAdapter { presenter.visitLectureDetail(it) } }
    private val weekBroadcastAdapter by lazy {
        WeekBroadcastAdapter {
            presenter.visitOneWeekDetail(
                it
            )
        }
    }
    private val homeInterperBookAdapter by lazy {
        HomeInterperBookAdapter {
            presenter.visitinterperBookDetail(
                it
            )
        }
    }
    private val albumAdapter by lazy { AlbumAdapter { presenter.visitAlbumDetail(it) } }
    private val lessonShowAdapter by lazy { HomeShowAdapter { presenter.visitRedirect(it.redirect) } }
    private val liveShowAdapter by lazy { HomeLiveAdapter { presenter.visitRedirect(it.redirect) } }
    private val liveShowHeader by lazy { HomeShowHeader { text = "直播上新" } }
    private val hotspotAdapter by lazy { HomeHorizontalAdapter { presenter.visitHotspot(it.id) } }
    private val caseAdapter by lazy { HomeHorizontalAdapter { presenter.visitCaseDetail(it.id) } }
    private val consultantAdapter by lazy { ConsultantAdapter { presenter.visitConsultantDetail(it) } }

    //private  var teachCount = 0
    private val subtitleV: TextView
    private val vBanner = CommonBanner<BannerData>(ctx).apply {
        setBannerRound(dp(10F))
        setBannerLoader { return@setBannerLoader AppUtil.unitUrl(it.bannerImg) }
        setOnBannerListener { data, _ -> presenter.visitRedirect(data?.bannerRedirect) }
    }

    //直播上新
    private val liveShow = recyclerView {
        isNestedScrollingEnabled = false
        setPaddingDp(top = 10, bottom = 10)
        layoutManager = verticalLayoutManager()
        setBackgroundResource(R.drawable.bg_white_4)
        addItemDecoration(LinearDivider(dp(10)))
        adapter = ConcatAdapter(liveShowHeader, liveShowAdapter)
    }

    //课程上新
    private val lessonShow = recyclerView {
        isNestedScrollingEnabled = false
        setPaddingDp(top = 10, bottom = 10)
        layoutManager = verticalLayoutManager()
        setBackgroundResource(R.drawable.bg_white_4)
        addItemDecoration(LinearDivider(dp(10)))
        val lessonShowHeader = HomeShowHeader { text = "课程上新" }
        adapter = ConcatAdapter(lessonShowHeader, lessonShowAdapter)
    }

    private val topicLive = verticalLayout {
        horizontalPadding = dp(10)
        setBackgroundResource(R.drawable.bg_white_4)

        add(textView {
            textSize = 15F
            text = "直播专辑"
            setTypeface(typeface, Typeface.BOLD)
            textColorResource = R.color.mine_shaft
        }, lParams { topMargin = dp(15) })

        add(recyclerView {
            adapter = liveTopicAdapter
            isNestedScrollingEnabled = false
            layoutManager = verticalLayoutManager()
            addItemDecoration(LinearDivider(dimenPxSize(R.dimen.px1), color(R.color.colorECECEC)))
        }, lParams(matchParent))
    }

    //榜单-课程
    private val lessonArrays = arrayOfNulls<LessonHotspot>(3)
    private val lessonHotspot = verticalLayout {
        padding = dp(10)
        setBackgroundResource(R.drawable.bg_course_top3)

        add(frameLayout {
            add(textView {
                textSize = 14F
                textResource = R.string.hotspot_top3
                setTypeface(typeface, Typeface.BOLD)
                textColorResource = R.color.main_color
            }, lParams { gravity = gravityCenterVertical })

            add(textView {
                textSize = 13F
                textResource = R.string.total
                textColorResource = R.color.color909090
                compoundDrawablePadding = dp(3)
                setCompoundDrawables(end = R.drawable.ic_right_arrow)
                onClick { presenter.visitAlbumList(colleges[0]) }
            }, lParams { gravity = gravityEndCenter })
        }, lParams(matchParent))

        repeat(3) {
            lessonArrays[it] = add(view(::LessonHotspot) {
                click { presenter.visitAlbumDetail(this) }
            }, lParams(matchParent))
        }
    }

    //策略班专区
    private val lectureArrays = arrayOfNulls<LessonHotspot>(3)
    private val lectureZone = verticalLayout {

        //策略班专区
        add(frameLayout {
            setBackgroundResource(R.drawable.bg_white_4)
            topPadding = dp(10)
            add(textView {
                textSize = 15F
                textResource = R.string.lecture_zone
                setTypeface(typeface, Typeface.BOLD)
                textColorResource = R.color.mine_shaft
                setCompoundDrawables(end = R.drawable.ic_lecture_hot)
                drawable_padding = 6
            }, lParams {
                marginStart = dp(10)
            })

            subtitleV = textView {
                textSize = 13F
                textResource = R.string.look_more
                textColorResource = R.color.color909090
                setCompoundDrawables(end = R.mipmap.icon_right_arrow_gray)
                onClick { presenter.visitLectureList() }
            }
            add(subtitleV, lParams {
                marginEnd = dp(10)
                topMargin = dp(2)
                gravity = gravityEnd
            })

            add(recyclerView {
                clipToPadding = false
                adapter = lectureEntryAdapter

                horizontalPadding = dp(12)
                isHorizontalScrollBarEnabled = false

                layoutManager = verticalLayoutManager()
                addItemDecoration(LinearDivider(dp(15)))

            }, lParams(matchParent) {
                topMargin = dp(30)
                bottomMargin = dp(15)
            })
        }, lParams(matchParent))

    }
    private val weekBroadcast =
        LayoutInflater.from(ctx).inflate(R.layout.activity_home_week_broadcast, null)

    fun weekBroadcastUI() {
        var weekBroadcastRv = weekBroadcast?.findViewById<RecyclerView>(R.id.rv_week_broadcast_list)


        //每周一播
        val mLayoutManager = LinearLayoutManager(ctx, LinearLayoutManager.HORIZONTAL, false)
        weekBroadcastRv?.layoutManager = mLayoutManager
        weekBroadcastRv?.adapter = weekBroadcastAdapter
        weekBroadcastRv?.addItemDecoration(LinearDivider(dp2px(10f)))
    }

    private fun weekBroadcast(weekEntity: WeekEntity) {
        weekBroadcastAdapter.notifyDataSetChanged()
        var dragRecyclerview = weekBroadcast?.findViewById<DragContainer>(R.id.drag_recycler_view)
        var clNotice = weekBroadcast?.findViewById<ConstraintLayout>(R.id.cl_week_broadcast_notice)

        var weeColumnTitle = weekBroadcast?.findViewById<TextView>(R.id.tv_week_columnTitle)
        var weekColumnSubtitle = weekBroadcast?.findViewById<TextView>(R.id.tv_week_broadcast_time)
        var noticeName = weekBroadcast?.findViewById<TextView>(R.id.tv_week_broadcast_notice_name)
        var noticeTime = weekBroadcast?.findViewById<TextView>(R.id.tv_week_broadcast_notice_time)
        var startTime = weekBroadcast?.findViewById<TextView>(R.id.tv_week_broadcast_startTime)
        var reservation = weekBroadcast?.findViewById<TextView>(R.id.tv_reservation)
        var remind = weekBroadcast?.findViewById<LinearLayout>(R.id.ll_home_week_remind)
        var noticeLiveCoverImg2 =
            weekBroadcast?.findViewById<ImageView>(R.id.img_week_broadcast_notice)
        var noticeDetails =
            weekBroadcast?.findViewById<TextView>(R.id.tv_week_broadcast_notice_details)
        dragRecyclerview?.setDragListener(this)
        //1 已购买  0 未购买
      if (weekEntity.weeklyLiveColumn.purchaseStatus=="1"){
          reservation?.setBackgroundResource(R.drawable.shape_solid_ffd4d4d4_r18)
          reservation?.text = "已预约"
      }else{
          reservation?.text = "去预约"
          reservation?.setBackgroundResource(R.drawable.shape_solid_ffffac21_r18)
      }
        reservation?.setOnClickListener {
            presenter.visitWeekDetail(weekEntity.weeklyLiveColumn.columnDescUrl)
        }
        weeColumnTitle?.text = weekEntity.weeklyLiveColumn.columnTitle
        weekColumnSubtitle?.text = weekEntity.weeklyLiveColumn.columnSubtitle
        remind?.setOnClickListener {
            presenter.visitWeekRemind()

        }
        if (weekEntity.weeklyLiveColumn.liveList.isNotEmpty()) {
            println("fffffffffffffffffff"+weekEntity.weeklyLiveColumn.liveList[0])
            println("fffffffffffffffffffaaaa"+weekEntity.weeklyLiveColumn.liveList[0].liveStartTime)
            startTime?.text = DateUtils.liveShowTime1(weekEntity.weeklyLiveColumn.liveList[0].liveStartTime)
            val notice = weekEntity.weeklyLiveColumn.liveList[0]
            clNotice?.setOnClickListener {
                presenter.visitOneWeekDetail(notice)
            }
            noticeName?.text = notice.liveTitle
            noticeTime?.text = "时间: " + notice.liveTime
            noticeLiveCoverImg2?.let {
                Glide.with(ctx).load(AppUtil.unitUrl(notice?.liveCoverImg2))
                    .transform(RoundedCorners(3.dp)).placeholder(R.mipmap.icon_default_short)
                    .error(R.mipmap.icon_default_short).into(it)
            }
            //01234  已下架   已结束  可会看  可预约 直播中
            when (notice.liveStatus) {
                0 -> {
                    noticeDetails?.text = "已下架"
                    noticeDetails?.setCompoundDrawablesWithIntrinsicBounds(
                        null, null, null, null
                    )
                    noticeDetails?.setBackgroundResource(R.drawable.shape_solid_ffd4d4d4_r18)
                    noticeDetails?.setTextColor(Color.parseColor("#FFFFFF"));
                }

                1 -> {
                    noticeDetails?.text = "已结束"
                    noticeDetails?.setCompoundDrawablesWithIntrinsicBounds(
                        null, null, null, null
                    )
                    noticeDetails?.setBackgroundResource(R.drawable.shape_solid_ffd4d4d4_r18)
                    noticeDetails?.setTextColor(Color.parseColor("#FFFFFF"));
                }

                2 -> {
                    noticeDetails?.text = "回看"
                    noticeDetails?.setCompoundDrawablesWithIntrinsicBounds(
                        null,
                        null,
                        ctx.resources.getDrawable(R.drawable.icon_home_week_play, null),
                        null
                    )
                    noticeDetails?.setBackgroundResource(R.drawable.shape_radius3_stroke_d7d7d7)
                    //6、设置颜色
                    noticeDetails?.setTextColor(Color.parseColor("#333333"));
                }

                3 -> {
                    noticeDetails?.text = "预告详情"
                    noticeDetails?.setCompoundDrawablesWithIntrinsicBounds(
                        null, null, null, null
                    )
                    noticeDetails?.setBackgroundResource(R.drawable.shape_radius3_stroke_d7d7d7)
                    noticeDetails?.setTextColor(Color.parseColor("#333333"));
                }

                4 -> {
                    noticeDetails?.text = "直播中"
                    noticeDetails?.setCompoundDrawablesWithIntrinsicBounds(
                        null,
                        null,
                        ctx.resources.getDrawable(R.mipmap.icon_home_week_zhibo, null),
                        null
                    );
                    noticeDetails?.setBackgroundResource(R.drawable.shape_stroke_ffffac21_r18)

                    //6、设置颜色
                    noticeDetails?.setTextColor(Color.parseColor("#FFAC21"));
                }
            }
        }
    }


    private val freeCover1 = imageView {
        contentDescription = null
        scaleType = ImageView.ScaleType.CENTER_CROP
        onClick { presenter.visitAlbumList(colleges[4]) }
    }
    private val lectureZoneMore = textView {

        //策略班专区

        textSize = 13F
        textResource = R.string.look_more
        textColorResource = R.color.color909090
        setCompoundDrawables(end = R.mipmap.icon_right_arrow_gray)
        onClick { presenter.visitLectureList() }

//            if (teachCount == 0){
//                visibility = View.GONE
//            }else{
//                visibility = View.VISIBLE
//            }
    }

    //讲书专栏
    private val InterperBook = verticalLayout {
        //策略班专区
        add(frameLayout {
            setBackgroundResource(R.drawable.bg_fef3e1_4)
            topPadding = dp(10)
            add(textView {
                textSize = 15F
                textResource = R.string.InterperBook_title
                setTypeface(typeface, Typeface.BOLD)
                textColorResource = R.color.mine_shaft
            }, lParams {
                marginStart = dp(10)
            })

            add(textView {
                textSize = 13F
                textResource = R.string.look_more
                textColorResource = R.color.color909090
                setCompoundDrawables(end = R.mipmap.icon_right_arrow_gray)
                onClick { presenter.visitInterperBookList() }
            }, lParams {
                marginEnd = dp(10)
                topMargin = dp(2)
                gravity = gravityEnd
            })
            add(recyclerView {
                clipToPadding = false
                adapter = homeInterperBookAdapter

                horizontalPadding = dp(12)
                isHorizontalScrollBarEnabled = false
                layoutManager = verticalLayoutManager()
                addItemDecoration(LinearDivider(dp(15)))

            }, lParams(matchParent) {
                topMargin = dp(30)
                bottomMargin = dp(15)
            })
        }, lParams(matchParent))

    }

    //咨询师
    private val counselorList = verticalLayout {

        add(frameLayout {
            verticalPadding = dp(10)
            setBackgroundResource(R.drawable.bg_white_4)

            add(textView {
                textSize = 15F
                textResource = R.string.consultant
                setTypeface(typeface, Typeface.BOLD)
                textColorResource = R.color.mine_shaft
            }, lParams { marginStart = dp(10) })

            add(textView {
                textSize = 13F
                textResource = R.string.look_more
                textColorResource = R.color.color909090
                setCompoundDrawables(end = R.mipmap.icon_right_arrow_gray)
                onClick { presenter.visitConsultantList() }
            }, lParams {
                marginEnd = dp(10)
                topMargin = dp(2)
                gravity = gravityEnd
            })

            add(recyclerView {
                clipToPadding = false
                adapter = consultantAdapter
                horizontalPadding = dp(10)
                isHorizontalScrollBarEnabled = false
                layoutManager = horizontalLayoutManager()
                addItemDecoration(LinearDivider(dp(10)))
            }, lParams(matchParent) { topMargin = dp(30) })
        }, lParams(matchParent, dp(196)))
    }

    //榜单-直播
    private val liveArrays = arrayOfNulls<LiveHotspot>(3)
    private val liveHotspot = verticalLayout {
        padding = dp(10)
        setBackgroundResource(R.drawable.bg_live_top3)

        add(frameLayout {
            add(textView {
                textSize = 14F
                textResource = R.string.hotlive_top3
                setTypeface(typeface, Typeface.BOLD)
                textColorResource = R.color.colorFFAC21
            }, lParams { gravity = gravityCenterVertical })

            add(textView {
                textSize = 13F
                textResource = R.string.total
                textColorResource = R.color.color909090
                compoundDrawablePadding = dp(3)
                setCompoundDrawables(end = R.drawable.ic_right_arrow)
                onClick { presenter.visitAlbumList(colleges[5]) }
            }, lParams { gravity = gravityEndCenter })
        }, lParams(matchParent))

        repeat(3) {
            liveArrays[it] = add(view(::LiveHotspot) {
                click { presenter.visitLiveDetail(this?.columnId) }
            }, lParams(matchParent))
        }
    }

    private val freeCover = imageView {
        contentDescription = null
        scaleType = ImageView.ScaleType.CENTER_CROP
        onClick { presenter.visitAlbumList(colleges[4]) }
    }

    private val mainUI = verticalLayout {
        add(vBanner, lParams(matchParent, dp(140)))
        //四大学院
        add(space(), lParams(height = dp(10)))
        add(horizontalLayout {
            setBackgroundResource(R.drawable.bg_white_4)

            val texts = intArrayOf(
                R.string.skill_college,
                R.string.manage_college,
                R.string.market_college,
                R.string.data_college
            )
            val drawables = intArrayOf(
                R.drawable.ic_skill,
                R.drawable.ic_management,
                R.drawable.ic_marketing,
                R.drawable.ic_data
            )
            repeat(4) { index ->
                add(textView {
                    textSize = 12F
                    gravity = gravityCenterHorizontal
                    textColorResource = R.color.mine_shaft
                    compoundDrawablePadding = dp(5)
                    textResource = texts[index]
                    setCompoundDrawables(top = drawables[index])
                    onClick { presenter.visitAlbumList(colleges[index]) }
                }, lParams(0, wrapContent, gravityCenterVertical, 1F))
            }
        }, lParams(matchParent, dp(86)))
        //每周一播
        add(weekBroadcast, lParams(matchParent) { topMargin = dp(10) })
        //讲书专栏
        add(InterperBook, lParams(matchParent) { topMargin = dp(10) })
        //策略报名专区
        add(lectureZone, lParams(matchParent) { topMargin = dp(10) })
        //直播上新
        add(liveShow, lParams(matchParent) { topMargin = dp(10) })
        //课程预告
        add(lessonShow, lParams(matchParent) { topMargin = dp(10) })
        add(topicLive, lParams(matchParent) { topMargin = dp(10) })
        //最新课程
        add(space(), lParams(height = dp(10)))
        add(frameLayout {
            padding = dp(10)
            setBackgroundResource(R.drawable.bg_white_4)

            add(textView {
                textSize = 15F
                textResource = R.string.new_course
                setTypeface(typeface, Typeface.BOLD)
                textColorResource = R.color.mine_shaft
            }, lParams())

            add(recyclerView {
                adapter = albumAdapter
                isNestedScrollingEnabled = false
                layoutManager = verticalLayoutManager()
                addItemDecoration(LinearDivider(dp(8)))
            }, lParams(matchParent) { topMargin = dp(30) })
        }, lParams(matchParent, dp(435)))

        //榜单
        add(space(), lParams(height = dp(10)))
        add(frameLayout {
            topPadding = dp(10)
            setBackgroundResource(R.drawable.bg_white_4)

            add(textView {
                textSize = 15F
                textResource = R.string.top_list
                setTypeface(typeface, Typeface.BOLD)
                textColorResource = R.color.mine_shaft
            }, lParams { marginStart = dp(10) })

            add(horizontalLayout {
                add(lessonHotspot, lParams(dp(210)))
                add(liveHotspot, lParams(dp(210)) { startMargin = dp(10) })
            }.wrapInHorizontalScrollView {
                clipToPadding = false
                horizontalPadding = dp(10)
                isHorizontalScrollBarEnabled = false
            }, lParams { topMargin = dp(30) })
        }, lParams(matchParent, dp(314)))

        //免费专区
        add(space(), lParams(height = dp(10)))
        add(frameLayout {
            padding = dp(10)
            setBackgroundResource(R.drawable.bg_white_4)

            add(textView {
                textSize = 15F
                textResource = R.string.free_area
                setTypeface(typeface, Typeface.BOLD)
                textColorResource = R.color.mine_shaft
            }, lParams())

            addView(freeCover, lParams(matchParent, dp(118)) { topMargin = dp(30) })
        }, lParams(matchParent, dp(168)))

        //热门知识点
        add(space(), lParams(height = dp(10)))
        add(frameLayout {
            verticalPadding = dp(10)
            setBackgroundResource(R.drawable.bg_white_4)

            add(textView {
                textSize = 15F
                textResource = R.string.hot_knowledge_points
                setTypeface(typeface, Typeface.BOLD)
                textColorResource = R.color.mine_shaft
            }, lParams { marginStart = dp(10) })

            add(textView {
                textSize = 13F
                textResource = R.string.look_more
                textColorResource = R.color.color909090
                setCompoundDrawables(end = R.mipmap.icon_right_arrow_gray)
                onClick { presenter.visitHotspot() }
            }, lParams {
                marginEnd = dp(10)
                topMargin = dp(2)
                gravity = gravityEnd
            })

            add(recyclerView {
                clipToPadding = false
                adapter = hotspotAdapter
                horizontalPadding = dp(10)
                isHorizontalScrollBarEnabled = false
                layoutManager = horizontalLayoutManager()
                addItemDecoration(LinearDivider(dp(10)))
            }, lParams(matchParent) { topMargin = dp(30) })
        }, lParams(matchParent, dp(196)))

        //咨询案例
        add(space(), lParams(height = dp(10)))
        add(frameLayout {
            verticalPadding = dp(10)
            setBackgroundResource(R.drawable.bg_white_4)

            add(textView {
                textSize = 15F
                textResource = R.string.consult_case
                setTypeface(typeface, Typeface.BOLD)
                textColorResource = R.color.mine_shaft
            }, lParams { marginStart = dp(10) })

            add(textView {
                textSize = 13F
                textResource = R.string.look_more
                textColorResource = R.color.color909090
                setCompoundDrawables(end = R.mipmap.icon_right_arrow_gray)
                onClick { presenter.visitCaseList() }
            }, lParams {
                marginEnd = dp(10)
                topMargin = dp(2)
                gravity = gravityEnd
            })

            add(recyclerView {
                clipToPadding = false
                adapter = caseAdapter
                horizontalPadding = dp(10)
                isHorizontalScrollBarEnabled = false
                layoutManager = horizontalLayoutManager()
                addItemDecoration(LinearDivider(dp(10)))
            }, lParams(matchParent) { topMargin = dp(30) })
        }, lParams(matchParent, dp(196)))

        //咨询师
        add(space(), lParams(height = dp(10)))
        add(counselorList, lParams(matchParent) { topMargin = dp(10) })
//        add(frameLayout {
//            verticalPadding = dp(10)
//            setBackgroundResource(R.drawable.bg_white_4)
//
//            add(textView {
//                textSize = 15F
//                textResource = R.string.consultant
//                setTypeface(typeface, Typeface.BOLD)
//                textColorResource = R.color.mine_shaft
//            }, lParams { marginStart = dp(10) })
//
//            add(textView {
//                textSize = 13F
//                textResource = R.string.look_more
//                textColorResource = R.color.color909090
//                setCompoundDrawables(end = R.mipmap.icon_right_arrow_gray)
//                onClick { presenter.visitConsultantList() }
//            }, lParams {
//                marginEnd = dp(10)
//                topMargin = dp(2)
//                gravity = gravityEnd
//            })
//
//            add(recyclerView {
//                clipToPadding = false
//                adapter = consultantAdapter
//                horizontalPadding = dp(10)
//                isHorizontalScrollBarEnabled = false
//                layoutManager = horizontalLayoutManager()
//                addItemDecoration(LinearDivider(dp(10)))
//            }, lParams(matchParent) { topMargin = dp(30) })
//        }, lParams(matchParent, dp(196)))
        add(space(), lParams(height = dp(10)))
    }

    private val placeholder = view(::ShimmerFrameLayout) {
        add(imageView {
            corner = dp(10F)
            imageResource = R.mipmap.icon_default_banner
        }, lParams(matchParent, dp(140)))
        add(horizontalLayout {
            setBackgroundResource(R.drawable.bg_white_4)

            repeat(4) {
                add(verticalLayout {
                    add(frameLayout {
                        backgroundColor = color(R.color.colorECECEC)
                    }, lParams(dp(44), dp(44)) { gravity = gravityCenterHorizontal })
                    add(space(), lParams(height = dp(5)))
                    add(frameLayout {
                        backgroundColor = color(R.color.colorECECEC)
                    }, lParams(dp(44), dp(12)) { gravity = gravityCenterHorizontal })
                }, lParams(0, wrapContent, gravityCenter, 1F))
            }
        }, lParams(matchParent, dp(86)) { topMargin = dp(150) })
        add(verticalLayout {
            setPaddingDp(top = 10, bottom = 10)
            setBackgroundResource(R.drawable.bg_white_4)
            add(frameLayout {
                backgroundColor = color(R.color.colorECECEC)
            }, lParams(dp(100), dp(20)))

            repeat(2) {
                add(space(), lParams(height = dp(8)))
                add(frameLayout {
                    horizontalPadding = dp(10)
                    add(frameLayout {
                        backgroundColor = color(R.color.colorECECEC)
                    }, lParams(matchParent, dp(15)) {
                        topMargin = dp(14)
                        marginEnd = dp(110)
                    })
                    add(frameLayout {
                        backgroundColor = color(R.color.colorECECEC)
                    }, lParams(dp(100), dp(15)) {
                        gravity = gravityBottom
                        bottomMargin = dp(14)
                    })
                    add(frameLayout {
                        backgroundColor = color(R.color.colorECECEC)
                    }, lParams(dp(100), matchParent) { gravity = gravityEnd })
                }, lParams(matchParent, dp(75)))
            }

        }, lParams(matchParent) { topMargin = dp(246) })

        add(verticalLayout {
            padding = dp(10)
            setBackgroundResource(R.drawable.bg_white_4)

            add(frameLayout {
                backgroundColor = color(R.color.colorECECEC)
            }, lParams(dp(100), dp(15)))
            repeat(2) {
                add(space(), lParams(height = dp(10)))
                add(frameLayout {
                    add(frameLayout {
                        backgroundColor = color(R.color.colorECECEC)
                    }, lParams(dp(66), matchParent))
                    add(frameLayout {
                        backgroundColor = color(R.color.colorECECEC)
                    }, lParams(matchParent, dp(12)) {
                        topMargin = dp(4)
                        marginStart = dp(76)
                    })
                    add(frameLayout {
                        backgroundColor = color(R.color.colorECECEC)
                    }, lParams(dp(100), dp(12)) {
                        topMargin = dp(26)
                        marginStart = dp(76)
                    })
                    add(frameLayout {
                        backgroundColor = color(R.color.colorECECEC)
                    }, lParams(dp(100), dp(12)) {
                        topMargin = dp(48)
                        marginStart = dp(76)
                    })
                    add(frameLayout {
                        backgroundColor = color(R.color.colorECECEC)
                    }, lParams(matchParent, dp(12)) {
                        topMargin = dp(70)
                        marginStart = dp(76)
                    })
                }, lParams(matchParent, dp(86)))
            }
        }, lParams(matchParent) { topMargin = dp(468) })
    }

    private val contentRv = recyclerView {
        isVerticalScrollBarEnabled = false
        layoutManager = verticalLayoutManager()
        suppressLayout(true)
        adapter = object : SingleItemAdapter(placeholder) {
            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                (holder.itemView as ShimmerFrameLayout).startShimmer()
            }
        }
    }

    override val root: View
        get() = view(::SmartRefreshLayout) {
            setEnableOverScrollBounce(true)
            setEnableOverScrollDrag(true)
            horizontalPadding = dp(12)
            setOnRefreshListener { presenter.getData() }
            setRefreshHeader(ClassicsHeader(ctx).also { it.setAccentColorId(R.color.color909090) })

            add(contentRv, ViewGroup.LayoutParams(matchParent, matchParent))
        }


    private var isLoadAnim = true
    fun updateBaseUI(data: HomeData) {
        if (isLoadAnim) {
            contentRv.suppressLayout(false)
            contentRv.adapter = SingleItemAdapter(mainUI)
            isLoadAnim = false
        }
        vBanner.setDatas(data.bannerList)
        val liveList = mutableListOf<HomeShow>()
        val courseList = mutableListOf<HomeShow>()
        data.homeShows?.forEach {
            if (it.type == LIVE) {
                liveList.add(it)
            } else {
                courseList.add(it)
            }
        }
        if (liveList.isEmpty()) {
            liveShow.isVisible = false
        } else {
            liveShow.isVisible = true
            liveShowAdapter.submitList(liveList)
            liveShowHeader.modify(if (liveList.size > 1) "直播上新" else liveList[0].subject)
        }
        if (courseList.isEmpty()) {
            lessonShow.isVisible = false
        } else {
            lessonShow.isVisible = true
            lessonShowAdapter.submitList(courseList)
        }
        Glide.with(ctx).load(data.freeAlbumCover).placeholder(R.mipmap.icon_default_free)
            .error(R.mipmap.icon_default_free).transform(RoundedCorners(ctx.dp(5))).into(freeCover)
        albumAdapter.submitList(data.latestAlbumList?.take(4))
        hotspotAdapter.submitList(data.shortVideoList?.map { HomeGridData(it) })
        caseAdapter.submitList(data.caseList?.map { HomeGridData(it) })
//        consultantAdapter.submitList(data.counselorList)
        if (data.counselorList?.isEmpty() == true) {
            counselorList.isVisible = false
        } else {
            counselorList.isVisible = true
            consultantAdapter.submitList(data.counselorList)
        }
    }

    //更新课程榜单
    fun updateHotLessonUI(albums: List<AlbumData>) {
        for (index in lessonArrays.indices) {
            val indexView = lessonArrays[index]
            if (index < albums.size) {
                val indexAlbum = albums[index]
                indexView?.visibility = View.VISIBLE
                indexView?.bindData(indexAlbum, index)
            } else {
                indexView?.visibility = View.GONE
            }
        }
    }

    //更新直播榜单
    fun updateHotLiveUI(columns: List<LiveColumnData>) {
        for (index in liveArrays.indices) {
            val indexView = liveArrays[index]
            if (index < columns.size) {
                val indexAlbum = columns[index]
                indexView?.visibility = View.VISIBLE
                indexView?.bindData(indexAlbum, index)
            } else {
                indexView?.visibility = View.GONE
            }
        }
    }

    //更新直播专辑
    fun updateLiveTopics(topics: List<HomeLiveTopic>) {
        if (topics.isEmpty()) {
            topicLive.isVisible = false
        } else {
            topicLive.isVisible = true
            liveTopicAdapter.submitList(topics)
        }
    }

    //策略班报名专区
    fun updateLectureZone(lecture: List<LectureEntity>) {
        var hideList: ArrayList<LectureEntity> = arrayListOf() //购物车选中
        if (lecture.isNotEmpty() && lecture != null) {
            //收起显示的数据仅显示16条
            for (i in lecture.indices) {
                if (i <= 1) {
                    hideList.add(lecture[i])
                }
            }
            lectureEntryAdapter.submitList(hideList)

            if (lecture.size > 2) {
                subtitleV.visibility = View.VISIBLE
            } else {
                subtitleV.visibility = View.GONE
            }
//            subtitleV.isVisible = lecture.size>2
            lectureZone.isVisible = true


        } else {
            lectureZone.isVisible = false
        }
    }

    //讲书专栏
    fun updateInterperBook(interperBook: List<HomeInterperBook>) {
        var hideList: ArrayList<HomeInterperBook> = arrayListOf() //购物车选中
        if (interperBook.isNotEmpty() && interperBook != null) {
            //收起显示的数据仅显示16条
            for (i in interperBook.indices) {
                if (i <= 0) {
                    hideList.add(interperBook[i])
                }
            }
            homeInterperBookAdapter.submitList(interperBook)
            InterperBook.isVisible = true
        } else {
            InterperBook.isVisible = false
        }
    }

    var columnDescUrl: String? = null

    //每周一播
    fun updateWeekBroadcast(weekEntity: WeekEntity) {
        var hideList: ArrayList<WeekLive> = arrayListOf() //购物车选中
        if (weekEntity.weeklyLiveColumn != null&& weekEntity.weeklyLiveColumn.liveList.isNotEmpty()) {
            //收起显示的数据仅显示16条
            for (i in weekEntity.weeklyLiveColumn.liveList.indices) {

                if (i in (1..4)) {
                    hideList.add(weekEntity.weeklyLiveColumn.liveList[i])

                }
            }
            weekBroadcast.isVisible = true
            weekBroadcast(weekEntity)

            weekBroadcastAdapter.submitList(hideList)
            columnDescUrl = weekEntity.weeklyLiveColumn.columnDescUrl
        } else {
            weekBroadcast.isVisible = false
        }
    }

    override fun onDragEvent() {
        columnDescUrl?.let { presenter.visitWeekDetail(it) }
    }
}