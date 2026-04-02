package com.sharker.adapter

import android.graphics.drawable.Drawable
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.RequestBuilder
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.request.RequestOptions
import com.common.anko.ImageView
import com.common.anko.dp
import com.sharker.R
import com.sharker.bean.group.GroupMember
import com.sharker.util.AppUtil
import com.sharker.util.CircleWithBorder

/**
 * @description:
 * @author:  79120
 * @date :   2022/12/8 17:05
 */
class GroupAvatarAdapter : ListAdapter<GroupMember, GroupAvatarAdapter.Vh>(GroupMember.differ) {

    inner class Vh(val root: ImageView) : RecyclerView.ViewHolder(root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(parent.ImageView(autoAdd = false) {
            layoutParams = RecyclerView.LayoutParams(32.dp, 32.dp).also { it.marginEnd = 6.dp }
        })
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val currentItem = getItem(position)
        inflaterImage(holder, currentItem, position)
    }

    private fun inflaterImage(holder: Vh, currentItem: GroupMember, position: Int) {

        val requestOptions = RequestOptions().centerCrop().let { options ->
            if (position == 0) {
                options.transform(CircleCrop(), CircleWithBorder(holder.root.context))
            } else {
                options.transform(CircleCrop())
            }
        }
        val thumbnail: RequestBuilder<Drawable> = Glide.with(holder.root)
            .load(R.drawable.placeholder_image)
            .apply(requestOptions)
        Glide.with(holder.root).load(AppUtil.unitUrl(currentItem.groupMemberAvatar))
            .thumbnail(thumbnail)
            .error(thumbnail)
            .apply(requestOptions)
            .into(holder.root)
    }

}