package com.sharker.ui.user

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
import com.sharker.databinding.FragmentPurchaseRecordBinding
import com.sharker.ui.main.H5Activity
import com.sharker.viewmodel.PurchasedOfflineViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

/**
 * @description:
 * @author:  79120
 * @date :   2022/4/25 11:22
 */
class OfflinePurchasedFragment : Fragment(R.layout.fragment_purchase_record) {
    private val binding by viewBinding(FragmentPurchaseRecordBinding::bind)
    private val viewModel by viewModel<PurchasedOfflineViewModel>()
    private val mAdapter by lazy {
        OfflineCoursePageAdapter {
            H5Activity.launch(context, it.trainingUrl)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val stateAdapter = StatusAdapter {
            mAdapter.refresh()
        }
        mAdapter.addLoadStateListener {
            if (it.refresh is LoadState.Error) {
                if (binding.swipe.isRefreshing) binding.swipe.finishRefresh()
                if (mAdapter.itemCount == 0) {
                    stateAdapter.submit(STATE_ERROR)
                }
            } else if (it.refresh is LoadState.NotLoading) {
                if (binding.swipe.isRefreshing) binding.swipe.finishRefresh()
                if (mAdapter.itemCount == 0) {
                    stateAdapter.submit(STATE_EMPTY)
                } else {
                    stateAdapter.submit(STATE_NORMAL)
                }
            }
        }
        binding.rv.apply {
            setHasFixedSize(true)
            layoutManager = LinearLayoutManager(context)
            addItemDecoration(RecyclerLinearDivider(15.dp, Color.TRANSPARENT))
            adapter = ConcatAdapter(stateAdapter, mAdapter)
        }
        binding.swipe.setOnRefreshListener { mAdapter.refresh() }
        viewModel.refreshPagingParam()
        viewModel.course?.observe(viewLifecycleOwner) { pd ->
            lifecycleScope.launchWhenCreated {
                mAdapter.submitData(pd)
            }
        }
    }

}