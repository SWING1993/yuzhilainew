package com.sharker.adapter

import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.common.anko.*
import com.sharker.R

/**
 * @description:
 * @author:  79120
 * @date :   2022/7/12 17:23
 */
class RecyclerCommonAdapter(
    private val mData: List<String>,
    private val event: (CharSequence) -> Unit
) : RecyclerView.Adapter<RecyclerCommonAdapter.Vh>() {
    private var selected = -1

    fun notifyPlayingItem(item: String): Boolean {
        val current = mData.indexOf(item)
        if (selected == current) return false
        val origin = selected
        selected = current
        origin.takeIf { it in 0 until itemCount }?.let { notifyItemChanged(it, Refresh_Select) }
        current.takeIf { it in 0 until itemCount }?.let { notifyItemChanged(it, Refresh_Select) }
        return true
    }

    inner class Vh(val tv: TextView) : RecyclerView.ViewHolder(tv) {

        init {
            tv.apply {
                layoutParams = ViewGroup.LayoutParams(match_parent, 45.dp)
                gravity = gravity_center_vertical
                padding_horizontal = 15
                textSize = 14F
                onClick = {
                    if (notifyPlayingItem(text.toString().trim())) event.invoke(text)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(TextView(parent.context))
    }

    override fun onBindViewHolder(holder: Vh, position: Int, payloads: MutableList<Any>) {
        if (payloads.isNotEmpty()) {
            holder.tv.text_color_res = if (selected == position) {
                R.color.main_color
            } else {
                R.color.mine_shaft
            }
        } else {
            super.onBindViewHolder(holder, position, payloads)
        }
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        holder.tv.text = mData.getOrNull(position)
        holder.tv.text_color_res = if (selected == position) {
            R.color.main_color
        } else {
            R.color.mine_shaft
        }
    }

    override fun getItemCount(): Int {
        return mData.size
    }

    companion object {
        const val Refresh_Select = 5
    }
}