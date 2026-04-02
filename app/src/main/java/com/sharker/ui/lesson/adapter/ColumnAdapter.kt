package com.sharker.ui.lesson.adapter

import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.common.anko.*
import com.sharker.R
import com.sharker.bean.CourseColumn

/**
 * @description:
 * @author: 79120
 * @date :   2021/3/8 15:28
 */
class ColumnAdapter(private val event: (CourseColumn) -> Unit) :
    ListAdapter<CourseColumn, ColumnAdapter.Vh>(CourseColumn.differ) {
    private var checkedPosition = -1

    inner class Vh(root: LinearLayout) : RecyclerView.ViewHolder(root) {
        val tvTitle: TextView
        val isCheck: View
        var current: CourseColumn? = null

        init {
            root.also {
                it.orientation = horizontal
                it.layoutParams = ViewGroup.LayoutParams(match_parent, 52.dp)
                it.gravity = gravity_center
                it.onClick = { current?.let(event) }

                isCheck = it.View {
                    layoutParams = ViewGroup.LayoutParams(6.dp, 18.dp)
                    background_color = "#ffac21"
                }
                tvTitle = it.TextView {
                    layoutParams = ViewGroup.LayoutParams(match_parent, wrap_content)
                    ellipsize = ellipsize_end
                    gravity = gravity_center_horizontal
                    maxLines = 1
                    padding_horizontal = 6
                    textSize = 14F
                    textStyle = bold
                }
            }
        }
    }

    override fun submitList(list: List<CourseColumn>?) {
        super.submitList(list)
        checkPosition(0)
    }

    fun checkPosition(position: Int) {
        if (checkedPosition == position) return
        val origin = checkedPosition
        checkedPosition = position
        origin.takeIf { it in 0 until itemCount }?.let { notifyItemChanged(it, 1) }
        checkedPosition.takeIf { it in 0 until itemCount }?.let { notifyItemChanged(it, 1) }
    }

    fun getChecked(): CourseColumn? {
        return checkedPosition.takeIf { it in 0 until itemCount }?.let { getItem(it) }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(LinearLayout(parent.context))
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val item = getItem(position)
        holder.current = item
        holder.tvTitle.text = item.columnTitle
        if (checkedPosition == position) {
            holder.isCheck.visibility = visible
            holder.tvTitle.text_color_res = android.R.color.black
        } else {
            holder.isCheck.visibility = gone
            holder.tvTitle.text_color_res = R.color.color909090
        }
    }

    override fun onBindViewHolder(holder: Vh, position: Int, payloads: MutableList<Any>) {
        super.onBindViewHolder(holder, position, payloads)
        if (payloads.isNotEmpty()) {
            if (checkedPosition == position) {
                holder.isCheck.visibility = visible
                holder.tvTitle.text_color_res = android.R.color.black
            } else {
                holder.isCheck.visibility = gone
                holder.tvTitle.text_color_res = R.color.color909090
            }
        }
    }
}