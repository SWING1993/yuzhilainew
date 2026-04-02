package com.sharker.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.common.anko.*
import com.sharker.R
import com.sharker.bean.Consultant
import com.sharker.util.AppUtil
import java.lang.ref.WeakReference

/**
 * @description:
 * @author:  79120
 * @date :   2022/4/13 16:47
 */
class ConsultantAdapter(
    private val event: ((Consultant) -> Unit)? = null
) : ListAdapter<Consultant, ConsultantAdapter.Vh>(Consultant.differ) {
    private var weakContext:WeakReference<Context>?=null
    private var weakInflater:WeakReference<LayoutInflater>?=null

    inner class Vh(view: LinearLayout) : RecyclerView.ViewHolder(view) {
        var currentData: Consultant? = null
        var tvTitle: TextView
        var tvSubtitle: TextView
        val imageCover = view.ImageView {
            layoutParams = ViewGroup.LayoutParams(86.dp, 100.dp)
        }

        init {
            itemView.onClick = {
                currentData?.let { event?.invoke(it) }
            }
            tvTitle = view.TextView {
                textSize = 14F
                textStyle = bold
                text_color_res = R.color.mine_shaft
                layoutParams = ViewGroup.LayoutParams(wrap_content, wrap_content)
                margin_top = 8F
            }
            tvSubtitle = view.TextView {
                textSize = 11F
                text_color_res = R.color.mine_shaft
                layoutParams = ViewGroup.LayoutParams(wrap_content, wrap_content)
                margin_top = 3F
                maxLines = 2
                line_space_multiplier=1.2F
                ellipsize = ellipsize_end
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(parent.LinearLayout(autoAdd = false) {
            orientation = vertical
            layoutParams = ViewGroup.LayoutParams(86.dp, wrap_content)
        })
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val ctx=weakContext?.get()?:return
        val item = getItem(position) ?: return
        holder.currentData = item
        Glide.with(ctx).load(AppUtil.unitUrl(item.counselorCover))
            .placeholder(R.mipmap.icon_default_album)
            .error(R.mipmap.icon_default_album)
            .transform(CenterCrop(),RoundedCorners(5.dp))
            .into(holder.imageCover)
        holder.tvTitle.text = item.counselorName
        holder.tvSubtitle.text =
            item.counselorTitle?.joinToString()?.replace(",", "、")
    }

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        weakContext= WeakReference(recyclerView.context)
    }
}