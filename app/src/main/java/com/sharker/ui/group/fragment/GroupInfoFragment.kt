package com.sharker.ui.group.fragment

import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableString
import android.text.format.DateUtils
import android.text.style.AbsoluteSizeSpan
import android.text.style.StyleSpan
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.common.anko.span_format
import com.common.property.Property.viewBinding
import com.sharker.R
import com.sharker.adapter.GroupInfoAdapter
import com.sharker.bean.ApiResult
import com.sharker.bean.group.Group
import com.sharker.bean.group.GroupMember
import com.sharker.databinding.FragmentGroupInfoBinding
import com.sharker.ui.group.activity.MemberDetailActivity
import com.sharker.viewmodel.GroupDetailViewModel
import org.koin.androidx.viewmodel.ext.android.sharedStateViewModel

class GroupInfoFragment : Fragment(R.layout.fragment_group_info) {
    private val binding by viewBinding(FragmentGroupInfoBinding::bind)
    private val viewModel by sharedStateViewModel<GroupDetailViewModel>()
    private val rvAdapter by lazy {
        GroupInfoAdapter {
            MemberDetailActivity.launch(context, it)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rv.layoutManager = LinearLayoutManager(context)
        binding.rv.adapter = rvAdapter
        viewModel.groupData.observe(viewLifecycleOwner) { setDataUI(it) }
    }

    private fun setDataUI(data: ApiResult<Group>) {
        data.doOnSuccessWithValue { detail ->
            rvAdapter.submitList(detail.groupMembers)
            detail.groupMembers?.find { it.groupMemberId == viewModel.userData?.userId }?.let { target ->
                setTime(target.albumPageStaySeconds * 1000)
                setRank((detail.groupMembers!!.indexOf(target) + 1).toString())
            }
        }
    }

    private fun setTime(millis: Long) {
        val time: String
        val spanStr = if (millis >= DateUtils.HOUR_IN_MILLIS) {
            time = String.format("%.2f", millis / 3600000F)
            SpannableString("$time 小时\n学习时长")
        } else if (millis >= DateUtils.MINUTE_IN_MILLIS) {
            time = String.format("%.2f", millis / 60000F)
            SpannableString("$time 分钟\n学习时长")
        } else {
            time = String.format("%.2f", millis / 1000F)
            SpannableString("$time 秒\n学习时长")
        }

        spanStr.setSpan(
            AbsoluteSizeSpan(36, true), 0, time.length, span_format
        )
        spanStr.setSpan(
            AbsoluteSizeSpan(13, true), time.length, spanStr.length, span_format
        )
        spanStr.setSpan(StyleSpan(Typeface.BOLD), 0, time.length, span_format)
        binding.tv1.text = spanStr
    }

    private fun setRank(rank: String) {
        val spanStr = SpannableString("$rank 名\n组内排名")
        spanStr.setSpan(
            AbsoluteSizeSpan(36, true), 0, rank.length, span_format
        )
        spanStr.setSpan(AbsoluteSizeSpan(13, true), rank.length, spanStr.length, span_format)
        spanStr.setSpan(StyleSpan(Typeface.BOLD), 0, rank.length, span_format)
        binding.tv2.text = spanStr
    }

    private fun kickSuccess(result: Pair<Int, List<String>>) {
        val succeedIds = result.second
        val currentData = viewModel.groupData.value?.result?.groupMembers ?: return
        val filterGroups = currentData.filterNot { succeedIds.contains(it.groupMemberId) }
        rvAdapter.submitList(filterGroups.toMutableList())
    }

    private fun joinSuccess(result: Pair<Int, List<GroupMember>>) {
        val succeedIds = result.second
        rvAdapter.submitList(succeedIds)
    }

}