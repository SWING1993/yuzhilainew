package com.sharker.adapter

import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.common.anko.*
import com.sharker.R
import com.sharker.util.ContextExt.color
import com.sharker.widget.RecyclerLinearDivider
import java.util.*

/**
 * @description:
 * @author:  79120
 * @date :   2021/12/23 13:56
 */
class StoreDataAdapter : ListAdapter<Array<String>, StoreDataAdapter.Vh>(ArrayDifferCallback()) {
    private val observerList: HashSet<RecyclerView> = HashSet()
    private var mOnRecyclerViewScrolledListener: OnRecyclerViewScrolledListener? = null
    private var firstPos = -1
    private var firstOffset = -1

    fun setOnRecyclerViewScrolledListener(listener: OnRecyclerViewScrolledListener) {
        this.mOnRecyclerViewScrolledListener = listener
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(parent.FrameLayout(autoAdd = false) {
            layoutParams = ViewGroup.LayoutParams(match_parent, 28.dp)
        })
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val item = getItem(position)
        holder.titleText.text = item?.get(0)
        val childData = item?.drop(1) ?: return
        holder.contentRv.adapter = CustomerDataChildAdapter(childData.toMutableList(), 90.dp)
        if (position % 2 == 0) {
            holder.itemView.setBackgroundColor(Color.WHITE)
        } else {
            holder.itemView.setBackgroundColor(
                holder.itemView.context.color(R.color.colorF2F2F2)
            )
        }
    }

    private fun initRecyclerView(recyclerView: RecyclerView) {
        recyclerView.addItemDecoration(RecyclerLinearDivider(color = Color.parseColor("#c0bfbf")))
        val manager = LinearLayoutManager(recyclerView.context)
        manager.orientation = RecyclerView.HORIZONTAL
        recyclerView.layoutManager = manager
        recyclerView.setHasFixedSize(true)
        if (firstPos > 0 && firstOffset > 0) {
            manager.scrollToPositionWithOffset(firstPos + 1, firstOffset)
        }
        observerList.add(recyclerView)
        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                val contentManager = rv.layoutManager as? LinearLayoutManager ?: return
                val firstPos = contentManager.findFirstVisibleItemPosition()
                val firstVisibleItem = contentManager.getChildAt(0)
                if (firstVisibleItem != null) {
                    val firstRight = contentManager.getDecoratedRight(firstVisibleItem)
                    relativeScroll(recyclerView, firstPos, firstRight)
                    mOnRecyclerViewScrolledListener?.onScrolled(rv, firstPos, firstRight)
                }
            }
        })
    }

    fun relativeScroll(rv: RecyclerView?, position: Int, offset: Int) {
        for (item in observerList) {
            if (item !== rv) {
                val layoutManager = item.layoutManager as? LinearLayoutManager
                if (layoutManager != null) {
                    firstPos = position
                    firstOffset = offset
                    layoutManager.scrollToPositionWithOffset(position + 1, offset)
                }
            }
        }
    }

    inner class Vh(root: ViewGroup) : RecyclerView.ViewHolder(root) {
        val titleText: TextView = root.TextView {
            textSize = 13F
            gravity = Gravity.CENTER
            setTextColor(context.color(R.color.mine_shaft))
            layoutParams = ViewGroup.LayoutParams(60.dp, match_parent)
        }

        val contentRv = root.RecyclerView {
            layoutParams = ViewGroup.LayoutParams(match_parent, match_parent)
            margin_start = 60
            initRecyclerView(this)
        }

        init {
            root.View {
                layoutParams = ViewGroup.LayoutParams(5.dp, match_parent)
                margin_start = 60
                alpha = 0.5F
                background_res = R.mipmap.shadows_topbar_right
            }
        }
    }
}