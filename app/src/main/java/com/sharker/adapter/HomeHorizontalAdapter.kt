package com.sharker.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.common.anko.dp
import com.common.anko.onClick
import com.common.anko.updateLayoutParams
import com.sharker.R
import com.sharker.bean.HomeGridData
import com.sharker.databinding.CellHomeGridBinding
import com.sharker.util.ContextExt.width
import java.lang.ref.WeakReference

class HomeHorizontalAdapter(
    private val event: (HomeGridData) -> Unit
) : ListAdapter<HomeGridData, HomeHorizontalAdapter.Vh>(HomeGridData.differ) {
    private var weakContext: WeakReference<Context>? = null
    private var weakInflater: WeakReference<LayoutInflater>? = null
    private var deviceWidth: Int = 0

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val ctx = weakContext?.get() ?: return
        val data = getItem(position) ?: return
        Glide.with(ctx).load(data.cover)
            .placeholder(R.mipmap.icon_default_short)
            .error(R.mipmap.icon_default_short)
            .transform(CenterCrop(),RoundedCorners(5.dp))
            .into(holder.vb.ivCover)
        holder.vb.tvTitle.text = data.title
        holder.vb.tvSubtitle.text = data.subtitle
        holder.data = data
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        val inflater = weakInflater?.get() ?: LayoutInflater.from(parent.context)
        return Vh(CellHomeGridBinding.inflate(inflater, parent, false))
    }

    inner class Vh(val vb: CellHomeGridBinding) : RecyclerView.ViewHolder(vb.root) {
        var data: HomeGridData? = null

        init {
            itemView.updateLayoutParams<ViewGroup.LayoutParams> { width = deviceWidth }
            itemView.onClick = { data?.let(event) }
        }
    }

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        weakContext = WeakReference(recyclerView.context)
        weakInflater = WeakReference(LayoutInflater.from(recyclerView.context))
        deviceWidth = (recyclerView.context.width() - 80.dp)/2
    }
}
