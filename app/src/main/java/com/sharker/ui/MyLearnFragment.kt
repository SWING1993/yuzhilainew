package com.sharker.ui

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.SpannableString
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.AbsoluteSizeSpan
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.view.View
import androidx.fragment.app.Fragment
import com.common.anko.corner
import com.common.anko.dp
import com.common.anko.onClick
import com.common.anko.span_format
import com.common.property.Property.viewBinding
import com.sharker.R
import com.sharker.databinding.FragmentMyLearnBinding
import com.sharker.ui.group.activity.MyGroupActivity
import com.sharker.ui.lesson.activity.CollegeCourseActivity
import com.sharker.util.AppUtil
import com.sharker.util.ContextExt.color
import com.sharker.viewmodel.LearnViewModel
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import splitties.intents.start

/**
 * @description:
 * @author:  79120
 * @date :   2022/11/10 14:20
 */
class MyLearnFragment : Fragment(R.layout.fragment_my_learn) {
    private val binding by viewBinding(FragmentMyLearnBinding::bind)
    private val viewModel by sharedViewModel<LearnViewModel>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.bgTime.corner = 5F.dp
        binding.ivGroup.onClick = { startActivity(Intent(context, MyGroupActivity::class.java)) }
        viewModel.learnData.observe(viewLifecycleOwner) { learns ->
            var skillTime = 0
            var manageTime = 0
            var marketTime = 0
            var dataTime = 0
            var freeTime = 0
            var totalTime = 0
            for (index in learns.indices) {
                val element = learns[index]
                totalTime += element.staySeconds
                when (index) {
                    0 -> skillTime = element.staySeconds
                    1 -> manageTime = element.staySeconds
                    2 -> marketTime = element.staySeconds
                    3 -> dataTime = element.staySeconds
                    4 -> freeTime = element.staySeconds
                }
            }
            binding.tvTotal.text = AppUtil.formatDuration((totalTime * 1000).toLong())
            if (totalTime == 0) {
                val span = SpannableString("您还未学习任何课程，现在去学习>>")
                val colorNormal = ForegroundColorSpan(requireContext().color(R.color.color666666))
                span.setSpan(colorNormal, 0, 12, span_format)
                span.setSpan(ClickSpan(), 12, 15, span_format)
                binding.tvSkill.highlightColor = Color.TRANSPARENT
                binding.tvSkill.movementMethod = LinkMovementMethod.getInstance()
                binding.tvSkill.text = span
            } else {
                binding.tvSkill.text =
                    createSpan("技能课程", AppUtil.formatDuration((skillTime * 1000).toLong()))
                binding.tvManage.text =
                    createSpan("管理课程", AppUtil.formatDuration((manageTime * 1000).toLong()))
                binding.tvMarket.text =
                    createSpan("营销课程", AppUtil.formatDuration((marketTime * 1000).toLong()))
                binding.tvData.text =
                    createSpan("58大数据", AppUtil.formatDuration((dataTime * 1000).toLong()))
                binding.tvFree.text =
                    createSpan("免费课程", AppUtil.formatDuration((freeTime * 1000).toLong()))
            }
        }
    }

    private fun createSpan(desc: String, time: String): SpannableString {
        val span = SpannableString("$desc\n$time")
        val colorNormal = ForegroundColorSpan(requireContext().color(R.color.color666666))
        val sizeNormal = AbsoluteSizeSpan(13, true)
        val colorSpecial = ForegroundColorSpan(requireContext().color(R.color.mine_shaft))
        val sizeSpecial = AbsoluteSizeSpan(16, true)
        span.setSpan(colorNormal, 0, desc.length, span_format)
        span.setSpan(sizeNormal, 0, desc.length, span_format)
        span.setSpan(colorSpecial, desc.length, span.length, span_format)
        span.setSpan(sizeSpecial, desc.length, span.length, span_format)
        return span
    }

    private inner class ClickSpan : ClickableSpan() {
        override fun onClick(widget: View) {
            start(CollegeCourseActivity)
        }

        override fun updateDrawState(ds: TextPaint) {
            super.updateDrawState(ds)
            ds.isUnderlineText = false
            ds.color = Color.parseColor("#F66C5E")
        }
    }
}