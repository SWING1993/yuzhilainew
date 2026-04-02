package com.sharker.ui.entry.adapter


import android.os.CountDownTimer
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import android.util.Log
import android.util.SparseArray
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.common.anko.dp
import com.sharker.R
import com.sharker.bean.NoteForAdapter
import com.sharker.bean.SpellGroupEntity
import com.sharker.databinding.ItemSpellGroupBinding
import com.sharker.util.AppUtil
import com.sharker.util.NumberUtils
import com.sharker.util.TimeUtil.getCountTimeByLong
import com.sharker.util.TimeUtil.getLongDate
import com.sharker.util.ViewUtil
import org.koin.core.component.getScopeName
import splitties.views.onClick


class SpellGroupAdapter(private val event: (SpellGroupEntity) -> Unit) :
    PagingDataAdapter<SpellGroupEntity, SpellGroupAdapter.ViewHolder>(SpellGroupEntity.differ) {
    private val countDownMap: SparseArray<CountDownTimer>? = SparseArray()
    private var mOnItemSingleCancelClickListener: ((spellGroupEntity: SpellGroupEntity) -> Unit)? =
        null
    private var mOnItemSingleShareClickListener: ((spellGroupEntity: SpellGroupEntity) -> Unit)? =
        null

    private var mOnItemSingleEndClickListener: ((spellGroupEntity: SpellGroupEntity) -> Unit)? =
        null
    inner class ViewHolder(binding: ItemSpellGroupBinding) : RecyclerView.ViewHolder(binding.root) {
        var currentData: SpellGroupEntity? = null
        val imgSpellGroupIcon: ImageView = binding.imgSpellGroupIcon

        var countDownTimer: CountDownTimer? = null
        val tvSpellGroupTime: TextView = binding.tvSpellGroupTime
        val tvSpellGroupPrice: TextView = binding.tvSpellGroupPrice
        val tvSpellGroupStatus: TextView = binding.tvSpellGroupStatus
        val tvSpellGroupTitle: TextView = binding.tvSpellGroupTitle
        val tvSpellGroupMembercount: TextView = binding.tvSpellGroupMembercount
        val tvSpellGroupCountdown: TextView = binding.tvSpellGroupCountdown
        val tvSpellGroupCancel: TextView = binding.tvSpellGroupCancel
        val tvSpellGroupShare: TextView = binding.tvSpellGroupShare
        val llSpellGroup: LinearLayout = binding.llSpellGroup
        val tvSpellGroupShowStatus: TextView = binding.tvSpellGroupShowStatus
        var view: Unit = binding.root.onClick() {
            if (!ViewUtil.isFastClick()) {
                currentData?.let(event)
            }
        }
        var cancel: Unit = binding.tvSpellGroupCancel.onClick {
            if (!ViewUtil.isFastClick()) {
                currentData?.let { it ->
                    mOnItemSingleCancelClickListener?.invoke(it)
                }
            }
        }
    }

    fun setOnItemSingleCancelClickListener(block: (item: SpellGroupEntity) -> Unit) {
        mOnItemSingleCancelClickListener = block
    }
    fun setOnItemSingleEndClickListener(block: (item: SpellGroupEntity) -> Unit) {
        mOnItemSingleEndClickListener = block
    }
    fun setOnItemSingleShareClickListener(block: (item: SpellGroupEntity) -> Unit) {
        mOnItemSingleShareClickListener = block
    }
    fun cancelAllTimers() {
        if (countDownMap == null) {
            return
        }
        Log.e("TAG", "size :  " + countDownMap.size())
        var i = 0
        val length = countDownMap.size()
        while (i < length) {
            val cdt = countDownMap[countDownMap.keyAt(i)]
            cdt?.cancel()
            i++
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            ItemSpellGroupBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position) ?: return
        holder.currentData = item
        // 拼团记录：2-拼团成功  1-已成团审核中  0-拼团中  负1-拼团失败，不传groupStatus查全部，1或2随便传一个，返回的都是groupStatus=1和2的合集（因为1和2在你们页面上都被归为拼团成功）
        //成团时间和退款时间都用finishTime，开团时间用createTime
        //createTime（开团时间）、fullTime（成团时间）、finishTime（退款时间
        val redSpan = ForegroundColorSpan(
            ContextCompat.getColor(
                holder.itemView.context, R.color.colorF66C5E
            )
        )
        if (item?.groupStatus == 0) {
            holder.tvSpellGroupStatus?.text = "拼团中"
            holder.tvSpellGroupStatus?.setBackgroundResource(R.drawable.shape_solid_fff66c5e_r3)
            holder.tvSpellGroupTime?.text = "开团时间：${item.createTime?:""}"
            val count = (item.groupMemberCount ?: 0) - (item?.currentMemberCount ?: 0)
            holder.tvSpellGroupShowStatus.visibility = View.GONE
            holder.llSpellGroup.visibility = View.VISIBLE
            holder.tvSpellGroupMembercount.visibility = View.VISIBLE
            holder.tvSpellGroupMembercount?.text = "还差${count}人即可成团"
            val builder = SpannableStringBuilder(holder.tvSpellGroupMembercount.text.toString())
            builder.setSpan(redSpan, 2, 4, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
            holder.tvSpellGroupMembercount?.text = builder
            holder.tvSpellGroupShare.setOnClickListener {
                mOnItemSingleShareClickListener?.invoke(item)
            }
            var time: Long = getLongDate(item?.expiredTime)
            time -= System.currentTimeMillis()
            //将前一个缓存清除
            if (holder.countDownTimer != null) {
                holder.countDownTimer?.cancel()
            }
            if (time > 0) {
                holder.countDownTimer = object : CountDownTimer(time, 1000) {
                    override fun onTick(millisUntilFinished: Long) {
                        holder.tvSpellGroupCountdown.text =
                            "拼团倒计时：${getCountTimeByLong(millisUntilFinished)}"
                    }

                    override fun onFinish() {
                        holder.tvSpellGroupMembercount.visibility = View.GONE
                        holder.llSpellGroup.visibility = View.GONE
                        mOnItemSingleEndClickListener?.invoke(item)
                    }
                }.start()
                countDownMap?.put(holder.tvSpellGroupCountdown.hashCode(), holder.countDownTimer)
            } else {
                holder.llSpellGroup.visibility = View.GONE
                holder.tvSpellGroupMembercount.visibility = View.GONE
                mOnItemSingleEndClickListener?.invoke(item)

            }
        } else if (item?.groupStatus == -1) {
            holder.tvSpellGroupStatus?.text = "拼团失败"
            holder.tvSpellGroupStatus?.setBackgroundResource(R.drawable.shape_solid_ffef0707_r3)
            holder.tvSpellGroupTime?.text = "退款时间：${item?.finishTime?:""}"
            holder.llSpellGroup.visibility = View.GONE
            holder.tvSpellGroupMembercount.visibility = View.GONE
            holder.tvSpellGroupShowStatus.visibility = View.VISIBLE
            holder.tvSpellGroupShowStatus?.text = "已退款"
        } else {
            holder.tvSpellGroupStatus?.text = "拼团成功"
            holder.tvSpellGroupStatus?.setBackgroundResource(R.drawable.shape_solid_ff06bd03_r3)
            holder.tvSpellGroupTime?.text = "成团时间：${item?.fullTime?:""}"
            holder.llSpellGroup.visibility = View.GONE
            holder.tvSpellGroupMembercount.visibility = View.GONE
            holder.tvSpellGroupShowStatus.visibility = View.VISIBLE
            holder.tvSpellGroupShowStatus?.text = "已成团"
        }
        holder.tvSpellGroupTitle?.text = item.lectureInfo?.lectureTitle
        holder.tvSpellGroupPrice?.text =
            "￥" + item.lectureInfo?.groupPrice?.toLong()?.let { NumberUtils.changeF2Y(it) }
        Glide.with(holder.itemView.context).load(AppUtil.unitUrl(item.lectureInfo?.lectureCover))
            .transform(RoundedCorners(6.dp)).placeholder(R.mipmap.icon_default_short)
            .error(R.mipmap.icon_default_short).into(holder.imgSpellGroupIcon)
    }


}