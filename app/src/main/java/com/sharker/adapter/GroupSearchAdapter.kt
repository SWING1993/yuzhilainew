package com.sharker.adapter

import android.graphics.Color
import android.text.SpannableString
import android.text.style.AbsoluteSizeSpan
import android.text.style.ForegroundColorSpan
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.FrameLayout
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.common.anko.*
import com.sharker.R
import com.sharker.bean.GroupJoiner
import com.sharker.util.AppUtil
import com.sharker.util.ContextExt.drawable
import com.sharker.util.NumberUtils

/**
 * @description:
 * @author:  79120
 * @date :   2022/12/8 9:18
 */
class GroupSearchAdapter : RecyclerView.Adapter<GroupSearchAdapter.Vh>() {
    private val mData: MutableList<GroupJoiner> = mutableListOf()
    private val checkedData: MutableList<GroupJoiner> = mutableListOf()

    inner class Vh(root: FrameLayout) : RecyclerView.ViewHolder(root) {
        val box = CheckBox(root.context).apply {
            layoutParams = FrameLayout.LayoutParams(match_parent, wrap_content).also { lp ->
                lp.gravity = gravity_center_vertical
            }
            buttonDrawable = root.context.drawable(R.drawable.selector_check)
            isChecked = true
            padding_start = 70
            line_space_extra = 6F.dp
            root.addView(this)
            setOnCheckedChangeListener { _, checked ->
                val currentItem = mData[bindingAdapterPosition]
                if (checked) {
                    checkedData.add(currentItem)
                } else {
                    checkedData.remove(currentItem)
                }
            }
        }
        val avatar = root.ImageView {
            layoutParams = FrameLayout.LayoutParams(36.dp, 36.dp).also { lp ->
                lp.gravity = gravity_center_vertical
                lp.marginStart = 36.dp
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(parent.FrameLayout(autoAdd = false) {
            layoutParams = ViewGroup.LayoutParams(match_parent, 60.dp)
            background_color_res = R.color.white
            setPadding(16.dp, 0, 16.dp, 0)
        })
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val currentData = mData[position]
        val hidePhoneStr = currentData.joinerTel?.let { NumberUtils.hidePhoneNo(it) }
        holder.box.text = formatUserInfo(currentData.joinerName, hidePhoneStr)
        Glide.with(holder.avatar)
            .load(AppUtil.unitUrl(currentData.joinerAvatar))
            .centerCrop()
            .circleCrop()
            .into(holder.avatar)
    }

    private fun formatUserInfo(name: String?, tel: String?): CharSequence {
        if (name == null || tel == null) return ""
        val spanStr = SpannableString("$name\n$tel")
        spanStr.setSpan(AbsoluteSizeSpan(14, true), 0, name.length, span_format)
        spanStr.setSpan(AbsoluteSizeSpan(12, true), name.length, spanStr.length, span_format)
        spanStr.setSpan(
            ForegroundColorSpan(Color.parseColor("#333333")),
            0,
            name.length,
            span_format
        )
        spanStr.setSpan(
            ForegroundColorSpan(Color.parseColor("#999999")),
            name.length,
            spanStr.length,
            span_format
        )
        return spanStr
    }

    override fun getItemCount(): Int {
        return mData.size
    }

    fun addItem(data: GroupJoiner) {
        val insertPosition = itemCount
        mData.add(data)
        notifyItemInserted(insertPosition)
        checkedData.add(data)
    }

    fun contains(tel: String): Boolean {
        return !mData.none { it.joinerTel == tel }
    }

    fun getCheckedData(): List<GroupJoiner> {
        return checkedData
    }
}