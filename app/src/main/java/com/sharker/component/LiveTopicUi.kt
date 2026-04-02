package com.sharker.component

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.ImageView
import androidx.core.text.buildSpannedString
import androidx.core.text.inSpans
import androidx.core.view.isVisible
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.google.android.material.appbar.AppBarLayout.LayoutParams.*
import com.sharker.R
import com.sharker.adapter.ViewPager2TabAdapter
import com.sharker.bean.AVAILABLE_RESERVE
import com.sharker.bean.LIVING
import com.sharker.util.NumberUtils
import com.sharker.util.ViewPager2Helper.bind
import com.sharker.view.ChoosePayTypeDialog
import com.sharker.view.CountdownView
import com.sharker.view.RoundBackgroundSpan
import com.sharker.view.TitleBar
import com.sharker.viewmodel.LiveTopicViewModel
import net.lucode.hackware.magicindicator.MagicIndicator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.CommonNavigator
import splitties.dimensions.dp
import splitties.resources.color
import splitties.resources.drawable
import splitties.views.*
import splitties.views.dsl.constraintlayout.*
import splitties.views.dsl.core.*

/**
 * @description:
 * @author:  79120
 * @date :   2023/2/7 10:53
 */
class LiveTopicUi(override val ctx: Context, private val presenter: ILiveTopicPresenter) : Ui {
    private val coverIv = imageView {
        scaleType = ImageView.ScaleType.CENTER_CROP
    }

    private val tvPrice = textView {
        textSize = 15F
        gravity = gravityCenter
        textColorResource = R.color.white
        backgroundColor = color(R.color.colorFF5743)
        onClick {
         var long= it.tag as Long ;
            if (long ==0L){
                presenter.zeroDollarsPay()
            }else{
                val dialog = ChoosePayTypeDialog(ctx)
                dialog.setAliPaySelected {
                    presenter.pay("alipay_APP")
                    dialog.dismiss()
                }.setWxPaySelected {
                    presenter.pay("wxPay_APP")
                    dialog.dismiss()
                }.show()
            }

        }
    }

    private val tvNum = textView {
        text = "--人已预约"
        textSize = 14F
        horizontalPadding = dp(9)
        gravity = gravityCenterVertical
        textColorResource = R.color.white
        setBackgroundResource(R.drawable.bg_ff654f_20)
    }

    private val tvCount = textView {
        textSize = 14F
        textColorResource = R.color.white
    }

    private val tvDown = view(::CountdownView) {
        backgroundColor = Color.BLACK
        setTextColor(Color.WHITE)
        textSize = 13F
        gravity = gravityCenterVertical
        horizontalPadding = dp(15)
        setCountText { day, hour, minute, second ->
            buildSpannedString {
                append("倒计时")
                inSpans(RoundBackgroundSpan(dp(2), dp(5))) { append(day) }
                append("天")
                inSpans(RoundBackgroundSpan(dp(2), dp(5))) { append(hour) }
                append("时")
                inSpans(RoundBackgroundSpan(dp(2), dp(5))) { append(minute) }
                append("分")
                inSpans(RoundBackgroundSpan(dp(2), dp(5))) { append(second) }
                append("秒")
            }
        }
    }

    private val viewPager = view(::ViewPager2) {
        orientation = ViewPager2.ORIENTATION_HORIZONTAL
        adapter = presenter.generateFragmentAdapter()
    }

    override val root: View
        get() = constraintLayout {
            @Suppress("DEPRECATION") val topBar = view(::TitleBar) {
                setNavigationIcon(drawable(R.drawable.ic_back))
                setTitle("直播详情")
                setNavigationOnClickListener { presenter.onBackPressed() }
                add(imageView {
                    imageResource = R.drawable.ic_share
                    onClick { presenter.share() }
                }, lParams {
                    gravity = gravityEndCenter
                })
            }
            add(topBar, lParams(height = wrapContent) {
                startOfParent()
                endOfParent()
                topOfParent()
            })

            add(coverIv, lParams(height = dp(220)) {
                startOfParent()
                endOfParent()
                below(topBar)
            })
            add(frameLayout {
                val colors = intArrayOf(color(R.color.colorAllZero), color(R.color.color66Zero), color(R.color.color99Zero))
                val drawable = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, colors)
                drawable.shape = GradientDrawable.RECTANGLE
                background = drawable
            }, lParams(height = dp(52)) {
                startOfParent()
                endOfParent()
                bottomToBottomOf(coverIv)
            })
            add(tvNum, lParams(wrapContent, dp(32)) {
                startOfParent(dp(20))
                bottomToBottomOf(coverIv, dp(20))
            })
            add(tvCount, lParams(wrapContent, wrapContent) {
                endOfParent(dp(15))
                bottomToBottomOf(coverIv, dp(20))
            })
            add(tvPrice, lParams(height = dp(48)) {
                startOfParent()
                endOfParent()
                bottomOfParent()
            })
            add(tvDown, lParams(height = dp(40)) {
                startOfParent()
                endOfParent()
                below(coverIv)
            })
            val indicator = view(::MagicIndicator) {
                navigator = CommonNavigator(ctx).also {
                    it.isAdjustMode = true
                    it.adapter = ViewPager2TabAdapter(listOf("直播介绍", "课程选集")) { position ->
                        viewPager.currentItem = position
                    }
                }
                horizontalPadding = dp(12)
                backgroundColor = Color.WHITE
            }
            add(indicator, lParams(height = dp(40)) {
                startOfParent()
                endOfParent()
                below(tvDown)
            })
            add(viewPager, lParams {
                startOfParent()
                endOfParent()
                above(tvPrice)
                below(indicator)
            })
            indicator.bind(viewPager)
            add(imageView {
                alpha = 0.4F
                imageResource = R.mipmap.shadows_topbar
            }, lParams(height = dp(5)) {
                startOfParent()
                endOfParent()
                below(indicator)
            })
        }

    fun updateDataUi(data: LiveTopicViewModel.LiveTopicProcessed) {
        tvNum.text = String.format("%d人已预约", data.purchasedNum)
        tvCount.text = String.format("共%d堂课  已开课%d堂", data.courseItemCount, data.courseOpenedCount)
        if (data.purchasedState) {
            updateLivingStateAfterPurchased(data.metaState == LIVING)
        } else {
            tvPrice.tag=data.price.toLong()
            tvPrice.text = String.format("￥%s  立即预约", NumberUtils.changeF2Y(data.price.toLong()))
        }
        Glide.with(ctx).load(data.cover)
            .error(R.mipmap.icon_default_banner)
            .into(coverIv)
        if (data.metaState == AVAILABLE_RESERVE && data.startTime > System.currentTimeMillis()) {
            tvDown.isVisible = true
            tvDown.setBaseTimeMills(data.startTime)
        } else {
            tvDown.isVisible = false
        }
        if (data.metaState == LIVING) {
            viewPager.currentItem = 1
        }
    }

    fun updateLivingStateAfterPurchased(living: Boolean) {
        if (living) {
            tvPrice.isVisible = false
        } else {
            tvPrice.isVisible = true
            tvPrice.isEnabled = false
            tvPrice.text = "已预约"
            tvPrice.backgroundColor = ctx.color(R.color.colorDDDDDD)
        }
    }
}