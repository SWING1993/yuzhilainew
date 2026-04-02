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
import org.koin.androidx.viewmodel.ext.android.sharedViewModel

/**
 * @description:
 * @author:  79120
 * @date :   2022/7/12 17:08
 */
class AudioSpeedSelectFragment : BottomSheetDialogFragment() {
    private val viewModel by sharedViewModel<AudioBrowseViewModel>()
    private val recyclerAdapter by lazy {
        val arrays = mutableListOf("0.5x", "0.75x", "1x", "1.25x", "1.5x", "2x")
        RecyclerCommonAdapter(arrays) {
            viewModel.setSpeed(it.toString())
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
                text = getString(R.string.play_speed)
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
        viewModel.getSpeed().let {
            recyclerAdapter.notifyPlayingItem(it.toBigDecimal().stripTrailingZeros().toPlainString()+"x")
        }
    }

    companion object {
        fun newInstance(): AudioSpeedSelectFragment {
            return AudioSpeedSelectFragment()
        }
    }
}