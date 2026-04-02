package com.sharker.ui.lesson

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
import com.sharker.adapter.LectureEntryAdapter
import com.sharker.adapter.STATE_EMPTY
import com.sharker.adapter.STATE_ERROR
import com.sharker.adapter.STATE_LOADING
import com.sharker.adapter.STATE_NORMAL
import com.sharker.adapter.StatusAdapter
import com.sharker.databinding.FragmentLectureEntryBinding
import com.sharker.ui.main.H5Activity
import com.sharker.viewmodel.LectureViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import splitties.views.topPadding

class LectureFragment : Fragment(R.layout.fragment_lecture_entry) {
    private val binding by viewBinding(FragmentLectureEntryBinding::bind)
    private val viewModel by viewModel<LectureViewModel>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.swipe.setOnRefreshListener { viewModel.getLecture() }
        binding.rv.layoutManager = LinearLayoutManager(context)
        binding.rv.addItemDecoration(RecyclerLinearDivider(15.dp, Color.TRANSPARENT))
        binding.rv.topPadding =15.dp
        val rvAdapter = LectureEntryAdapter {
            H5Activity.launch(context, it.lectureUrl)
        }
        val stateAdapter = StatusAdapter {
            if (it == STATE_ERROR) {
                viewModel.getLecture()
            }
        }
        binding.rv.adapter = ConcatAdapter(rvAdapter, stateAdapter)

        stateAdapter.submit(STATE_LOADING)
        getData()
        viewModel.lectureObserver.observe(viewLifecycleOwner) { result ->
            binding.swipe.finishRefresh()
            result.doOnSuccessWithValue {
                rvAdapter.submitList(it)
          //    rvAdapter.setViewCount(1)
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

    }

    fun getData(){
        viewModel.getLecture()
    }

    override fun onResume() {
        super.onResume()
        getData()

    }
}