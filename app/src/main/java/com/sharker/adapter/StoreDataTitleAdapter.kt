package com.sharker.adapter

import android.content.Context
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.common.anko.*
import com.sharker.R
import com.sharker.util.ContextExt.drawable
import timber.log.Timber

/**
 * @description:
 * @author:  79120
 * @date :   2022/1/11 13:44
 */
class StoreDataTitleAdapter(context: Context) : RecyclerView.Adapter<StoreDataTitleAdapter.Vh>() {
    private val array = context.resources.getStringArray(R.array.data13Labels)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(parent.LinearLayout(autoAdd = false) {
            layoutParams = ViewGroup.LayoutParams(wrap_content, 56.dp)
            orientation = vertical
            showDividers = LinearLayout.SHOW_DIVIDER_MIDDLE
            dividerDrawable = context.drawable(R.drawable.bg_linear_vertical_divider_c0bfbf)
        })
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val childArray = when (position) {
            2 -> holder.itemView.resources.getStringArray(R.array.synergyCustomers)
            8 -> holder.itemView.resources.getStringArray(R.array.givenItems)
            9 -> holder.itemView.resources.getStringArray(R.array.basicPerformances)
            10 -> holder.itemView.resources.getStringArray(R.array.cooperatedPerformances)
            else -> null
        }
        if (childArray == null) {
            holder.container.visibility = gone
        } else {
            holder.container.visibility = visible
            try {
                if (childArray.size == 3) {
                    holder.tv3.visibility = visible
                    holder.tv3.text = childArray[2]
                } else {
                    holder.tv3.visibility = gone
                }
                holder.tv1.text = childArray[0]
                holder.tv2.text = childArray[1]
            } catch (e: Exception) {
                Timber.d(e)
            }
        }
        holder.tv.text = array[position]
    }

    override fun getItemCount(): Int {
        return array.size
    }

    inner class Vh(root: LinearLayout) : RecyclerView.ViewHolder(root) {
        val tv = root.TextView {
            layoutParams = LinearLayout.LayoutParams(90.dp, 0, 1F).also { lp ->
                lp.gravity = gravity_center_horizontal
            }
            textSize = 13F
            gravity = Gravity.CENTER
            text_color_res = R.color.mine_shaft
        }
        val container = root.LinearLayout {
            visibility = gone
            layoutParams = ViewGroup.LayoutParams(wrap_content, 28.dp)
            orientation = horizontal
            showDividers = LinearLayout.SHOW_DIVIDER_MIDDLE
            dividerDrawable = context.drawable(R.drawable.bg_linear_horizontal_divider_c0bfbf)

            for (count in 0..2) {
                TextView {
                    layoutParams = ViewGroup.LayoutParams(90.dp, match_parent)
                    textSize = 13F
                    gravity = Gravity.CENTER
                    text_color_res = R.color.mine_shaft
                }
            }
        }
        val tv1 = container.getChildAt(0) as TextView
        val tv2 = container.getChildAt(1) as TextView
        val tv3 = container.getChildAt(2) as TextView
    }
}