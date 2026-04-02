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

/**
 * @description:
 * @author:  79120
 * @date :   2022/12/6 15:48
 */
class GroupInfoAdapter(private val event: (GroupMember) -> Unit) :
    ListAdapter<GroupMember, GroupInfoAdapter.Vh>(GroupMember.differ) {

    inner class Vh(root: LinearLayout) : RecyclerView.ViewHolder(root) {
        var currentData: GroupMember? = null
        val avatar = root.ImageView {
            layoutParams = LinearLayout.LayoutParams(40.dp, 40.dp)
        }
        val nickname = root.TextView {
            layoutParams = LinearLayout.LayoutParams(wrap_content, wrap_content).also { lp ->
                lp.marginStart = 15.dp
            }
            text_color_res = R.color.color666666
            textSize = 14F
        }

        init {
            itemView.onClick = { currentData?.let(event) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(parent.LinearLayout(autoAdd = false) {
            layoutParams = RecyclerView.LayoutParams(match_parent, 55.dp)
            orientation = horizontal
            setPadding(15.dp, 0, 15.dp, 0)
            gravity = gravity_center_vertical
        })
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val currentItem = getItem(position)
        holder.currentData = currentItem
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
        Glide.with(holder.avatar)
            .load(AppUtil.unitUrl(currentItem.groupMemberAvatar))
            .thumbnail(thumbnail)
            .error(thumbnail)
            .apply(requestOptions)
            .into(holder.avatar)
        holder.nickname.text = currentItem.groupMemberNickname
    }
}