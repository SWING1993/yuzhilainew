package com.sharker.adapter

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.common.anko.*
import com.sharker.R
import com.sharker.bean.KeywordRecord
import splitties.dimensions.dp
import splitties.views.padding

class SearchHistoryAdapter(
    private val event: (String) -> Unit,
    private val childEvent: (KeywordRecord) -> Unit
) : ListAdapter<KeywordRecord, SearchHistoryAdapter.Vh>(KeywordRecord.Companion.KeywordDifferCallback()) {

    inner class Vh(root: FrameLayout) : RecyclerView.ViewHolder(root) {
        var item: KeywordRecord? = null
        val tvDesc = root.TextView {
            layoutParams = FrameLayout.LayoutParams(wrap_content, wrap_content).also {
                it.gravity = gravity_left or gravity_center_vertical
                it.marginStart = 18.dp
            }
            text_color_res = R.color.mine_shaft
            textSize = 13F
        }

        init {
            root.View {
                layoutParams = FrameLayout.LayoutParams(match_parent, 1.px).also {
                    it.gravity = gravity_top
                }
                background_color_res = R.color.colorF2F2F2
            }

            root.ImageView {
                layoutParams = FrameLayout.LayoutParams(wrap_content, wrap_content).also {
                    it.gravity = gravity_right or gravity_center_vertical
                    it.marginEnd = 10.dp
                }
                padding =dp( 10)
                src = R.mipmap.icon_history_delete
                onClick = { item?.let(childEvent) }
            }
            itemView.onClick = { item?.keyword?.let(event) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(parent.FrameLayout(autoAdd = false) {
            layoutParams = ViewGroup.LayoutParams(match_parent, 45.dp)
        })
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        getItem(position)?.let {
            holder.tvDesc.text = it.keyword
            holder.item = it
        }
    }
}