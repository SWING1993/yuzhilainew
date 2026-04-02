package com.sharker.ui

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import com.common.anko.dp
import com.common.decoration.RecyclerLinearDivider
import com.common.property.Property.viewBinding
import com.sharker.R
import com.sharker.adapter.*
import com.sharker.databinding.FragmentLiveCourseBinding
import com.sharker.util.AppUtil
import com.sharker.viewmodel.LiveCourseViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import splitties.intents.start

class LiveCourseFragment : Fragment(R.layout.fragment_live_course) {
    private val binding by viewBinding(FragmentLiveCourseBinding::bind)
    private val viewModel by viewModel<LiveCourseViewModel>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.swipe.setOnRefreshListener {
            viewModel.getLiveList()
        }
        binding.rv.layoutManager = LinearLayoutManager(context)
        binding.rv.addItemDecoration(RecyclerLinearDivider(10.dp, Color.TRANSPARENT))
        val rvAdapter = LiveAdapter {
            viewModel.getLive(it.columnId)
        }
        val stateAdapter = StatusAdapter {
            if (it == STATE_ERROR) {
                viewModel.getLiveList()
            }
        }
        binding.rv.adapter = ConcatAdapter(rvAdapter, stateAdapter)
        stateAdapter.submit(STATE_LOADING)
        viewModel.getLiveList()
        viewModel.livesObserver.observe(viewLifecycleOwner) { result ->
            binding.swipe.finishRefresh()
            result.doOnSuccessWithValue {
                rvAdapter.submitList(it)
                if (it.isEmpty()) {
                    stateAdapter.submit(STATE_EMPTY)
                } else {
                    stateAdapter.submit(STATE_NORMAL)
                }
            }
            result.doOnFailure { _, _ ->
                stateAdapter.submit(STATE_ERROR)
            }
        }
        viewModel.liveItemObserver.observe(viewLifecycleOwner) { result ->
            result.doOnSuccess { _, liveColumnData ->
                if ( liveColumnData?.topicColumn==true){
                    liveColumnData. columnId.let { start(LiveTopicActivity) { _, extrasSpec -> extrasSpec.topicColumnId = it } }
                }else{
                    liveColumnData?.jump(requireContext())
                }

            }
        }
    }
}