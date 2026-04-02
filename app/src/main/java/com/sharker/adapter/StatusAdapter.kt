package com.sharker.adapter

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.annotation.IntDef
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.common.anko.*
import com.common.view.LoadingView
import com.sharker.R

/**
 * @description:
 * @author:  79120
 * @date :   2022/4/25 16:38
 */
class StatusAdapter(private val event: (Int) -> Unit) : RecyclerView.Adapter<StatusAdapter.Vh>() {
    private var state: Int = STATE_NORMAL

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(parent.LinearLayout(autoAdd = false) {
            layoutParams = ViewGroup.LayoutParams(match_parent, match_parent)
            orientation = vertical
            gravity = gravity_center
        })
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        when (state) {
            STATE_EMPTY -> {
                holder.loading.visibility = gone
                holder.iv.visibility = visible
                holder.tv.visibility = visible
                holder.iv.setImageResource(R.drawable.ic_empty_data)
                holder.tv.text = holder.itemView.context.getString(R.string.no_data)
            }
            STATE_ERROR -> {
                holder.loading.visibility = gone
                holder.iv.visibility = visible
                holder.tv.visibility = visible
                holder.iv.setImageResource(R.mipmap.icon_no_net)
                holder.tv.text = "网络出小差了，请检测后重试"
            }
            STATE_LOADING -> {
                holder.loading.visibility = visible
                holder.iv.visibility = gone
                holder.tv.visibility = gone
            }
        }
    }

    override fun getItemCount(): Int {
        return if (state == STATE_NORMAL) 0 else 1
    }

    @SuppressLint("NotifyDataSetChanged")
    fun submit(state: Int) {
        this.state = state
        notifyDataSetChanged()
    }

    inner class Vh(root: LinearLayout) : RecyclerView.ViewHolder(root)  {
        val loading: LoadingView
        val iv = root.ImageView {
            layoutParams = ViewGroup.LayoutParams(wrap_content, wrap_content)
        }

        val tv = root.TextView {
            layoutParams = ViewGroup.LayoutParams(wrap_content, wrap_content)
            margin_top = 30
            margin_bottom = 80
            textSize = 13F
            text_color_res = R.color.color666666
        }

        init {
            loading = LoadingView(root.context).apply {
                layoutParams = FrameLayout.LayoutParams(40.dp, 40.dp).also {
                    it.gravity = gravity_center
                    it.bottomMargin = 40.dp
                }
                setSize(28.dp)
                setColor(ContextCompat.getColor(context, R.color.mine_shaft))
                visibility = gone
                root.addView(this)
            }
            itemView.onClick = {
                event.invoke(state)
            }
        }
    }
}

const val STATE_NORMAL = 1
const val STATE_EMPTY = 2
const val STATE_ERROR = 3
const val STATE_LOADING = 4

@IntDef(
    STATE_NORMAL,
    STATE_EMPTY,
    STATE_ERROR,
    STATE_LOADING
)
@Retention(AnnotationRetention.SOURCE)
annotation class State