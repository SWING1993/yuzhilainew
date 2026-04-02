package com.sharker.adapter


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
import com.sharker.databinding.ItemLectureBinding
import com.sharker.util.AppUtil
import com.sharker.util.TimeUtil.getStringDateMonth
import com.sharker.util.ViewUtil.isFastClick
import splitties.views.onClick


class LectureEntryAdapter(private val event: (LectureEntity) -> Unit) :
    ListAdapter<LectureEntity, LectureEntryAdapter.ViewHolder>(LectureEntity.differ) {

    inner class ViewHolder(binding: ItemLectureBinding) : RecyclerView.ViewHolder(binding.root) {
        var currentData: LectureEntity? = null
        val imgLecture: ImageView = binding.imgLecture
        val tvTitle: TextView = binding.tvLectureTit
        val tvContent: TextView = binding.tvLectureContent
        val tvEntryState: TextView = binding.tvEntryState
        var view: Unit = binding.root.onClick() {
            if (!isFastClick()) {
                currentData?.let(event)
            }
        }
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemLectureBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position) ?: return
        holder.currentData = item
        holder.tvTitle?.text = item.lectureTitle
        if (item.startTime.isNotEmpty() && item.endTime.isNotEmpty()) {
            val startTime = getStringDateMonth(item.startTime, "1", "1", "1", "5")
            val endTime = getStringDateMonth(item.endTime, "1", "1", "1", "5")
            holder.tvContent?.text = "时间：${startTime}-${endTime}"
        }

        //0 未报名 1 审核中  2报名成功
        when (item.applyStatus) {
            "2" -> {
                holder.tvEntryState?.text = "已报名"
                holder.tvEntryState.background =
                    holder.itemView.context.getDrawable(R.drawable.shape_solid_ffd4d4d4_r18)
            }
            "1" -> {
                holder.tvEntryState?.text = "审核中"
                holder.tvEntryState.background =
                    holder.itemView.context.getDrawable(R.drawable.shape_solid_ffd4d4d4_r18)
            }
            else -> {
                holder.tvEntryState?.text = "去报名"
                holder.tvEntryState.background =
                    holder.itemView.context.getDrawable(R.drawable.shape_solid_ffffac21_r18)
            }
        }

        Glide.with(holder.itemView.context).load(AppUtil.unitUrl(item.lectureCover))
            .transform(RoundedCorners(3.dp)).placeholder(R.mipmap.icon_default_short)
            .error(R.mipmap.icon_default_short).into(holder.imgLecture)
    }
}