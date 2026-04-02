package com.sharker.adapter

import android.graphics.Color
import android.graphics.Outline
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.core.text.buildSpannedString
import androidx.core.text.color
import androidx.core.text.inSpans
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.sharker.R
import com.sharker.bean.AVAILABLE_RESERVE
import com.sharker.bean.HomeLiveTopic
import com.sharker.bean.LIVING
import com.sharker.bean.PURCHASED
import com.sharker.util.AppUtil
import com.sharker.util.DateUtils
import com.sharker.view.RoundBackgroundSpan2
import splitties.dimensions.dp
import splitties.init.appCtx
import splitties.resources.appColor
import splitties.resources.color
import splitties.views.*
import splitties.views.dsl.core.*

/**
 * @description:
 * @author:  79120
 * @date :   2023/2/13 10:44
 */
class LiveTopicHomeAdapter(private val event: (Int) -> Unit) : ListAdapter<HomeLiveTopic, LiveTopicHomeAdapter.Vh>(HomeLiveTopic.differ) {


    inner class Vh(root: FrameLayout) : RecyclerView.ViewHolder(root) {
        private val tvTitle = root.textView {
            textSize = 15F
            textColorResource = R.color.color585858
            root.add(this, root.lParams { topMargin = dp(12) })
        }
        private val ivCover = root.imageView {
            scaleType = ImageView.ScaleType.CENTER_CROP
            root.add(this, root.lParams(matchParent, dp(90)) { topMargin = dp(40) })
        }
        private val tvAuthor = root.textView {
            textSize = 13F
            gravity = gravityCenterVertical
            startPadding = dp(10)
            textColorResource = R.color.white
            val colors = intArrayOf(color(R.color.colorAllZero), color(R.color.color66Zero), color(R.color.color99Zero))
            val drawable = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, colors)
            drawable.shape = GradientDrawable.RECTANGLE
            background = drawable
            root.add(this, root.lParams(matchParent, dp(27)) { topMargin = dp(103) })
        }
        private val tvReserve = root.textView {
            textSize = 14F
            text = "去预约"
            gravity = gravityCenter
            textColorResource = R.color.white
            clipToOutline = true
            outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(p0: View, p1: Outline) {
                    p1.setRoundRect(0, 0, p0.width, p0.height, dp(16F))
                }
            }
            root.add(this, root.lParams(dp(78), dp(32)) {
                topMargin = dp(142)
                gravity = gravityEnd
            })
        }
        private val tvSubtitle = root.textView {
            textSize = 13F
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            textColorResource = R.color.color4C4C4C
            root.add(this, root.lParams(dp(200)) { topMargin = dp(138) })
        }
        private val tvTags = root.textView {
            maxLines = 1
            maxWidth = dp(240)
            textColorResource = R.color.color646B9D
            textSize = 12F
            root.add(this, root.lParams { topMargin = dp(160) })
        }
        private var columnId: Int? = null

        init {
            itemView.onClick { columnId?.let(event) }
        }

        fun setItemDataId(id: Int) {
            columnId = id
        }

        fun setTitleWithTime(title: String, time: String?) {
            val liveStartTime = DateUtils.liveShowTime(time)
            tvTitle.text = if (liveStartTime.isNullOrEmpty()) {
                title
            } else {
                "$title • $liveStartTime"
            }
        }

        fun setSubtitleWithDataCount(subtitle: String?, totalCount: String, finishCount: String) {
            tvSubtitle.text = buildSpannedString {
                if (!subtitle.isNullOrEmpty()) {
                    append(subtitle).append("  ")
                }
                append("共").append(totalCount).append("堂课/已学习")
                color(appColor(R.color.main_color)) { append(finishCount) }
                append("堂课")
            }
        }

        fun setAuthorInfo(author: String) {
            tvAuthor.text = author
        }

        fun inflaterImage(cover: String) {
            Glide.with(appCtx).load(cover)
                .error(R.mipmap.icon_default_ad)
                .transform(RoundedCorners(appCtx.dp(2)))
                .into(ivCover)
        }

        fun addTags(tags: List<String>) {
            tvTags.setText(buildSpannedString {
                var currentWidth = 0
                for (txt in tags) {
                    val span = RoundBackgroundSpan2(appCtx.dp(3F), appCtx.dp(5), appCtx.color(R.color.colorEFF1FF))
                    val size = span.getSize(tvTags.paint, txt, 0, txt.length, null)
                    if (currentWidth + size <= tvTags.maxWidth) {
                        inSpans(span) { append(txt) }
                        currentWidth += size
                    } else {
                        break
                    }
                }
            }, TextView.BufferType.SPANNABLE)
        }

        fun setPlayState(columnStatus: Int, purchaseStatus: Int) {
            when (columnStatus) {
                AVAILABLE_RESERVE -> when (purchaseStatus) {
                    PURCHASED -> {
                        tvReserve.textResource = R.string.reserved
                        tvReserve.textColorResource = R.color.mine_shaft
                        tvReserve.backgroundColor = appColor(R.color.colorF2F2F2)
                    }
                    else -> {
                        tvReserve.textResource = R.string.to_reserve
                        tvReserve.setTextColor(Color.WHITE)
                        tvReserve.backgroundColor = appColor(R.color.colorFFAC21)
                    }
                }
                LIVING -> {
                    tvReserve.textResource = R.string.living
                    tvReserve.setTextColor(Color.WHITE)
                    tvReserve.backgroundColor = appColor(R.color.main_color)
                }
                else -> {
                    tvReserve.textResource = R.string.finished
                    tvReserve.textColorResource = R.color.mine_shaft
                    tvReserve.backgroundColor = appColor(R.color.colorF2F2F2)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(parent.frameLayout {
            layoutParams = ViewGroup.LayoutParams(matchParent, dp(190))
        })
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val item = getItem(position)
        holder.apply {
            addTags(item.tag)
            setAuthorInfo(item.owner)
            setItemDataId(item.columnId)
            setTitleWithTime(item.title, item.columnStartTime)
            inflaterImage(AppUtil.unitUrl(item.cover))
            setPlayState(item.columnStatus, item.purchaseStatus)
            setSubtitleWithDataCount(item.about, item.liveTotalCount.toString(), item.liveFinishCount.toString())
        }
    }

    override fun onBindViewHolder(holder: Vh, position: Int, payloads: MutableList<Any>) {
        if (payloads.isEmpty()) {
            onBindViewHolder(holder, position)
        } else {
            val item = getItem(position)
            val differs = payloads[0] as List<*>
            differs.forEach {
                when (it as? Int) {
                    HomeLiveTopic.DifferTitle -> {
                        holder.setTitleWithTime(item.title, item.columnStartTime)
                    }
                    HomeLiveTopic.DifferCover -> {
                        holder.inflaterImage(AppUtil.unitUrl(item.cover))
                    }
                    HomeLiveTopic.DifferSubtitle -> {
                        holder.setSubtitleWithDataCount(item.about, item.liveTotalCount.toString(), item.liveFinishCount.toString())
                    }
                    HomeLiveTopic.DifferLiveStatus -> {
                        holder.setPlayState(item.columnStatus, item.purchaseStatus)
                    }
                    HomeLiveTopic.DifferTags -> {
                        holder.addTags(item.tag)
                    }
                }
            }
        }
    }
}