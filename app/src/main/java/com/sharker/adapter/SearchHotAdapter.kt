package com.sharker.adapter

import android.graphics.Color
import android.text.SpannableStringBuilder
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.recyclerview.widget.RecyclerView
import com.common.anko.*
import com.sharker.R
import com.sharker.util.ContextExt.color
import com.sharker.view.VerticalImageSpan

class SearchHotAdapter(
    var data: List<List<String>>? = emptyList(),
    private val event: (String) -> Unit
) : RecyclerView.Adapter<SearchHotAdapter.Vh>() {
    private val buildSpanStart = SpannableStringBuilder()
    private val buildSpanEnd = SpannableStringBuilder()
    private val drawable = shape {
        shape = shape_oval
        solid_color = "#FFAC21"
    }.also { it.setBounds(0, 0, 5.dp, 5.dp) }

    inner class Vh(val root: LinearLayout) : RecyclerView.ViewHolder(root) {
        val textColor = root.context.color(R.color.mine_shaft)
        val tvStart = root.TextView {
            layoutParams = LinearLayout.LayoutParams(0, wrap_content, 1F)
            line_space_extra = 15F.dp
            margin_start = 8
            textSize = 13F
        }
        val tvEnd = root.TextView {
            layoutParams = LinearLayout.LayoutParams(0, wrap_content, 1F)
            line_space_extra = 15F.dp
            margin_start = 8
            textSize = 13F
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(parent.LinearLayout(autoAdd = false) {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(match_parent, wrap_content).also { lp ->
                lp.marginStart = 15.dp
                lp.marginEnd = 15.dp
            }
        })
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        buildSpanStart.clear()
        buildSpanEnd.clear()
        val map = data?.getOrNull(position)
        map?.forEachIndexed { index, s ->
            val imageSpan = VerticalImageSpan(drawable)
            val clickSpan = ClickSpan(s, holder.textColor, event)
            if (index % 2 == 0) {
                val preSize = buildSpanStart.length
                buildSpanStart.append("   $s")
                buildSpanStart.setSpan(imageSpan, preSize, preSize + 1, span_format)
                buildSpanStart.setSpan(clickSpan, preSize, buildSpanStart.length, span_format)
                if (index != map.size - 1) {
                    buildSpanStart.append("\n")
                }
            } else {
                val preSize = buildSpanEnd.length
                buildSpanEnd.append("   $s")
                buildSpanEnd.setSpan(imageSpan, preSize, preSize + 1, span_format)
                buildSpanEnd.setSpan(clickSpan, preSize, buildSpanEnd.length, span_format)
                if (index != map.size - 1) {
                    buildSpanEnd.append("\n")
                }
            }
        }
        holder.tvStart.highlightColor = Color.TRANSPARENT
        holder.tvStart.movementMethod = LinkMovementMethod.getInstance()
        holder.tvStart.text = buildSpanStart
        holder.tvEnd.text = buildSpanEnd
        holder.tvEnd.highlightColor = Color.TRANSPARENT
        holder.tvEnd.movementMethod = LinkMovementMethod.getInstance()
    }

    override fun getItemCount(): Int {
        return data?.size ?: 0
    }

    private inner class ClickSpan(
        private val ss: String,
        private val color: Int,
        private val event: (String) -> Unit
    ) : ClickableSpan() {
        override fun onClick(widget: View) {
            event.invoke(ss)
        }

        override fun updateDrawState(ds: TextPaint) {
            super.updateDrawState(ds)
            ds.isUnderlineText = false
            ds.color = color
        }
    }
}
