package com.sharker.adapter

import android.graphics.Color
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.collection.ArrayMap
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.common.anko.*
import com.sharker.R
import com.sharker.bean.CustomerDataTable
import com.sharker.util.ContextExt.color
import com.sharker.widget.RecyclerLinearDivider


class CustomerDataAdapter :
    PagingDataAdapter<CustomerDataTable.CustomerData, CustomerDataAdapter.Vh>(
        CustomerDataDifferCallback()
    ) {
    private var allServiceNameList: List<String>? = null
    private val observerList: HashSet<RecyclerView> = HashSet()
    private var firstPos = -1
    private var firstOffset = -1

    fun setAllServiceNameList(list: List<String>) {
        this.allServiceNameList = list
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(parent.FrameLayout(autoAdd = false) {
            layoutParams = ViewGroup.LayoutParams(match_parent, 28.dp)
        })
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val item = getItem(position)
        holder.titleText.text = item?.customerName ?: ""
        holder.contentRv.adapter = CustomerDataChildAdapter(createContentData(item), 80.dp)
        if (position % 2 == 0) {
            holder.itemView.setBackgroundColor(Color.WHITE)
        } else {
            holder.itemView.setBackgroundColor(
                holder.itemView.context.color(R.color.colorF2F2F2)
            )
        }
    }

    private fun createContentData(item: CustomerDataTable.CustomerData?): MutableList<String> {
        return mutableListOf<String>().apply {
            add((item?.customerAge ?: 0).toString())
            add(((item?.customerBalance ?: 0).toFloat() / 100).toString())
            add(((item?.annualSpending ?: 0).toFloat() / 100).toString())
            add((item?.keepDays ?: 0).toString())
            add((item?.dormantDays ?: 0).toString())
            compareDifferent(
                allServiceNameList ?: mutableListOf(),
                item?.serviceNameSet ?: mutableListOf()
            ) { add(it) }
        }
    }

    private fun compareDifferent(
        list1: List<String>,
        list2: List<String>,
        block: (String) -> Unit
    ) {
        val map: MutableMap<String, String>
        maxOf(list1, list2) { a, b ->
            a.size - b.size
        }.apply { map = ArrayMap(this.size) }.forEach {
            map[it] = "否"
        }
        minOf(list1, list2) { a, b ->
            a.size - b.size
        }.forEach {
            val count = map[it]
            if (count == null) {
                map[it] = "是"
            }
        }
        for ((_, value) in map) {
            block.invoke(value)
        }
    }

    fun initRecyclerView(recyclerView: RecyclerView) {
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
                }
            }
        })
    }

    private fun relativeScroll(rv: RecyclerView, position: Int, offset: Int) {
        for (item in observerList) {
            if (item !== rv) {
                val layoutManager = item.layoutManager as LinearLayoutManager?
                if (layoutManager != null) {
                    firstPos = position
                    firstOffset = offset
                    layoutManager.scrollToPositionWithOffset(position + 1, offset)
                }
            }
        }
    }

    inner class Vh(val root: FrameLayout) : RecyclerView.ViewHolder(root) {
        val titleText = root.TextView {
            textSize = 13F
            gravity = gravity_center
            setTextColor(context.color(R.color.mine_shaft))
            layoutParams = ViewGroup.LayoutParams(80.dp, match_parent)
        }
        val contentRv = root.RecyclerView {
            layoutParams = ViewGroup.LayoutParams(match_parent, match_parent)
            margin_start = 80
            initRecyclerView(this)
        }

        init {
            root.View {
                layoutParams = ViewGroup.LayoutParams(5.dp, match_parent)
                margin_start = 80
                alpha = 0.5F
                background_res = R.mipmap.shadows_topbar_right
            }
        }
    }


}