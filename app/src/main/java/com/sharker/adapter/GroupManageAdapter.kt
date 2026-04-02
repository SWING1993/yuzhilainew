package com.sharker.adapter

import android.graphics.drawable.Drawable
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.RequestBuilder
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.request.RequestOptions
import com.common.anko.*
import com.sharker.R
import com.sharker.bean.group.GroupMember
import com.sharker.util.AppUtil
import com.sharker.util.CircleWithBorder
import java.lang.Integer.max


/**
 * @description:
 * @author:  79120
 * @date :   2022/12/6 9:35
 */
class GroupManageAdapter : ListAdapter<GroupMember, GroupManageAdapter.Vh>(GroupMember.differ) {
    private var isAdmin: Boolean = false
    private var event: OnAddOrSubMemberListener? = null

    inner class Vh(root: LinearLayout) : RecyclerView.ViewHolder(root) {
        var currentData: GroupMember? = null
        val avatar = root.ImageView {
            layoutParams = ViewGroup.LayoutParams(32.dp, 32.dp)
        }
        val nickname = root.TextView {
            layoutParams = ViewGroup.LayoutParams(wrap_content, wrap_content)
            maxWidth = 60.dp
            ellipsize = ellipsize_end
            textSize = 10F
        }

        init {
            itemView.onClick = {
                if (currentData?.groupMemberId in arrayOf(GroupMember.AddId.toString(), GroupMember.SubId.toString())) {
                    event?.onAddOrSubMember(currentData!!.groupMemberId!!.toInt())
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(parent.LinearLayout(autoAdd = false) {
            layoutParams = RecyclerView.LayoutParams(60.dp, wrap_content).also { lp ->
                lp.topMargin = 15.dp
            }
            orientation = vertical
            gravity = gravity_center_horizontal
        })
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val currentItem = getItem(position)
        holder.currentData = currentItem
        when (currentItem.groupMemberId) {
            GroupMember.AddId.toString() -> holder.avatar.setImageResource(R.drawable.ic_group_add)
            GroupMember.SubId.toString() -> holder.avatar.setImageResource(R.drawable.ic_group_sub)
            else -> inflaterImage(holder, currentItem, position)
        }
        holder.nickname.text_color_res =
            if (currentItem.groupId == 0) R.color.main_color else R.color.color666666
        holder.nickname.text = currentItem.groupMemberNickname
    }

//    override fun onBindViewHolder(holder: Vh, position: Int, payloads: MutableList<Any>) {
//        if (payloads.isEmpty()) {
//            super.onBindViewHolder(holder, position, payloads)
//        } else {
//            val currentItem = getItem(position)
//            payloads.forEach {
//                when (it) {
//                    GroupMember.payload_nickname -> {
//                        holder.nickname.text = currentItem.groupMemberNickname
//                    }
//                    GroupMember.payload_avatar -> {
//                        when (currentItem.groupMemberId) {
//                            GroupMember.AddId.toString() -> holder.avatar.setImageResource(R.drawable.ic_group_add)
//                            GroupMember.SubId.toString() -> holder.avatar.setImageResource(R.drawable.ic_group_sub)
//                            else -> inflaterImage(holder, currentItem, position)
//                        }
//                    }
//                }
//            }
//        }
//    }

    private fun inflaterImage(holder: Vh, currentItem: GroupMember, position: Int) {
        val requestOptions = RequestOptions().centerCrop().let { options ->
            if (position == 0) {
                options.transform(CircleCrop(), CircleWithBorder(holder.avatar.context))
            } else {
                options.transform(CircleCrop())
            }
        }
        Glide.with(holder.avatar)
            .load(AppUtil.unitUrl(currentItem.groupMemberAvatar))
            .apply(requestOptions)
            .into(holder.avatar)
    }

    fun submitData(admin: Boolean, list: MutableList<GroupMember>?) {
        val data = mutableListOf<GroupMember>()
        list?.let { data.addAll(it) }
        this.isAdmin = admin
        if (isAdmin) {
            val addGroup = GroupMember()
            addGroup.groupMemberNickname = "添加组员"
            addGroup.groupMemberId = GroupMember.AddId.toString()
            data.add(addGroup)
            val subGroup = GroupMember()
            subGroup.groupMemberNickname = "删除组员"
            subGroup.groupMemberId = GroupMember.SubId.toString()
            data.add(subGroup)
        }
        submitList(data)
    }

    fun setOnAddOrSubMemberListener(listener: OnAddOrSubMemberListener) {
        event = listener
    }

    fun interface OnAddOrSubMemberListener {
        fun onAddOrSubMember(value: Int)
    }
}