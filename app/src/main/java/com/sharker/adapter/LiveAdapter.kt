package com.sharker.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.common.anko.*
import com.sharker.R
import com.sharker.app.Constant
import com.sharker.bean.*
import com.sharker.databinding.CellHomeLiveBinding
import com.sharker.util.ContextExt.color
import com.sharker.util.DateUtils

/**
 * @description:首页直播列表
 * @author:  79120
 * @date :   2021/3/22 10:54
 */
open class LiveAdapter(
    val event: ((LiveColumnData) -> Unit)? = null
) : ListAdapter<LiveColumnData, LiveAdapter.Vh>(LiveColumnDifferCallback()) {

    inner class Vh(val vb: CellHomeLiveBinding) : RecyclerView.ViewHolder(vb.root) {
        var currentItemData: LiveColumnData? = null

        init {
            vb.tvReserve.corner = 13.dp.toFloat()
            itemView.onClick = { currentItemData?.let { data -> event?.invoke(data) } }
        }
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val data = getItem(position) ?: return
        holder.currentItemData = data
        holder.vb.apply {
            Glide.with(ivCover.context)
                .load(Constant.DOMAIN_URL.plus(data.columnCoverImg))
                .placeholder(R.mipmap.icon_default_short)
                .error(R.mipmap.icon_default_short)
                .transform(RoundedCorners(6.dp))
                .into(ivCover)
            tvTitle.text = data.columnTitle
            tvSubtitle.text = data.columnSubtitle
            tvTime.text = DateUtils.liveShowTime(data.columnStartTime)
            when (data.columnStatus) {
                AVAILABLE_PLAYBACK -> {
                    tvReserve.visibility= visible
                    ivLabel.visibility= gone
                    tvReserve.text = tvReserve.context.getString(R.string.to_playback)
                    tvReserve.setTextColor(tvReserve.context.color(R.color.mine_shaft))
                    tvReserve.setBackgroundColor(tvReserve.context.color(R.color.colorF2F2F2))
                }
                AVAILABLE_RESERVE -> when {
                    data.purchaseStatus == PURCHASED -> {
                        tvReserve.visibility= visible
                        ivLabel.visibility= gone
                        tvReserve.text = tvReserve.context.getString(R.string.reserved)
                        tvReserve.setTextColor(tvReserve.context.color(R.color.mine_shaft))
                        tvReserve.setBackgroundColor(tvReserve.context.color(R.color.colorF2F2F2))
                    }
                    data.columnPrice == 0 -> {
                        tvReserve.visibility= visible
                        ivLabel.visibility= gone
                        tvReserve.text = tvReserve.context.getString(R.string.free_reserve)
                        tvReserve.setTextColor(Color.WHITE)
                        tvReserve.setBackgroundColor(tvReserve.context.color(R.color.main_color))
                    }
                    else -> {
                        tvReserve.visibility= visible
                        ivLabel.visibility= gone
                        tvReserve.text = tvReserve.context.getString(R.string.to_reserve)
                        tvReserve.setTextColor(Color.WHITE)
                        tvReserve.setBackgroundColor(tvReserve.context.color(R.color.main_color))
                    }
                }
                LIVING -> {
                    tvReserve.visibility= visible
                    ivLabel.visibility= gone
                    tvReserve.text = tvReserve.context.getString(R.string.living)
                    tvReserve.setTextColor(Color.WHITE)
                    tvReserve.setBackgroundColor(tvReserve.context.color(R.color.main_color))
                }
                else -> {
                    tvReserve.visibility= gone
                    ivLabel.visibility= visible
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        val inflater = LayoutInflater.from(parent.context)
        return Vh(CellHomeLiveBinding.inflate(inflater, parent, false))
    }

}