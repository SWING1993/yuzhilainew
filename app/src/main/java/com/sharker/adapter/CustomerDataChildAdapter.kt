package com.sharker.adapter

import android.view.Gravity
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.recyclerview.widget.RecyclerView
import com.common.anko.TextView
import com.common.anko.background_color_res
import com.common.anko.dp
import com.common.anko.match_parent
import com.sharker.R
import com.sharker.util.ContextExt.color

/**
 * @description:
 * @author: 79120
 * @date :   2022/1/7 9:31
 */
class CustomerDataChildAdapter(
    private val mData: MutableList<String>,
    private val itemWidth: Int,
    @ColorRes private val color: Int? = null
) : RecyclerView.Adapter<CustomerDataChildAdapter.Vh>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(parent.TextView(autoAdd = false) {
            textSize = 13F
            gravity = Gravity.CENTER
            color?.let { background_color_res = it }
            setTextColor(parent.context.color(R.color.mine_shaft))
            layoutParams = ViewGroup.LayoutParams(itemWidth, match_parent)
        })
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        holder.tv.text = mData[position]
    }

    override fun getItemCount(): Int {
        return mData.size
    }

    fun add(data: List<String>) {
        val count = itemCount
        mData.addAll(data)
        notifyItemRangeInserted(count, data.size)
    }

    inner class Vh(val tv: TextView) : RecyclerView.ViewHolder(tv)
}