package com.sharker.ui.entry.fragment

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
import com.sharker.adapter.STATE_EMPTY
import com.sharker.adapter.STATE_ERROR
import com.sharker.adapter.STATE_LOADING
import com.sharker.adapter.STATE_NORMAL
import com.sharker.adapter.StatusAdapter
import com.sharker.databinding.FragmentMyEntryBinding
import com.sharker.ui.entry.adapter.MyEntryAdapter
import com.sharker.ui.entry.viewmodel.EntryViewModel
import com.sharker.ui.main.H5Activity
import org.koin.androidx.viewmodel.ext.android.viewModel

class MyEntryFragment : Fragment(R.layout.fragment_my_entry) {
    private val binding by viewBinding(FragmentMyEntryBinding::bind)
    private val viewModel by viewModel<EntryViewModel>()
    private val mAdapter by lazy {
        MyEntryAdapter {
            H5Activity.launch(context, it.applyOrderUrl)
        }
    }
    private var status =""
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
                    if(mAdapter.itemCount == 0){
                        stateAdapter.submit(STATE_EMPTY)
                    }else{
                        stateAdapter.submit(STATE_NORMAL)
                    }
                }
            }
        }
        stateAdapter.submit(STATE_LOADING)
        //2-报名成功  1-审核中  负1-报名失败，不传applyStatus查全部
        status = requireArguments().getString("status").toString()
        viewModel.refreshPagingParam(status)
        viewModel.course?.observe(viewLifecycleOwner) { pd ->
            lifecycleScope.launchWhenCreated {
                mAdapter.submitData(pd)
            }
        }
    }
}