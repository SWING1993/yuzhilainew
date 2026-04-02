package com.sharker.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.common.anko.corner
import com.common.anko.dp
import com.common.anko.onClick
import com.common.anko.src
import com.sharker.R
import com.sharker.bean.LiveColumnData
import com.sharker.databinding.ItemLiveTop3Binding
import com.sharker.util.AppUtil
import java.lang.ref.WeakReference

/**
 * @description:
 * @author:  79120
 * @date :   2022/9/15 11:14
 */
class Top3LiveAdapter(private val event: ((LiveColumnData) -> Unit)? = null) :
    ListAdapter<LiveColumnData, Top3LiveAdapter.Vh>(LiveColumnDifferCallback()) {
    private var contextRef: WeakReference<Context>? = null
    private var inflaterRef: WeakReference<LayoutInflater>? = null

    inner class Vh(val vb: ItemLiveTop3Binding) : RecyclerView.ViewHolder(vb.root) {
        var itemCurrent: LiveColumnData? = null

        init {
            vb.tvPlay.corner=8F.dp
            itemView.onClick = {
                itemCurrent?.let { event?.invoke(it) }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        val inflater = inflaterRef?.get() ?: LayoutInflater.from(parent.context)
        return Vh(ItemLiveTop3Binding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val item = getItem(position) ?: return
        holder.itemCurrent = item
        holder.vb.ivRank.src = when (position) {
            0 -> R.drawable.ic_top_no1
            1 -> R.drawable.ic_top_no2
            else -> R.drawable.ic_top_no3
        }
        holder.vb.tvTitle.text = item.columnTitle
        holder.vb.tvSubtitle.text = item.columnSubtitle
        Glide.with(contextRef?.get() ?: holder.vb.ivCover.context)
            .load(AppUtil.unitUrl(item.columnCoverImg))
            .placeholder(R.mipmap.icon_default_short)
            .error(R.mipmap.icon_default_short)
            .transform(RoundedCorners(2.dp))
            .into(holder.vb.ivCover)
    }

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        contextRef = WeakReference(recyclerView.context)
        inflaterRef = WeakReference(LayoutInflater.from(recyclerView.context))
    }

}