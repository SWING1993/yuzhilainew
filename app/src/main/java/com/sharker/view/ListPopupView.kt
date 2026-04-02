package com.sharker.view

import android.content.Context
import android.text.TextUtils
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.common.decoration.LinearDivider
import com.sharker.R
import com.sharker.adapter.StringDifferCallback
import com.sharker.widget.AttachPopupView
import splitties.dimensions.dp
import splitties.resources.color
import splitties.resources.dimenPxSize
import splitties.views.*
import splitties.views.dsl.core.matchParent
import splitties.views.dsl.core.textView
import splitties.views.recyclerview.verticalLayoutManager
import java.lang.ref.WeakReference

class ListPopupView(context: Context) : AttachPopupView(context) {
    private var titles: List<String>? = null
    private var onItemClickListener: OnItemClickListener? = null
    private val rvAdapter by lazy { ArrayAdapter() }
    fun setOnItemClickListener(onItemClickListener: OnItemClickListener?) {
        this.onItemClickListener = onItemClickListener
    }

    override fun getImplLayoutId(): Int {
        return R.layout.view_list_popup
    }

    init {
        val root = findViewById<RecyclerView>(R.id.root)
        root.layoutManager = verticalLayoutManager()
        root.addItemDecoration(LinearDivider(dimenPxSize(R.dimen.px1), color(R.color.colorECECEC)))
        root.adapter = rvAdapter
    }

    fun setUIData(titles: List<String>) {
        this.titles = titles
        rvAdapter.submitList(titles)
    }

    fun clearSelect(){
        rvAdapter.resetSelect()
    }

    fun interface OnItemClickListener {
        fun onItemClick(description: String)
    }

    private inner class ArrayAdapter : ListAdapter<String, ArrayAdapter.Vh>(StringDifferCallback()) {
        private var recyclerViewRef: WeakReference<RecyclerView>? = null
        private var selectedPosition = 0

        inner class Vh(val textView: TextView) : RecyclerView.ViewHolder(textView) {
            init {
                textView.onClick {
                    onItemClickListener?.onItemClick(getItem(layoutPosition))
                    val lastPosition = selectedPosition
                    selectedPosition = layoutPosition
                    notifyItemChanged(selectedPosition, 1)
                    notifyItemChanged(lastPosition, 1)
                    dismiss()
                }
            }
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
            return Vh(parent.context.textView {
                horizontalPadding = dp(15)
                textSize = 14F
                gravity = gravityCenterVertical
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                layoutParams = LayoutParams(matchParent, dp(45))
            })
        }

        override fun onBindViewHolder(holder: Vh, position: Int) {
            holder.textView.text = getItem(position)
            if (selectedPosition == position) {
                holder.textView.setCompoundDrawables(end = R.mipmap.icon_right)
                holder.textView.textColorResource = R.color.main_color
            } else {
                holder.textView.setCompoundDrawables(end = null)
                holder.textView.textColorResource = R.color.mine_shaft
            }
        }

        override fun onBindViewHolder(holder: Vh, position: Int, payloads: MutableList<Any>) {
            if (payloads.isEmpty()) {
                super.onBindViewHolder(holder, position, payloads)
            } else {
                if (selectedPosition == position) {
                    holder.textView.setCompoundDrawables(end = R.mipmap.icon_right)
                    holder.textView.textColorResource = R.color.main_color
                } else {
                    holder.textView.setCompoundDrawables(end = null)
                    holder.textView.textColorResource = R.color.mine_shaft
                }
            }
        }

        override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
            super.onAttachedToRecyclerView(recyclerView)
            recyclerViewRef = WeakReference(recyclerView)
        }

        fun resetSelect(){
            val lastTarget=selectedPosition
            selectedPosition=0
            notifyItemChanged(lastTarget, 1)
            notifyItemChanged(0, 1)
        }
    }
}