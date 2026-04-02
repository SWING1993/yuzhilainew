package com.sharker.ui.interperBook.Adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.common.anko.dp
import com.sharker.R
import com.sharker.bean.interpretBook.BookTeachBean
import com.sharker.databinding.ItemBookHistoryBinding
import com.sharker.util.AppUtil
import splitties.views.onClick
import java.text.NumberFormat

class BookHistoryAdapter(private val event: (BookTeachBean) -> Unit) :
    PagingDataAdapter<BookTeachBean, BookHistoryAdapter.ViewHolder>(BookTeachBean.differ) {
    private var nt: NumberFormat? = null
    inner class ViewHolder(binding: ItemBookHistoryBinding) :
        RecyclerView.ViewHolder(binding.root) {
        var currentData: BookTeachBean? = null
        val cover: ImageView = binding.cover
        val title: TextView = binding.title
        val progressBar: ProgressBar = binding.progressBar
        val des: TextView = binding.des


        var view: Unit = binding.root.onClick() {
            currentData?.let(event)
        }

    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            ItemBookHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position) ?: return
        holder.currentData = item
        holder.title?.text = item.interpretBookTitle ?: ""

        nt = NumberFormat.getPercentInstance() //获取格式化对象
        nt?.setMinimumFractionDigits(2) //设置百分数精确度2即保留两位小数
        holder.des?.text = "${"第" + item?.videoNo + "集  已观看" + nt?.format(item.progress) + "/共" + item.videoSum + "集"}"
        holder.progressBar.progress = (item.progress * 100).toInt()
        Glide.with(holder.itemView.context)
            .load(AppUtil.unitUrl(item.interpretBookCover ?: ""))
            .transform(RoundedCorners(3.dp)).placeholder(R.mipmap.icon_default_short)
            .error(R.mipmap.icon_default_short).into(holder.cover)


    }
}