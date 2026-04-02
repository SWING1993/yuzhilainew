package com.sharker.adapter


import android.graphics.Color
import android.view.ViewGroup
import android.widget.TextView
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.common.anko.*
import com.common.view.CardLinearLayout
import com.sharker.R
import com.sharker.bean.Consultant
import com.sharker.util.AppUtil

/**
 * @description:
 * @author:  79120
 * @date :   2022/4/13 16:47
 */
class ConsultantPageAdapter(private val event: (Consultant) -> Unit) :
    PagingDataAdapter<Consultant, ConsultantPageAdapter.Vh>(Consultant.differ) {

    inner class Vh(view: CardLinearLayout) : RecyclerView.ViewHolder(view) {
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
                    textSize = 14F
                    textStyle = bold
                    text_color_res = R.color.mine_shaft
                    layoutParams = ViewGroup.LayoutParams(wrap_content, wrap_content)
                }
                tvSubtitle = TextView {
                    textSize = 11F
                    text_color_res = R.color.mine_shaft
                    layoutParams = ViewGroup.LayoutParams(wrap_content, wrap_content)
                    margin_top = 10F
                    maxLines = 3
                    line_space_extra = 5F.dp
                    ellipsize = ellipsize_end
                }
            }
            itemView.onClick = {
                currentData?.let(event)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(CardLinearLayout(parent.context).apply {
            orientation = horizontal
            setBackgroundColor(Color.WHITE)
            layoutParams = ViewGroup.MarginLayoutParams(match_parent, 125.dp).also { lp ->
                lp.setMargins(15.dp, 5.dp, 15.dp, 5.dp)
            }
            gravity = gravity_center_vertical
            setRadius(5)
            setShadowElevation(10)
            padding_horizontal = 10
            margin_top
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