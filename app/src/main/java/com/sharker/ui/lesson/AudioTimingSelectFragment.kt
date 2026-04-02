package com.sharker.ui.lesson

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.common.anko.*
import com.common.decoration.RecyclerLinearDivider
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.sharker.R
import com.sharker.adapter.RecyclerCommonAdapter
import com.sharker.viewmodel.AudioBrowseViewModel
import com.sharker.voice.Timing_Close
import com.sharker.voice.Timing_Complete
import com.sharker.voice.Timing_Sixty
import com.sharker.voice.Timing_Thirty
import org.koin.androidx.viewmodel.ext.android.sharedViewModel

/**
 * @description:
 * @author:  79120
 * @date :   2022/7/13 15:35
 */
class AudioTimingSelectFragment : BottomSheetDialogFragment() {
    private val viewModel by sharedViewModel<AudioBrowseViewModel>()
    private val recyclerAdapter by lazy {
        val arrays = mutableListOf("不开启", "30分钟", "60分钟", "播完本节")
        RecyclerCommonAdapter(arrays) { desc ->
            val timing = when (desc) {
                arrays[1] -> Timing_Thirty
                arrays[2] -> Timing_Sixty
                arrays[3] -> Timing_Complete
                else -> Timing_Close
            }
            viewModel.setTime(timing)
            dismiss()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return LinearLayout {
            layoutParams = ViewGroup.LayoutParams(match_parent, wrap_content)
            orientation = vertical

            TextView {
                layoutParams = ViewGroup.LayoutParams(wrap_content, wrap_content)
                padding_start = 12
                padding_top = 20
                padding_bottom = 10
                textStyle = bold
                textSize = 15F
                text = getString(R.string.play_timing)
            }

            RecyclerView {
                layoutParams = ViewGroup.LayoutParams(match_parent, wrap_content)
                layoutManager = LinearLayoutManager(context)
                adapter = recyclerAdapter
                addItemDecoration(RecyclerLinearDivider())
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val viewParent = view.parent as View
        viewParent.setBackgroundResource(R.drawable.bg_dialog_bottom)
        viewModel.getTiming().let {
            val timing = when (it) {
                Timing_Thirty -> "30分钟"
                Timing_Sixty -> "60分钟"
                Timing_Complete -> "播完本节"
                else -> "不开启"
            }
            recyclerAdapter.notifyPlayingItem(timing)
        }
    }

    companion object {
        fun newInstance(): AudioTimingSelectFragment {
            return AudioTimingSelectFragment()
        }
    }
}