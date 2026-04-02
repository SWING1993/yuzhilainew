package com.sharker.adapter

import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.common.anko.*
import com.common.view.LoadingView
import com.sharker.R
import com.sharker.util.ContextExt.color

/**
 * @description:
 * @author:  79120
 * @date :   2022/11/1 10:30
 */
class NoteStateAdapter(private val event: (() -> Unit)? = null) :
    RecyclerView.Adapter<NoteStateAdapter.Vh>() {
    private var state: Int = STATE_NORMAL

    inner class Vh(root: LinearLayout) : RecyclerView.ViewHolder(root) {
        val loading: LoadingView
        val iv = root.ImageView {
            layoutParams = ViewGroup.LayoutParams(wrap_content, wrap_content)
        }

        val tv = root.TextView {
            layoutParams = LinearLayout.LayoutParams(wrap_content, wrap_content).also { lp ->
                lp.topMargin = (-25).dp
                lp.bottomMargin = 10.dp
            }
            textSize = 13F
            text_color_res = R.color.color666666
        }
        val tvTry = root.TextView {
            layoutParams = LinearLayout.LayoutParams(120.dp, 32.dp).also { lp ->
                lp.bottomMargin = 10.dp
            }
            text = context.getString(R.string.write_note)
            text_color_res = R.color.colorF66C5E
            textSize = 14F
            gravity = gravity_center
            background_drawable = shape {
                cornerRadius = 16F.dp
                setStroke(1.dp, context.color(R.color.colorF66C5E))
            }
            if (event == null) {
                visibility = gone
            } else {
                visibility = visible
                onClick = { event.invoke() }
            }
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
        }
    }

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
                holder.tvTry.visibility = if (event == null) gone else visible
                holder.loading.visibility = gone
                holder.iv.visibility = visible
                holder.tv.visibility = visible
                holder.iv.setImageResource(R.drawable.ic_note_empty)
                holder.tv.text = holder.itemView.context.getString(R.string.no_note)
                holder.tv.margin_top = -25
            }
            STATE_ERROR -> {
                holder.tvTry.visibility = gone
                holder.loading.visibility = gone
                holder.iv.visibility = visible
                holder.tv.visibility = visible
                holder.iv.setImageResource(R.mipmap.icon_no_net)
                holder.tv.text = "网络出小差了，请检测后重试"
                holder.tv.margin_top = 10
            }
            STATE_LOADING -> {
                holder.tvTry.visibility = gone
                holder.loading.visibility = visible
                holder.iv.visibility = gone
                holder.tv.visibility = gone
            }
        }
    }

    override fun getItemCount(): Int {
        return if (state == STATE_NORMAL) 0 else 1
    }

    fun submit(state: Int) {
        val originState = this.state
        this.state = state
        if (originState == STATE_NORMAL) {
            if (state != STATE_NORMAL) {
                notifyItemInserted(0)
            }
        } else {
            if (state == STATE_NORMAL) {
                notifyItemRemoved(0)
            } else if (state != originState) {
                notifyItemChanged(0)
            }
        }
    }

    fun isAbnormal(): Boolean {
        return STATE_NORMAL != state
    }
}