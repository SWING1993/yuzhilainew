package com.sharker.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.common.anko.dp
import com.common.anko.onClick
import com.common.anko.visible
import com.sharker.R
import com.sharker.bean.ALBUM_PREVIEW
import com.sharker.bean.ALBUM_UPDATE
import com.sharker.bean.HomeShow
import com.sharker.databinding.ItemHomeShowBinding
import com.sharker.util.AppUtil
import java.lang.ref.WeakReference

/**
 * @description:
 * @author:  79120
 * @date :   2022/9/16 15:26
 */
class HomeShowAdapter(private val event: ((HomeShow) -> Unit)? = null) :
    ListAdapter<HomeShow, HomeShowAdapter.Vh>(HomeShow.differ) {
    private var contextRef: WeakReference<Context>? = null
    private var inflaterRef: WeakReference<LayoutInflater>? = null

    inner class Vh(val vb: ItemHomeShowBinding) : RecyclerView.ViewHolder(vb.root) {
        var currentData: HomeShow? = null

        init {
            itemView.onClick = {
                currentData?.let { event?.invoke(it) }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        val inflater = inflaterRef?.get() ?: LayoutInflater.from(parent.context)
        return Vh(ItemHomeShowBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val current = getItem(position)
        holder.currentData = current
        holder.vb.tvTitle.text = current.title
        holder.vb.tvSubtitle.text = current.subtitle
        Glide.with(contextRef?.get() ?: holder.vb.ivCover.context)
            .load(AppUtil.unitUrl(current.image))
            .placeholder(R.mipmap.icon_default_short)
            .error(R.mipmap.icon_default_short)
            .transform(CenterCrop(), RoundedCorners(3.dp))
            .into(holder.vb.ivCover)
        when (current.metaStatus) {
            ALBUM_PREVIEW -> {
                holder.vb.tvState.visibility = visible
                holder.vb.tvState.text = "请期待"
                holder.vb.tvState.setBackgroundResource(R.drawable.ic_home_end)
            }
            ALBUM_UPDATE -> {
                holder.vb.tvState.visibility = visible
                holder.vb.tvState.text = "已上架"
                holder.vb.tvState.setBackgroundResource(R.drawable.ic_home_active)
            }
        }
    }

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        contextRef = WeakReference(recyclerView.context)
        inflaterRef = WeakReference(LayoutInflater.from(recyclerView.context))
    }
}