package com.sharker.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.common.anko.dp
import com.sharker.R
import com.sharker.bean.lecture.LectureEntity
import com.sharker.bean.week.WeekLive
import com.sharker.databinding.ItemLectureBinding
import com.sharker.databinding.ItemWeekBroadcastBinding
import com.sharker.util.AppUtil
import com.sharker.util.DateUtils
import com.sharker.util.TimeUtil
import com.sharker.util.ViewUtil
import splitties.views.onClick

class WeekBroadcastAdapter (private val event: (WeekLive) -> Unit) :
    ListAdapter<WeekLive, WeekBroadcastAdapter.ViewHolder>(WeekLive.differ) {

    inner class ViewHolder(binding: ItemWeekBroadcastBinding) : RecyclerView.ViewHolder(binding.root) {
        var currentData: WeekLive? = null
        val imgItemWeekBroadcast: ImageView = binding.imgItemWeekBroadcast
        val tvTime: TextView = binding.tvItemWeekTime
        val noticeDetails: TextView = binding.tvItemWeekLiveStatus
        var view: Unit = binding.root.onClick() {
            if (!ViewUtil.isFastClick()) {
                currentData?.let(event)
            }
        }
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemWeekBroadcastBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position) ?: return
        holder.currentData = item

        holder.tvTime?.text = "时间：${item.liveStartTime}"
        Glide.with(holder.itemView.context).load(AppUtil.unitUrl(item.liveCoverImg2))
            .transform(RoundedCorners(3.dp)).placeholder(R.mipmap.icon_default_short)
            .error(R.mipmap.icon_default_short).into(holder.imgItemWeekBroadcast)
        ///

           holder.tvTime?.text = DateUtils.liveShowTime1(item.liveStartTime)

            //01234  已下架   已结束  可会看  可预约 直播中
            when (item.liveStatus) {
                0 -> {
                    holder.noticeDetails?.text = "已下架"
                    holder.noticeDetails?.setCompoundDrawablesWithIntrinsicBounds(
                        null, null, null, null
                    )
                    holder.noticeDetails?.setBackgroundResource(R.drawable.shape_solid_ffd4d4d4_r18)
                    holder.noticeDetails?.setTextColor(Color.parseColor("#FFFFFF"));
                }

                1 -> {
                    holder.noticeDetails?.text = "已结束"
                    holder.noticeDetails?.setCompoundDrawablesWithIntrinsicBounds(
                        null, null, null, null
                    )
                    holder.noticeDetails?.setBackgroundResource(R.drawable.shape_solid_ffd4d4d4_r18)
                    holder.noticeDetails?.setTextColor(Color.parseColor("#FFFFFF"));
                }

                2 -> {
                    holder.noticeDetails?.text = "回看"
                    holder.noticeDetails?.setCompoundDrawablesWithIntrinsicBounds(
                        null,
                        null,
                        holder.itemView.context.resources.getDrawable(R.drawable.icon_home_week_play, null),
                        null
                    )
                    holder.noticeDetails?.setBackgroundResource(R.drawable.shape_radius3_stroke_d7d7d7)
                    //6、设置颜色
                    holder.noticeDetails?.setTextColor(Color.parseColor("#333333"));
                }

                3 -> {
                    holder.noticeDetails?.text = "预约详情"
                    holder.noticeDetails?.setCompoundDrawablesWithIntrinsicBounds(
                        null, null, null, null
                    )
                    holder.noticeDetails?.setBackgroundResource(R.drawable.shape_radius3_stroke_d7d7d7)
                    holder.noticeDetails?.setTextColor(Color.parseColor("#333333"));
                }

                4 -> {
                    holder.noticeDetails?.text = "直播中"
                    holder.noticeDetails?.setCompoundDrawablesWithIntrinsicBounds(
                        null,
                        null,
                        holder.itemView.context.resources.getDrawable(R.mipmap.icon_home_week_zhibo, null),
                        null
                    );
                    holder.noticeDetails?.setBackgroundResource(R.drawable.shape_stroke_ffffac21_r18)

                    //6、设置颜色
                    holder.noticeDetails?.setTextColor(Color.parseColor("#FFAC21"));
                }
            }
        }

}