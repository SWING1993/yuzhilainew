package com.sharker.adapter

import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.common.anko.*
import com.common.decoration.RecyclerLinearDivider
import com.sharker.R
import splitties.dimensions.dp
import splitties.views.padding

/**
 * @description:
 * @author:  79120
 * @date :   2022/9/14 17:10
 */
class Top3Adapter(
    private val screenWidth: Int,
    private val adapters: Array<RecyclerView.Adapter<*>>
) : RecyclerView.Adapter<Top3Adapter.Vh>() {
    private var toMoreCallback1: View.OnClickListener? = null
    private var toMoreCallback2: View.OnClickListener? = null

    fun setOnCourseBrowseCallback(click:View.OnClickListener){
        toMoreCallback1=click
    }

    fun setOnLiveBrowseCallback(click:View.OnClickListener){
        toMoreCallback2=click
    }

    inner class Vh(root: LinearLayout) : RecyclerView.ViewHolder(root) {
        lateinit var tvTitle: TextView
        val rvTop: RecyclerView

        init {
            root.FrameLayout {
                layoutParams = ViewGroup.LayoutParams(match_parent, wrap_content)

                tvTitle = TextView {
                    layoutParams =
                        android.widget.FrameLayout.LayoutParams(wrap_content, wrap_content)
                            .also { lp ->
                                lp.gravity = gravity_center_vertical or gravity_left
                            }
                    textColor = "#F66C5E"
                    textSize = 14F
                    textStyle = bold
                }

                TextView {
                    layoutParams =
                        android.widget.FrameLayout.LayoutParams(wrap_content, wrap_content)
                            .also { lp ->
                                lp.gravity = gravity_center_vertical or gravity_right
                            }
                    text_color_res = R.color.color909090
                    textSize = 13F
                    text = context.getString(R.string.total)
                    drawable_end = R.drawable.ic_right_arrow
                    drawable_padding = 3
                    onClick = {
                        if (absoluteAdapterPosition == 0) {
                            toMoreCallback1?.onClick(this)
                        } else if (absoluteAdapterPosition == 1) {
                            toMoreCallback2?.onClick(this)
                        }
                    }
                }
            }
            rvTop = root.RecyclerView {
                layoutParams = LinearLayout.LayoutParams(match_parent, match_parent).also { lp ->
                    lp.topMargin = 8.dp
                }
                layoutManager = LinearLayoutManager(context)
                isNestedScrollingEnabled = false
                addItemDecoration(RecyclerLinearDivider(10.dp, Color.TRANSPARENT))
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(parent.LinearLayout(autoAdd = false) {
            layoutParams = ViewGroup.LayoutParams(screenWidth, match_parent)
            orientation = vertical
            padding = dp(10)
        })
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val ctx = holder.itemView.context
        if (position == 1) {
            holder.itemView.setBackgroundResource(R.drawable.bg_live_top3)
            holder.tvTitle.text = ctx.getString(R.string.hotlive_top3)
            holder.rvTop.adapter = adapters[1]
        } else {
            holder.itemView.setBackgroundResource(R.drawable.bg_course_top3)
            holder.tvTitle.text = ctx.getString(R.string.hotspot_top3)
            holder.rvTop.adapter = adapters[0]
        }
    }

    override fun getItemCount(): Int {
        return 2
    }
}