package com.sharker.adapter

import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.common.anko.*
import com.sharker.R
import com.sharker.bean.TrainCourse
import com.sharker.util.AppUtil
import com.sharker.util.NumberUtils

/**
 * @description:
 * @author:  79120
 * @date :   2022/4/13 15:32
 */
class OfflineCourseAdapter(private val event: (TrainCourse) -> Unit) :
    ListAdapter<TrainCourse, OfflineCourseAdapter.Vh>(TrainCourse.differ) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(parent.LinearLayout(autoAdd = false) {
            orientation = horizontal
            layoutParams = ViewGroup.LayoutParams(match_parent, wrap_content)
            gravity = gravity_center_vertical
        })
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val item = getItem(position) ?: return
        holder.currentData = item
        holder.tvTitle?.text = item.trainingTitle
        holder.tvDesc?.text = item.trainingSubtitle
        holder.tvPrice?.text = "¥ ${NumberUtils.changeF2Y(item.trainingPrice.toLong())}"
        Glide.with(holder.itemView.context)
            .load(AppUtil.unitUrl(item.trainingCover))
            .transform(RoundedCorners(6.dp))
            .placeholder(R.mipmap.icon_default_short)
            .error(R.mipmap.icon_default_short)
            .into(holder.imageCover)
    }

    inner class Vh(view: LinearLayout) : RecyclerView.ViewHolder(view) {
        var currentData: TrainCourse? = null
        val imageCover = view.ImageView {
            layoutParams = ViewGroup.LayoutParams(160.dp, 100.dp)
            scaleType = scale_fit_xy
        }
        var tvTitle: TextView? = null
        var tvDesc: TextView? = null
        var tvPrice: TextView? = null

        init {
            view.onClick = { currentData?.let(event) }
            view.LinearLayout {
                layoutParams = ViewGroup.LayoutParams(wrap_content, wrap_content)
                orientation = vertical
                margin_start = 10F
                gravity = gravity_center_vertical

                tvTitle = TextView {
                    textSize = 16F
                    text_color_res = R.color.mine_shaft
                    layoutParams = ViewGroup.LayoutParams(wrap_content, wrap_content)
                }
                tvDesc = TextView {
                    textSize = 11F
                    text_color_res = R.color.color666666
                    layoutParams = LinearLayout.LayoutParams(wrap_content, wrap_content).also {
                        it.topMargin = 5.dp
                    }
                }
                tvPrice = TextView {
                    textSize = 15F
                    text_color_res = R.color.main_color
                    layoutParams = LinearLayout.LayoutParams(wrap_content, wrap_content).also {
                        it.topMargin = 5.dp
                    }
                }
            }
        }
    }
}