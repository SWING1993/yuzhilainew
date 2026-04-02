package com.sharker.adapter

import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.Nullable
import androidx.core.view.isVisible
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestListener
import com.common.anko.dp
import com.sharker.R
import com.sharker.bean.interpretBook.HomeInterperBook
import com.sharker.databinding.ItemInterpretbookBinding
import com.sharker.util.AppUtil
import com.sharker.util.DateUtils
import com.sharker.util.ViewUtil
import com.sharker.util.ViewUtil.isFastClick
import splitties.views.onClick


class InterperBookAdapter(private val event: (HomeInterperBook) -> Unit) :
    PagingDataAdapter<HomeInterperBook, InterperBookAdapter.ViewHolder>(HomeInterperBook.differ) {

    inner class ViewHolder(binding: ItemInterpretbookBinding) :
        RecyclerView.ViewHolder(binding.root) {
        var currentData: HomeInterperBook? = null
        val imgItemBook: ImageView = binding.imgItemBook
        val tvItemBookSign: TextView = binding.tvItemBookSign
        val tvItemHomeBookTitle: TextView = binding.tvItemHomeBookTitle
        val tvLecturerType: TextView = binding.tvLecturerType
        val tvItemHomeBookSubtitle: TextView = binding.tvItemHomeBookSubtitle
        val tvItemHomeBookViews: TextView = binding.tvItemHomeBookViews
        var view: Unit = binding.root.onClick() {
                currentData?.let(event)
        }

    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            ItemInterpretbookBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position) ?: return
        holder.currentData = item
        holder.tvItemHomeBookTitle?.text = item.title ?: ""
        holder.tvLecturerType?.text = item.lecturer ?: ""
        holder.tvItemHomeBookSubtitle?.text = item.subtitle ?: ""
        holder.tvItemHomeBookViews?.text = "${item.views}人次"
        holder.tvItemBookSign.isVisible = DateUtils.isLatestWeek(item.createTime)
        Glide.with(holder.itemView.context)
            .load(AppUtil.unitUrl(item.cover ?: ""))
            .transform(RoundedCorners(3.dp)).placeholder(R.mipmap.icon_default_short)
            .error(R.mipmap.icon_default_short).into(holder.imgItemBook)


    }
}