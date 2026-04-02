package com.sharker.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.common.anko.corner
import com.common.anko.dp
import com.common.anko.horizontal
import com.common.anko.onClick
import com.sharker.R
import com.sharker.bean.group.Group
import com.sharker.databinding.ItemGroupBinding
import com.sharker.util.AppUtil
import java.lang.ref.WeakReference

/**
 * @description:
 * @author:  79120
 * @date :   2022/12/8 16:36
 */
class GroupAdapter : RecyclerView.Adapter<GroupAdapter.Vh>() {
    private val mData = mutableListOf<Group>()
    private var inflaterRef: WeakReference<LayoutInflater>? = null
    private var event: ((Group) -> Unit)? = null

    fun setOnItemClickListener(listener: (Group) -> Unit) {
        event = listener
    }

    inner class Vh(val vb: ItemGroupBinding) : RecyclerView.ViewHolder(vb.root) {
        var currentGroup: Group? = null
        var itemAdapter: GroupAvatarAdapter = GroupAvatarAdapter()

        init {
            itemView.onClick = {
                currentGroup?.let { event?.invoke(it) }
            }
            vb.label.corner = 2F.dp
            vb.rv.layoutManager = LinearLayoutManager(itemView.context).also { it.orientation = horizontal }
            vb.rv.adapter = itemAdapter
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        val inflater = inflaterRef?.get() ?: LayoutInflater.from(parent.context)
        return Vh(ItemGroupBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val currentData = mData[position]
        holder.currentGroup = currentData
        val transforms = Glide.with(holder.itemView)
            .load(R.mipmap.icon_yuzhilai_normal)
            .centerCrop().transform(RoundedCorners(8.dp))
        Glide.with(holder.itemView)
            .load(AppUtil.unitUrl(currentData.groupAvatar))
            .thumbnail(transforms)
            .error(transforms)
            .transform(CenterCrop(), RoundedCorners(8.dp))
            .into(holder.vb.head)
        holder.vb.name.text = currentData.groupName
        holder.vb.label.text = String.format("小组共%d人", currentData.groupMembers?.size ?: 0)
        holder.itemAdapter.submitList(currentData.groupMembers)
    }

    override fun getItemCount(): Int {
        return mData.size
    }

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        inflaterRef = WeakReference(LayoutInflater.from(recyclerView.context))
    }

    fun submitData(data: List<Group>) {
        if (mData.isNotEmpty()) {
            val lastItemCount = itemCount
            mData.clear()
            notifyItemRangeRemoved(0, lastItemCount)
        }
        mData.addAll(data)
        notifyItemRangeInserted(0, data.size)
    }

    fun modifyTheItem(data: Group) {
        val index = mData.indexOfFirst { it.groupId == data.groupId }
        if (index != -1) {
            mData[index] = data
            notifyItemChanged(index)
        }
    }

    fun addData(data: Group) {
        val lastItemCount = itemCount
        mData.add(data)
        notifyItemRangeInserted(lastItemCount, 1)
    }

    fun removeItemById(groupId: Int) {
        val index = mData.indexOfFirst { it.groupId == groupId }
        if (index != -1) {
            mData.removeAt(index)
            notifyItemRemoved(index)
        }
    }
}