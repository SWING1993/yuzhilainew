package com.sharker.adapter

import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.common.anko.*
import com.google.android.flexbox.FlexboxLayoutManager
import com.sharker.R


class SearchRecordAdapter(
    private val event: (String) -> Unit,
    private val longClick: (String) -> Unit
) : ListAdapter<String, SearchRecordAdapter.Vh>(StringDifferCallback()) {

    inner class Vh(val root: LinearLayout) : RecyclerView.ViewHolder(root) {
        val tvText = root.TextView {
            layoutParams = LinearLayout.LayoutParams(wrap_content, 26.dp).also { lp ->
                lp.marginStart = 15.dp
                lp.topMargin = 15.dp
            }
            background_color_res = R.color.colorF2F2F2
            corner = 13F.dp
            padding_horizontal = 8
            gravity = gravity_center_vertical
            text_color_res = R.color.color666666
            textSize = 12F
            onClick = { event(text.toString().trim()) }
//            setOnLongClickListener {
//                longClick.invoke(text.toString().trim())
//                return@setOnLongClickListener true
//            }
        }
//        val ivDel = root.ImageView {
//src=R.mipmap.close
//        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(parent.LinearLayout(autoAdd = false) {
            orientation = horizontal
            layoutParams = FlexboxLayoutManager.LayoutParams(wrap_content, wrap_content)
        })
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        holder.tvText.text = getItem(position)
    }
}