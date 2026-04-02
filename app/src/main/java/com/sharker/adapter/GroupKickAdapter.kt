package com.sharker.adapter

import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.FrameLayout
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.common.anko.*
import com.sharker.R
import com.sharker.bean.group.GroupMember
import com.sharker.util.AppUtil
import com.sharker.util.ContextExt.drawable

/**
 * @description:
 * @author:  79120
 * @date :   2022/12/9 13:44
 */
class GroupKickAdapter(private val mData: List<GroupMember>?) : RecyclerView.Adapter<GroupKickAdapter.Vh>() {
    private val checkedData = mutableListOf<GroupMember>()
    private var event: OnCheckChangedListener? = null

    fun setOnCheckChangedListener(listener: OnCheckChangedListener) {
        event = listener
    }

    inner class Vh(root: FrameLayout) : RecyclerView.ViewHolder(root) {
        val box = CheckBox(root.context).apply {
            layoutParams = FrameLayout.LayoutParams(match_parent, match_parent)
            buttonDrawable = root.context.drawable(R.drawable.selector_checkbox)
            padding_start = 70
            gravity = gravity_center_vertical
            root.addView(this)
            setOnCheckedChangeListener { button, checked ->
                if (!button.isPressed) return@setOnCheckedChangeListener
                mData?.get(bindingAdapterPosition)?.let { item ->
                    if (checked) {
                        checkedData.add(item)
                    } else {
                        checkedData.remove(item)
                    }
                    event?.onCheckChanged(checkedData.size)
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
        })
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val currentData = mData?.get(position) ?: return
        holder.box.text = currentData.groupMemberNickname
        Glide.with(holder.avatar)
            .load(AppUtil.unitUrl(currentData.groupMemberAvatar))
            .centerCrop()
            .circleCrop()
            .into(holder.avatar)
    }

    override fun getItemCount(): Int {
        return mData?.size ?: 0
    }

    fun getCheckedIdData(): List<GroupMember> {
        return checkedData
    }

    fun interface OnCheckChangedListener {
        fun onCheckChanged(value: Int)
    }
}