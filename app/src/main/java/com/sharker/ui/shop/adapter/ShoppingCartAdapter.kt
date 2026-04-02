package com.sharker.ui.shop.adapter

import android.content.Context
import android.text.SpannableString
import android.text.style.AbsoluteSizeSpan
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.common.anko.onClick
import com.common.anko.span_format
import com.sharker.R
import com.sharker.bean.book.Book
import com.sharker.databinding.ItemShoppingCartBinding
import com.sharker.util.AmountUtils
import com.sharker.util.AppUtil
import com.sharker.util.ToastUtils

class ShoppingCartAdapter : ListAdapter<Book, ShoppingCartAdapter.Vh>(Book.differ) {
    //点击事件
    private var clickEvent: ((Book) -> Unit)? = null

    //删除事件
    private var deleteEvent: ((Book) -> Unit)? = null

    //更新事件
    private var updateEvent: ((Book) -> Unit)? = null

    //价格，数量更新事件
    private var updateTotalEvent: ((Int, Int) -> Unit)? = null

    fun setItemClickEvent(event: (Book) -> Unit) {
        this.clickEvent = event
    }

    fun setItemDeleteEvent(event: (Book) -> Unit) {
        this.deleteEvent = event
    }

    fun setItemUpdateEvent(event: (Book) -> Unit) {
        this.updateEvent = event
    }

    fun setCheckUpdateEvent(event: (Int, Int) -> Unit) {
        this.updateTotalEvent = event
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        val inflater = LayoutInflater.from(parent.context)
        return Vh(ItemShoppingCartBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val item = getItem(position) ?: return
        holder.setPositionData(item, position)
        Glide.with(holder.itemView.context)
            .load(AppUtil.unitUrl(item.bookImageList))
            .placeholder(R.mipmap.icon_default_book)
            .error(R.mipmap.icon_default_book)
            .into(holder.vb.ivCover)
        val ss = SpannableString(
            String.format(
                holder.itemView.context.getString(R.string.price),
                AmountUtils.changeF2Y(item.bookPrice)
            )
        )
        ss.setSpan(AbsoluteSizeSpan(13, true), 0, 1, span_format)
        ss.setSpan(AbsoluteSizeSpan(18, true), 1, ss.length, span_format)
        holder.vb.title.text = item.bookTitle
        holder.vb.subtitle.text = item.bookSubtitle
        holder.vb.price.text = ss
        holder.vb.tvNum.text = item.quantity.toString()
        holder.vb.checkbox.isChecked = item.checked
    }

    override fun onBindViewHolder(holder: Vh, position: Int, payloads: MutableList<Any>) {
        if (payloads.isEmpty()) {
            super.onBindViewHolder(holder, position, payloads)
        } else {
            if (payloads[0] == REFRESH_COUNT) {
                holder.vb.tvNum.text = getItem(position).quantity.toString()
            }
        }
    }

    inner class Vh(val vb: ItemShoppingCartBinding) : RecyclerView.ViewHolder(vb.root) {
        private var currentData: Book? = null
        private var pos: Int = -1

        fun setPositionData(data: Book, index: Int) {
            this.currentData = data
            this.pos = index
        }

        init {
            vb.ivDelete.onClick = {
                //数据库删除(删除后重新获取数据)
                currentData?.let { book -> deleteEvent?.invoke(book) }
            }
            vb.addBt.onClick = {
                currentData?.let { book -> fluctuate(it.context, book, 1) }
            }
            vb.subBt.onClick = {
                currentData?.let { book -> fluctuate(it.context, book, -1) }
            }
            itemView.onClick = { currentData?.let { clickEvent?.invoke(it) } }
            vb.checkbox.setOnCheckedChangeListener { button, isChecked ->
                if (!button.isPressed) return@setOnCheckedChangeListener
                val sign = if (isChecked) 1 else -1
                currentData?.let { book ->
                    book.checked = isChecked
                    updateEvent?.invoke(book)
                    updateTotalEvent?.invoke(book.bookPrice, sign * book.quantity)
                }
            }
        }

        private fun fluctuate(context: Context, data: Book, count: Int) {
            //获取增量条件
            val condition = (count > 0 && data.quantity < 100) || (count < 0 && data.quantity > 1)
            //设置增量拒绝提示
            val tip = when {
                count > 0 -> context.getString(R.string.add_tip)
                count < 0 -> context.getString(R.string.sub_tip)
                else -> null
            }
            if (condition) {
                //更新显示
                data.quantity = data.quantity + count
                notifyItemChanged(pos, REFRESH_COUNT)
                //更新数据库
                updateEvent?.invoke(data)
                //更新价格、数量
                updateTotalEvent?.takeIf { data.checked }?.invoke(data.bookPrice, count)
            } else ToastUtils.show(context, tip)
        }
    }

    companion object {
        const val REFRESH_COUNT = 3
    }
}