package com.sharker.ui.user.adapter


import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.BaseViewHolder
import com.common.anko.dp
import com.sharker.R
import com.sharker.bean.user.TeachInfo
import com.sharker.util.AppUtil
import com.sharker.util.DensityUtils


class TeachAdapter : BaseQuickAdapter<TeachInfo?, BaseViewHolder>(R.layout.item_teach) {
    private var mOnItemSingleClickListener: ((id: TeachInfo) -> Unit)? = null

    override fun convert(holder: BaseViewHolder, item: TeachInfo?) {
        holder.setText(R.id.tv_teach_title, item?.title ?: "")
        holder.setText(R.id.tv_teach_content, item?.intro ?: "")
        holder.setText(R.id.tv_time, item?.createTime ?: "")
        val screenWidth = DensityUtils.getDisplayDensity(mContext)
        if ((item?.scale)?.toFloat() ?: 0f < 1.0) {

            val imageView = holder.getView<ImageView>(R.id.iv_teach_video)
            val params = imageView.layoutParams
            params.width = (120 * screenWidth).toInt()
            params.height = (160 * screenWidth).toInt()
            imageView.layoutParams = params

        } else {
            val imageView = holder.getView<ImageView>(R.id.iv_teach_video)
            val params = imageView.layoutParams
            params.width = (160 * screenWidth).toInt()
            params.height = (90 * screenWidth).toInt()
            imageView.layoutParams = params


        }
        Glide.with(holder.itemView.context).load(AppUtil.unitUrl(item?.cover ?: ""))
            .transform(RoundedCorners(3.dp)).placeholder(R.mipmap.icon_default_short)
            .error(R.mipmap.icon_default_short).into(holder.getView<ImageView>(R.id.iv_teach_video))
        holder.getView<ConstraintLayout>(R.id.cl_teach).setOnClickListener {
            item?.let {
                mOnItemSingleClickListener?.invoke(it)
            }
        }
    }

    fun setOnItemSingleClickListener(block: (item: TeachInfo) -> Unit) {
        mOnItemSingleClickListener = block
    }

}