package com.common.banner.adapter

import android.annotation.SuppressLint
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.common.R
import com.common.banner.config.BannerConfig
import com.common.banner.holder.IViewHolder
import com.common.banner.listener.OnBannerListener
import com.common.banner.util.BannerUtils

abstract class BannerAdapter<T, VH : RecyclerView.ViewHolder>(
    datas: List<T>?
) : RecyclerView.Adapter<VH>(), IViewHolder<T, VH> {
    private var mDatas: List<T>? = datas
    private var mOnBannerListener: OnBannerListener<T>? = null
    private var mIncreaseCount = BannerConfig.INCREASE_COUNT

    /**
     * 设置实体集合（可以在自己的adapter自定义，不一定非要使用
     */
    @SuppressLint("NotifyDataSetChanged")
    fun setDatas(datas: List<T>?) {
        mDatas = datas ?: emptyList()
        notifyDataSetChanged()
    }

    /**
     * 获取指定的实体（可以在自己的adapter自定义，不一定非要使用）
     */
    fun getData(position: Int): T? {
        return mDatas?.get(position)
    }

    /**
     * 获取指定的实体（可以在自己的adapter自定义，不一定非要使用）
     *
     * @param position 这里传的position不是真实的，获取时转换了一次
     * @return
     */
    fun getRealData(position: Int): T? {
        return mDatas?.get(getRealPosition(position))
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val real = getRealPosition(position)
        val data = mDatas?.get(real) ?: return
        holder.itemView.setTag(R.id.banner_data_key, data)
        holder.itemView.setTag(R.id.banner_pos_key, real)
        onBindView(holder, data, real, realCount)
        holder.itemView.setOnClickListener {
            mOnBannerListener?.onBannerClick(data, real)
        }
    }

    @Suppress("UNCHECKED_CAST")
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val vh: VH = onCreateHolder(parent, viewType)
        vh.itemView.setOnClickListener {
            val data = vh.itemView.getTag(R.id.banner_data_key) as T
            val real = vh.itemView.getTag(R.id.banner_pos_key) as Int
            mOnBannerListener?.onBannerClick(data, real)
        }
        return vh
    }

    override fun getItemCount(): Int {
        return if (realCount > 1) realCount + mIncreaseCount else realCount
    }

    val realCount: Int
        get() = if (mDatas == null) 0 else mDatas!!.size

    fun getRealPosition(position: Int): Int {
        return BannerUtils.getRealPosition(
            mIncreaseCount == BannerConfig.INCREASE_COUNT,
            position,
            realCount
        )
    }

    fun setOnBannerListener(listener: OnBannerListener<T>?) {
        mOnBannerListener = listener
    }

    fun setIncreaseCount(increaseCount: Int) {
        mIncreaseCount = increaseCount
    }
}