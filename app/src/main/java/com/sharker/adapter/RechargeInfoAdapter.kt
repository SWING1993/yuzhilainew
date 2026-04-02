package com.sharker.adapter

import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.common.anko.*
import com.sharker.R
import com.sharker.bean.RechargeInfo

/**
 * @description:
 * @author:  79120
 * @date :   2022/5/26 16:40
 */
class RechargeInfoAdapter : ListAdapter<RechargeInfo, RechargeInfoAdapter.Vh>(RechargeInfo.differ) {
    private var selected: Int = 0

    fun getSelected(): RechargeInfo? {
        return currentList.getOrNull(selected)
    }

    inner class Vh(val root: TextView) : RecyclerView.ViewHolder(root) {
        var currentPos = 0

        init {
            itemView.onClick = {
                if (selected != currentPos) {
                    val origin = selected
                    selected = currentPos
                    origin.takeIf { it != -1 }?.let { notifyItemChanged(it, 1) }
                    selected.takeIf { it != -1 }?.let { notifyItemChanged(it, 1) }
                }
            }
        }
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        holder.currentPos = position
        holder.root.text = String.format("%d币", getItem(position).productValue / 100)
        if (selected == position) {
            holder.root.textColor = "#FF654F"
            holder.root.setBackgroundResource(R.drawable.bg_ff654f_fa9687)
        } else {
            holder.root.textColor = "#333333"
            holder.root.setBackgroundResource(R.drawable.bg_white_969696_5)
        }
    }

    override fun onBindViewHolder(holder: Vh, position: Int, payloads: MutableList<Any>) {
        if (payloads.isEmpty()) {
            super.onBindViewHolder(holder, position, payloads)
        } else {
            if (selected == position) {
                holder.root.textColor = "#FF654F"
                holder.root.setBackgroundResource(R.drawable.bg_ff654f_fa9687)
            } else {
                holder.root.textColor = "#333333"
                holder.root.setBackgroundResource(R.drawable.bg_white_969696_5)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(parent.TextView(autoAdd = false) {
            layoutParams = ViewGroup.LayoutParams(match_parent, 45.dp)
            textSize = 17F
            gravity = gravity_center
        })
    }
}