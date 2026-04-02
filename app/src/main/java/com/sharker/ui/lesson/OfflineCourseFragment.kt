package com.sharker.ui.lesson

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.paging.LoadState
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import com.common.anko.dp
import com.common.decoration.RecyclerLinearDivider
import com.common.property.Property.viewBinding
import com.sharker.R
import com.sharker.adapter.*
import com.sharker.databinding.FragmentOfflineCourseBinding
import com.sharker.ui.main.H5Activity
import com.sharker.viewmodel.TrainViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

/**
 * @description:
 * @author:  79120
 * @date :   2022/4/22 15:46
 */
class OfflineCourseFragment : Fragment(R.layout.fragment_offline_course) {
    private val binding by viewBinding(FragmentOfflineCourseBinding::bind)
    private val viewModel by viewModel<TrainViewModel>()
    private val mAdapter by lazy {
        OfflineCoursePageAdapter {
            H5Activity.launch(context, it.trainingUrl)
        }
    }

    //不是第一次请求
    private var flag: Boolean = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val stateAdapter = StatusAdapter {
            mAdapter.refresh()
        }
        binding.rv.apply {
            layoutManager = LinearLayoutManager(context)
            setHasFixedSize(true)
            addItemDecoration(RecyclerLinearDivider(15.dp, Color.TRANSPARENT))
            adapter = ConcatAdapter(mAdapter, stateAdapter)
        }
        binding.swipe.setOnRefreshListener { mAdapter.refresh() }
        mAdapter.addLoadStateListener {
            if (it.refresh is LoadState.Error) {
                if (binding.swipe.isRefreshing) binding.swipe.finishRefresh()
                if (mAdapter.itemCount == 0) {
                    stateAdapter.submit(STATE_ERROR)
                    flag = false
                }
            } else if (it.refresh is LoadState.NotLoading) {
                if (binding.swipe.isRefreshing) binding.swipe.finishRefresh()
                if (mAdapter.itemCount == 0 && !flag) {
                    //第一次请求结果为空
                    stateAdapter.submit(STATE_EMPTY)
                    flag = true
                } else {
                    //已经有数据但请求结果为空
                    stateAdapter.submit(STATE_NORMAL)
                }
            }
        }
        stateAdapter.submit(STATE_LOADING)
        viewModel.refreshPagingParam()
        viewModel.course?.observe(viewLifecycleOwner) { pd ->
            lifecycleScope.launchWhenCreated {
                mAdapter.submitData(pd)
            }
        }
    }
}