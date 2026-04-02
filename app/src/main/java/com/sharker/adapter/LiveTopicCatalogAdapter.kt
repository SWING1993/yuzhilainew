package com.sharker.adapter

import android.graphics.Color
import android.graphics.Outline
import android.graphics.Typeface
import android.graphics.drawable.Animatable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.sharker.R
import com.sharker.bean.*
import splitties.dimensions.dp
import splitties.resources.appColor
import splitties.resources.color
import splitties.views.*
import splitties.views.dsl.core.*

/**
 * @description:
 * @author:  79120
 * @date :   2023/2/9 17:56
 */
class LiveTopicCatalogAdapter(private val event: (LiveItem) -> Unit) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val mData: MutableList<Section<LiveItem>> = mutableListOf()

    inner class VhContent(root: FrameLayout) : RecyclerView.ViewHolder(root) {
        private var currentData: LiveItem? = null
        private val tvTitle = root.textView {
            textSize = 14F
            textColorResource = R.color.mine_shaft
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
        private val tvTime = root.textView {
            textSize = 14F
            textColorResource = R.color.mine_shaft
        }
        private val tvPlay = root.textView {
            text = "播放"
            textSize = 14F
            gravity = gravityCenterVertical
            horizontalPadding = dp(15)
            clipToOutline = true
            outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(p0: View, p1: Outline) {
                    p1.setRoundRect(0, 0, p0.width, p0.height, dp(13F))
                }
            }
            textColorResource = R.color.white
            compoundDrawablePadding = dp(5)
            setCompoundDrawables(end = R.drawable.ic_playback_white)
        }

        private val tvLookPlay = root.textView {
            textSize = 11F
            isVisible = false
            text = "可回看"
            gravity = gravityCenter
            textColorResource = R.color.color666666
            background = GradientDrawable().apply {
                setStroke(1, color(R.color.color909090))
                cornerRadii = FloatArray(8) { dp(4F) }
            }
        }
        private val tvLearned = root.textView {
            text = "已学习"
            textSize = 13F
            gravity = gravityCenter
            textColorResource = R.color.colorF66C5E
            background = GradientDrawable().apply {
                setColor(color(R.color.colorFFDEDA))
                cornerRadii = FloatArray(8) { if (it < 4) 0F else dp(4F) }
            }
        }
        private val tvLiving = root.textView {
            text = "直播中"
            textSize = 11F
            isVisible = false
            textColorResource = R.color.white
            horizontalPadding = dp(5)
            background = GradientDrawable().apply {
                setColor(color(R.color.colorFFAC21))
                cornerRadii = FloatArray(8) { dp(4F) }
            }
            setCompoundDrawables(start = R.drawable.animator_living_jump)
        }
        private val tvState = root.textView {
            textSize = 11F
            isVisible = false
            text = "已结束"
            gravity = gravityCenter
            textColorResource = R.color.color666666
            background = GradientDrawable().apply {
                setStroke(1, color(R.color.color909090))
                cornerRadii = FloatArray(8) { dp(4F) }
            }
        }

        init {
            root.onClick { currentData?.let(event) }
            root.add(tvTitle, root.lParams {
                topMargin = root.dp(10)
                startMargin = root.dp(15)
                endMargin = root.dp(90)
            })
            root.add(root.horizontalLayout {
                add(tvLookPlay, lParams(dp(40), dp(15)) { endMargin = dp(10) })
                add(tvState, lParams(dp(40), dp(15)) { endMargin = dp(10) })
                add(tvLiving, lParams { endMargin = dp(10) })
                add(tvTime, lParams())
            }, root.lParams {
                gravity = root.gravityBottom
                bottomMargin = root.dp(10)
                startMargin = root.dp(15)
            })
            root.add(tvPlay, root.lParams(height = root.dp(25)) {
                gravity = root.gravityEndCenter
                endMargin = root.dp(15)
            })
            root.add(tvLearned, root.lParams(root.dp(60), root.dp(20)) {
                gravity = root.gravityEnd
                endMargin = root.dp(22)
            })
        }

        fun refreshData(data: LiveItem?) {
            data?.let {
                currentData = it
                tvTitle.text = it.liveTitle
                tvTime.text = it.liveTime
                tvLearned.isVisible = (it.learnStatus == LEARNED)
                when (it.liveStatus) {
                    AVAILABLE_RESERVE -> {
                        tvLiving.isVisible = false
                        tvPlay.isVisible = it.learnStatus != LEARNED
                        tvPlay.backgroundColor = appColor(R.color.colorDDDDDD)
                        tvState.isVisible = false
                        tvLookPlay.isVisible = false
                    }
                    LIVING -> {
                        tvLiving.isVisible = true
                        tvLiving.post {
                            val drawable: Drawable = tvLiving.compoundDrawables[0]
                            if (drawable is Animatable) {
                                (drawable as Animatable).start()
                            }
                        }
                        tvPlay.isVisible = it.learnStatus != LEARNED
                        tvPlay.backgroundColor = appColor(R.color.main_color)
                        tvState.isVisible = false
                        tvLookPlay.isVisible = false
                    }
                    LIVE_OVER-> {
                        tvLiving.isVisible = false
                        tvPlay.isVisible = false
                        tvState.isVisible = true
                        tvLookPlay.isVisible = false
                    }
                    AVAILABLE_PLAYBACK  ->{
                        tvLiving.isVisible = false
                        tvPlay.isVisible = false
                        tvState.isVisible = false
                        tvLookPlay.isVisible = true
                    }
                    else -> {
                        tvLiving.isVisible = false
                        tvPlay.isVisible = false
                        tvState.isVisible = false
                    }
                }
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        val item = mData[position]
        return if (item.isHeader) {
            TYPE_HEADER
        } else {
            TYPE_CONTENT
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == TYPE_CONTENT) {
            VhContent(parent.frameLayout {
                layoutParams = ViewGroup.LayoutParams(matchParent, dp(64))
                backgroundColor = Color.WHITE
            })
        } else {
            parent.textView {
                textSize = 14F
                setPaddingDp(start = 12)
                gravity = gravityCenterVertical
                setTypeface(typeface, Typeface.BOLD)
                textColorResource = R.color.mine_shaft
                backgroundColor = Color.parseColor("#EEEEEE")
                layoutParams = ViewGroup.LayoutParams(matchParent, dp(35))
            }.let { object : RecyclerView.ViewHolder(it) {} }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = mData[position]
        if (item.isHeader) {
            holder.itemView.takeIf { it is TextView }?.let {
                (it as TextView).text = item.headerText
            }
        } else {
            holder.takeIf { it is VhContent }?.let {
                (it as VhContent).refreshData(item.data)
            }
        }
    }

    override fun getItemCount(): Int {
        return mData.size
    }

    fun submit(data: List<Section<LiveItem>>) {
        val count = itemCount
        mData.clear()
        if (count != 0) {
            notifyItemRangeRemoved(0, count)
        }
        mData.addAll(data)
        notifyItemRangeInserted(0, data.size)
    }

    fun modifyTheItem(liveId: String?) {
        val index = mData.indexOfFirst { !it.isHeader && it.data?.liveId == liveId }
        if (index != -1) {
            mData[index].data?.learnStatus = LEARNED
            notifyItemChanged(index)
        }
    }

    fun getHeaderPosition(header: String): Int {
        return mData.indexOfFirst { it.isHeader && it.headerText == header }
    }

    companion object {
        const val TYPE_HEADER = 0x010
        const val TYPE_CONTENT = 0x011
    }
}