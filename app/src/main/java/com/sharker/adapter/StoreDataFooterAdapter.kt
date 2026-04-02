package com.sharker.adapter

import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.common.anko.*
import com.sharker.R

/**
 * @description:
 * @author:  79120
 * @date :   2021/12/24 13:21
 */
class StoreDataFooterAdapter(private val clickEvent: () -> Unit) :
    RecyclerView.Adapter<StoreDataFooterAdapter.Vh>() {

    inner class Vh(view: View) : RecyclerView.ViewHolder(view)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(parent.Button(autoAdd = false) {
            layout_width = match_parent
            layout_height = 45
            margin_top = 32
            margin_bottom = 28
            margin_horizontal = 30
            background_res = R.drawable.bg_ff654f_3
            text = "数据健康分析"
            setTextColor(Color.WHITE)
            textSize = 18F
            onClick = { clickEvent() }
        })
    }

    override fun onBindViewHolder(holder: Vh, position: Int) = Unit

    override fun getItemCount() = 1
}