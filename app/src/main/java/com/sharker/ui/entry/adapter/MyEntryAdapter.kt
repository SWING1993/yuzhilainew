package com.sharker.ui.entry.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView

import android.widget.TextView
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.common.anko.dp

import com.sharker.R
import com.sharker.bean.EntryRecords
import com.sharker.databinding.ItemEntryBinding
import com.sharker.util.AppUtil
import com.sharker.util.NumberUtils
import com.sharker.util.ViewUtil
import splitties.views.onClick

class MyEntryAdapter(private val event: (EntryRecords) -> Unit) :
    PagingDataAdapter<EntryRecords, MyEntryAdapter.ViewHolder>(EntryRecords.differ) {

    inner class ViewHolder(binding: ItemEntryBinding) : RecyclerView.ViewHolder(binding.root) {
        var currentData: EntryRecords? = null
        val imgEntryIcon: ImageView = binding.imgEntryIcon
        val imgEntryGroupMode: ImageView = binding.imgEntryGroupMode
        val tvEntryTime: TextView = binding.tvEntryTime
        val tvEntryPrice: TextView = binding.tvEntryPrice
        val tvEntryStatus: TextView = binding.tvEntryStatus
        val tvEntryTitle: TextView = binding.tvEntryTitle
        val tvEntryIntroduce: TextView = binding.tvEntryIntroduce
        var view: Unit = binding.root.onClick() {
            if (!ViewUtil.isFastClick()) {
                currentData?.let(event)
            }
        }


    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemEntryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position) ?: return
        holder.currentData = item
        holder.tvEntryTime?.text = "报名时间：${item.createTime}"
        //2-报名成功  1-审核中  负1-报名失败，不传applyStatus查全部
        when (item.applyStatus) {
            1 -> {
                holder.tvEntryStatus?.text = "审核中"
                holder.tvEntryStatus?.setTextColor(Color.parseColor("#FFAC21"));
            }
            2 -> {
                holder.tvEntryStatus?.text = "报名成功"
                holder.tvEntryStatus?.setTextColor(Color.parseColor("#FFAC21"));
            }
            -1 -> {
                holder.tvEntryStatus?.text = "报名失败"
                holder.tvEntryStatus?.setTextColor(Color.parseColor("#999999"));
            }
            else -> {
                holder.tvEntryStatus?.text = "报名失败"
                holder.tvEntryStatus?.setTextColor(Color.parseColor("#999999"));
            }
        }
        holder.tvEntryTitle?.text = item.lectureInfo?.lectureTitle
        if (item.groupMode == true){
            holder.imgEntryGroupMode?.visibility = View.VISIBLE
            holder.tvEntryIntroduce?.text = "拼团价："

        }else{
            holder.imgEntryGroupMode?.visibility = View.GONE
            holder.tvEntryIntroduce?.text = "价格："
        }

        holder.tvEntryPrice?.text = "￥"+ item.applyFee?.toLong()?.let { NumberUtils.changeF2Y(it) }
        Glide.with(holder.itemView.context)
            .load(AppUtil.unitUrl(item.lectureInfo?.lectureCover))
            .transform(RoundedCorners(6.dp))
            .placeholder(R.mipmap.icon_default_short)
            .error(R.mipmap.icon_default_short)
            .into(holder.imgEntryIcon)
    }
}