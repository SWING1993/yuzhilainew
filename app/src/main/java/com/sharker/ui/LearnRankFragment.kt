package com.sharker.ui

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout.LayoutParams
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.common.anko.*
import com.common.decoration.RecyclerLinearDivider
import com.common.property.Property.viewBinding
import com.sharker.R
import com.sharker.adapter.LearnRankAdapter
import com.sharker.bean.course.Rank
import com.sharker.databinding.FragmentLearnRankBinding
import com.sharker.util.AppUtil
import com.sharker.util.ContextExt.color
import com.sharker.viewmodel.LearnViewModel
import org.koin.androidx.viewmodel.ext.android.sharedViewModel

/**
 * @description:
 * @author:  79120
 * @date :   2022/11/10 14:21
 */
class LearnRankFragment : Fragment(R.layout.fragment_learn_rank) {
    private val binding by viewBinding(FragmentLearnRankBinding::bind)
    private val viewModel by sharedViewModel<LearnViewModel>()
    private val recyclerAdapter by lazy { LearnRankAdapter() }
    private val drawables =
        intArrayOf(R.drawable.ic_rank1, R.drawable.ic_rank2, R.drawable.ic_rank3)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupPagers()
        binding.root.corner = 5F.dp
        binding.flLabel.background = shape {
            gradientType = GradientDrawable.LINEAR_GRADIENT
            useLevel = true
            colors = intArrayOf(Color.parseColor("#f2ac73"), Color.parseColor("#fb9284"))
            corner_radius = 15.dp
            orientation = GradientDrawable.Orientation.TR_BL
        }
        binding.tvTag.background = shape {
            gradientType = GradientDrawable.LINEAR_GRADIENT
            useLevel = true
            colors = intArrayOf(Color.parseColor("#FFB845"), Color.parseColor("#FFA000"))
            corner_radius = 2.dp
            orientation = GradientDrawable.Orientation.TR_BL
        }
        binding.flTop.background = shape {
            gradientType = GradientDrawable.LINEAR_GRADIENT
            useLevel = true
            colors = intArrayOf(Color.parseColor("#FFE6E4"), Color.parseColor("#FFFFFF"))
            orientation = GradientDrawable.Orientation.BOTTOM_TOP
        }
        binding.rv.layoutManager = LinearLayoutManager(context)
        binding.rv.adapter = recyclerAdapter
        binding.rv.addItemDecoration(RecyclerLinearDivider(12.dp, Color.TRANSPARENT))
        binding.tvName.text = viewModel.userInfo?.userNickname
        Glide.with(this)
            .load(AppUtil.unitUrl(viewModel.userInfo?.userAvatar))
            .placeholder(R.drawable.ic_default_avatar)
            .transform(CircleCrop())
            .into(binding.ivHead)
        viewModel.learnData.observe(viewLifecycleOwner) { learns ->
            val element = learns[0]
            notifyItemData(element.rank, element.staySeconds, element.allRanks)
        }
    }

    private fun notifyItemData(rank: Int, stays: Int, ranks: List<Rank>?) {
        if (rank in 1..3) {
            binding.tvRank.visibility = gone
            binding.ivRank.visibility = visible
            binding.ivRank.src = drawables[rank - 1]
        } else if (rank < 0) {
            binding.tvRank.visibility = visible
            binding.ivRank.visibility = gone
            binding.tvRank.text = "未上榜"
            binding.tvRank.updateLayoutParams<LayoutParams> { width = wrap_content }
            binding.tvRank.background = null
        } else {
            binding.tvRank.visibility = visible
            binding.ivRank.visibility = gone
            binding.tvRank.text = rank.toString()
            binding.tvRank.updateLayoutParams<LayoutParams> { width = 24.dp }
            binding.tvRank.background_color_res = R.color.colorECECEC
            binding.tvRank.corner = 12F.dp
        }
        binding.tvTime.text = AppUtil.formatDuration((stays * 1000).toLong()).plus("小时")
        recyclerAdapter.submitList(ranks) {
            binding.rv.scrollToPosition(0)
        }
    }

    private fun setupPagers() {
        val colors = intArrayOf(
            requireContext().color(R.color.colorF66C5E),
            requireContext().color(R.color.color909090)
        )
        val states = arrayOf(
            intArrayOf(android.R.attr.state_checked),
            intArrayOf(-android.R.attr.state_checked)
        )
        val stateColor = ColorStateList(states, colors)
        binding.rb1.setTextColor(stateColor)
        binding.rb2.setTextColor(stateColor)
        binding.rb3.setTextColor(stateColor)
        binding.rb4.setTextColor(stateColor)
        binding.rb5.setTextColor(stateColor)
        var checkedButton = binding.rb1
        binding.indicator.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.rb1 -> {
                    if (checkedButton.id != checkedId) {
                        checkedButton.background_color_res = R.color.colorF2F2F2
                        binding.rb1.setBackgroundColor(Color.WHITE)
                        checkedButton = binding.rb1
                    }
                    setCurrentData(0)
                }
                R.id.rb2 -> {
                    if (checkedButton.id != checkedId) {
                        checkedButton.background_color_res = R.color.colorF2F2F2
                        binding.rb2.setBackgroundColor(Color.WHITE)
                        checkedButton = binding.rb2
                    }
                    setCurrentData(1)
                }
                R.id.rb3 -> {
                    if (checkedButton.id != checkedId) {
                        checkedButton.background_color_res = R.color.colorF2F2F2
                        binding.rb3.setBackgroundColor(Color.WHITE)
                        checkedButton = binding.rb3
                    }
                    setCurrentData(2)
                }
                R.id.rb4 -> {
                    if (checkedButton.id != checkedId) {
                        checkedButton.background_color_res = R.color.colorF2F2F2
                        binding.rb4.setBackgroundColor(Color.WHITE)
                        checkedButton = binding.rb4
                    }
                    setCurrentData(3)
                }
                R.id.rb5 -> {
                    if (checkedButton.id != checkedId) {
                        checkedButton.background_color_res = R.color.colorF2F2F2
                        binding.rb5.setBackgroundColor(Color.WHITE)
                        checkedButton = binding.rb5
                    }
                    setCurrentData(4)
                }
            }
        }
    }

    private fun setCurrentData(index: Int) {
        val learn = viewModel.learnData.value?.get(index) ?: return
        notifyItemData(learn.rank, learn.staySeconds, learn.allRanks)
    }
}