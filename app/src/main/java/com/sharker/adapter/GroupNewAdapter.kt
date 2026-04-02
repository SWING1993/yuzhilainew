package com.sharker.adapter

import android.graphics.drawable.Drawable
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.RequestBuilder
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.request.RequestOptions
import com.common.anko.*
import com.sharker.R
import com.sharker.bean.GroupJoiner
import com.sharker.util.AppUtil
import com.sharker.util.CircleWithBorder

/**
 * @description:
 * @author:  79120
 * @date :   2022/12/7 14:49
 */
class GroupNewAdapter(data: GroupJoiner) : RecyclerView.Adapter<GroupNewAdapter.Vh>() {
    private val mData: MutableList<GroupJoiner> = mutableListOf(data, GroupJoiner("添加组员",null,null,null))
    private var event:OnGroupInvitedListener?=null

    fun setOnGroupInvitedListener(listener: OnGroupInvitedListener){
        event=listener
    }

    inner class Vh(root: LinearLayout) : RecyclerView.ViewHolder(root) {
        val avatar = root.ImageView {
            layoutParams = LinearLayout.LayoutParams(32.dp, 32.dp)
        }
        val nickname = root.TextView {
            layoutParams = LinearLayout.LayoutParams(wrap_content, wrap_content).also { lp ->
                lp.topMargin = 10.dp
            }
            maxWidth = 60.dp
            ellipsize = ellipsize_end
            textSize = 10F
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
        val currentItem = mData[position]
        inflaterImage(holder, currentItem, position)
        holder.nickname.text_color_res =
            if (currentItem.joinerId == null) R.color.main_color else R.color.color666666
        holder.nickname.text = currentItem.joinerName
        if (position == itemCount - 1) {
            holder.itemView.setOnClickListener { event?.onGroupInvited() }
        } else {
            holder.itemView.setOnClickListener(null)
        }
    }

    private fun inflaterImage(holder: Vh, currentItem: GroupJoiner, position: Int) {
        val request = if (currentItem.joinerId == null) {
            Glide.with(holder.avatar).load(R.drawable.ic_group_add)
        } else {
            Glide.with(holder.avatar).load(AppUtil.unitUrl(currentItem.joinerAvatar))
        }
        val requestOptions = RequestOptions().centerCrop().let { options ->
            if (position == 0) {
                options.transform(CircleCrop(), CircleWithBorder(holder.avatar.context))
            } else {
                options.transform(CircleCrop())
            }
        }
        val thumbnail: RequestBuilder<Drawable> = Glide.with(holder.avatar)
            .load(R.drawable.placeholder_image)
            .apply(requestOptions)
        request.thumbnail(thumbnail)
            .error(thumbnail)
            .apply(requestOptions)
            .into(holder.avatar)
    }

    fun addData(list: List<GroupJoiner>?) {
        if (!list.isNullOrEmpty()) {
            val lastItemCount = itemCount
            mData.addAll(lastItemCount - 1, list)
            notifyItemRangeInserted(lastItemCount - 1, list.size)
        }
    }

    override fun getItemCount(): Int {
        return mData.size
    }

    fun getJoinerIds(): Array<String> {
        return mData.dropLast(1).mapNotNull { it.joinerId }.toTypedArray()
    }

    fun interface OnGroupInvitedListener{
        fun onGroupInvited()
    }
}