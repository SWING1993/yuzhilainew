package com.sharker.adapter

import android.content.Context
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.common.anko.*
import com.sharker.R
import com.sharker.bean.course.Rank
import com.sharker.util.AppUtil
import java.lang.ref.WeakReference

class LearnRankAdapter : ListAdapter<Rank, LearnRankAdapter.Vh>(Rank.differ) {
    private var contextRef: WeakReference<Context>? = null
    private val drawables =
        intArrayOf(R.drawable.ic_rank1, R.drawable.ic_rank2, R.drawable.ic_rank3)

    inner class Vh(root: FrameLayout) : RecyclerView.ViewHolder(root) {
        val tvRank = root.TextView {
            layoutParams = FrameLayout.LayoutParams(24.dp, 24.dp).also { lp ->
                lp.marginStart = 4.dp
                lp.gravity = gravity_center_vertical
            }
            textSize = 13F
            text_color_res = R.color.mine_shaft
            background_color_res = R.color.colorECECEC
            corner = 12F.dp
            gravity = gravity_center
        }
        val ivRank = root.ImageView {
            layoutParams = FrameLayout.LayoutParams(32.dp, 32.dp).also { lp ->
                lp.gravity = gravity_center_vertical
            }
        }
        val ivHead = root.ImageView {
            layoutParams = FrameLayout.LayoutParams(40.dp, 40.dp).also { lp ->
                lp.marginStart = 66.dp
                lp.gravity = gravity_center_vertical
            }
            scaleType = scale_center_crop
        }
        val tvName = root.TextView {
            layoutParams = FrameLayout.LayoutParams(wrap_content, wrap_content).also { lp ->
                lp.marginStart = 116.dp
                lp.gravity = gravity_center_vertical
            }
            maxLength = 8
            maxWidth = 90.dp
            ellipsize = ellipsize_end
            textSize = 14F
            text_color_res = R.color.mine_shaft
        }
        val tvTime = root.TextView {
            layoutParams = FrameLayout.LayoutParams(wrap_content, wrap_content).also { lp ->
                lp.gravity = gravity_right or gravity_center_vertical
            }
            textSize = 14F
            text_color_res = R.color.mine_shaft
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(parent.FrameLayout(autoAdd = false) {
            layoutParams = ViewGroup.LayoutParams(match_parent, 40.dp)
        })
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val item = getItem(position)
        holder.tvName.text = item.userNickname
        holder.tvTime.text = AppUtil.formatDuration((item.staySeconds * 1000).toLong()).plus("小时")
        Glide.with(contextRef?.get() ?: holder.ivHead.context)
            .load(AppUtil.unitUrl(item.userAvatar))
            .placeholder(R.drawable.ic_default_avatar)
            .transform(CircleCrop())
            .into(holder.ivHead)
        when (item.userRank) {
            1, 2, 3 -> {
                holder.ivRank.visibility = visible
                holder.ivRank.setImageResource(drawables[item.userRank - 1])
                holder.tvRank.visibility = gone
            }
            else -> {
                holder.ivRank.visibility = gone
                holder.tvRank.text = item.userRank.toString()
                holder.tvRank.visibility = visible
            }
        }
    }

    override fun onBindViewHolder(holder: Vh, position: Int, payloads: MutableList<Any>) {
        if (payloads.isEmpty()) {
            super.onBindViewHolder(holder, position, payloads)
        } else {
            val item = getItem(position)
            holder.tvTime.text =
                AppUtil.formatDuration((item.staySeconds * 1000).toLong()).plus("小时")
            when (item.userRank) {
                1, 2, 3 -> {
                    holder.ivRank.visibility = visible
                    holder.ivRank.setImageResource(drawables[item.userRank - 1])
                    holder.tvRank.visibility = gone
                }
                else -> {
                    holder.ivRank.visibility = gone
                    holder.tvRank.text = item.userRank.toString()
                    holder.tvRank.visibility = visible
                }
            }
        }
    }

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        contextRef = WeakReference(recyclerView.context)
    }
}