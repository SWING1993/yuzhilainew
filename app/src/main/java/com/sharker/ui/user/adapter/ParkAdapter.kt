package com.sharker.ui.user.adapter

import android.app.Dialog
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.BaseViewHolder
import com.common.anko.dp
import com.sharker.R
import com.sharker.bean.ParkInfo
import com.sharker.bean.user.SelfInfo
import com.sharker.util.AppUtil

class ParkAdapter : BaseQuickAdapter<ParkInfo?, BaseViewHolder>(R.layout.item_park) {
    private var mOnItemSingleClickListener: ((id: ParkInfo, img: ImageView) -> Unit)? = null


    override fun convert(holder: BaseViewHolder, item: ParkInfo?) {
        holder.setText(R.id.tv_park_title, item?.title)
        holder.setText(R.id.tv_park_introduce, item?.subtitle)
        holder.setText(R.id.tv_time, item?.startTime)
        Glide.with(holder.itemView.context).load(AppUtil.unitUrl(item?.qrcodeImage))
            .transform(RoundedCorners(3.dp)).placeholder(R.mipmap.icon_default_short)
            .error(R.mipmap.icon_default_short).into(holder.getView(R.id.iv_park_code))
        holder.getView<ConstraintLayout>(R.id.cl_park).setOnClickListener {
            item?.let {
                mOnItemSingleClickListener?.invoke(it, holder.getView<ImageView>(R.id.iv_park_code))
            }
        }
    }

    fun setOnItemSingleClickListener(block: (item: ParkInfo, img: ImageView) -> Unit) {
        mOnItemSingleClickListener = block
    }

}