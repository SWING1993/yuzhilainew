package com.sharker.ui.user.adapter


import android.opengl.Visibility
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.isVisible
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.BaseViewHolder
import com.common.anko.dp
import com.sharker.R
import com.sharker.bean.user.Menu
import com.sharker.bean.user.SelfInfo
import com.sharker.ui.main.MainContract.View
import com.sharker.ui.user.utils.ReadStateManager
import com.sharker.util.AppUtil
import com.sharker.util.TimeUtil.getLongDate


class SelfAdapter : BaseQuickAdapter<Menu?, BaseViewHolder>(R.layout.item_self) {
    private var mOnItemSingleClickListener: ((id: Menu,img:ImageView) -> Unit)? = null

    override fun convert(holder: BaseViewHolder, item: Menu?) {
        holder.setText(R.id.tv_item_title, item?.title)
        Glide.with(holder.itemView.context).load(AppUtil.unitUrl(item?.icon ?: ""))
            .transform(RoundedCorners(3.dp)).placeholder(R.mipmap.icon_default_short)
            .error(R.mipmap.icon_default_short).into(holder.getView<ImageView>(R.id.iv_item_pic))
        //我这边维护一个badgeTime，你们那边维护一个clearTime，如果badgeTime!=null &&badgeTime>clearTime，就显示徽标，否则不显示
        holder.getView<ImageView>(R.id.dotImageView).isVisible=
            item?.badgeTime != null && getLongDate(item?.badgeTime) > ReadStateManager(mContext).getReadTime(item.title)
        holder.getView<ConstraintLayout>(R.id.cl_self).setOnClickListener {
            item?.let {
                mOnItemSingleClickListener?.invoke(it,holder.getView<ImageView>(R.id.dotImageView))
            }
        }
    }

    fun setOnItemSingleClickListener(block: (item: Menu,img:ImageView) -> Unit) {
        mOnItemSingleClickListener = block
    }

}