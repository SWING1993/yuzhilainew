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
import com.sharker.bean.Consultant
import com.sharker.util.AppUtil

/**
 * @description:
 * @author:  79120
 * @date :   2022/5/9 14:52
 */
class ConsultantAdapter2 : ListAdapter<Consultant, ConsultantAdapter2.Vh>(Consultant.differ) {
    inner class Vh(view: LinearLayout) : RecyclerView.ViewHolder(view) {
        var currentData: Consultant? = null
        lateinit var tvTitle: TextView
        lateinit var tvSubtitle: TextView
        val imageCover = view.ImageView {
            layoutParams = ViewGroup.LayoutParams(90.dp, 110.dp)
            scaleType = scale_fit_xy
        }

        init {
            view.LinearLayout {
                orientation = vertical
                layoutParams = ViewGroup.LayoutParams(wrap_content, wrap_content)
                margin_start = 15F

                tvTitle = TextView {
                    textSize = 16F
                    textStyle = bold
                    text_color_res = R.color.mine_shaft
                    layoutParams = ViewGroup.LayoutParams(wrap_content, wrap_content)
                }
                tvSubtitle = TextView {
                    textSize = 13F
                    text_color_res = R.color.mine_shaft
                    layoutParams = ViewGroup.LayoutParams(wrap_content, wrap_content)
                    margin_top = 10F
                    maxLines = 3
                    ellipsize = ellipsize_end
                    line_space_extra = 5F.dp
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(parent.LinearLayout(autoAdd = false) {
            orientation = horizontal
            gravity = gravity_center_vertical
            layoutParams = ViewGroup.LayoutParams(match_parent, wrap_content)
        })
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val item = getItem(position) ?: return
        holder.currentData = item
        Glide.with(holder.itemView.context)
            .load(AppUtil.unitUrl(item.counselorCover))
            .placeholder(R.mipmap.icon_default_album)
            .error(R.mipmap.icon_default_album)
            .transform(RoundedCorners(6.dp))
            .into(holder.imageCover)
        holder.tvTitle.text = item.counselorName
        holder.tvSubtitle.text =
            item.counselorTitle?.joinToString()?.replace(",", "\n")?.replace(" ", "")
    }
}