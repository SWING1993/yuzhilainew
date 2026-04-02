package com.sharker.adapter

import android.graphics.Typeface
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.common.anko.textStyle
import com.sharker.R
import splitties.dimensions.dp
import splitties.views.dsl.core.textView
import splitties.views.dsl.core.wrapContent
import splitties.views.gravityCenterVertical
import splitties.views.setPaddingDp
import splitties.views.textAppearance
import splitties.views.textColorResource
import java.lang.ref.WeakReference

/**
 * @description:
 * @author:  79120
 * @date :   2023/1/30 10:35
 */
class HomeShowHeader(private val init: (TextView.() -> Unit)? = null) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        parent.textView {
            textSize = 15F
            setPaddingDp(start = 10)
            gravity = gravityCenterVertical
            setTypeface(typeface, Typeface.BOLD)
            textColorResource = R.color.mine_shaft
            setBackgroundResource(R.drawable.ic_home_show)
            layoutParams = ViewGroup.LayoutParams(wrapContent, dp(20))
            init?.invoke(this)
        }.let { object : RecyclerView.ViewHolder(it) {} }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) = Unit
    override fun getItemCount() = 1

    private var recyclerViewRef:WeakReference<RecyclerView>?=null

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        recyclerViewRef= WeakReference(recyclerView)
    }

    override fun onDetachedFromRecyclerView(recyclerView: RecyclerView) {
        super.onDetachedFromRecyclerView(recyclerView)
        recyclerViewRef=null
    }

    fun modify(modifyText: String) {
        val view = recyclerViewRef?.get()?.findViewHolderForAdapterPosition(0)?.itemView
        if (view is TextView) {
            view.text = modifyText
        }
    }
}