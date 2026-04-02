package com.sharker.ui.interperBook.fragment

import android.R.attr.maxHeight
import android.graphics.Color
import android.view.ViewGroup
import android.widget.RelativeLayout
import androidx.core.view.isVisible
import androidx.core.view.marginLeft
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.paging.LoadState
import androidx.recyclerview.widget.ConcatAdapter
import com.common.anko.RecyclerView
import com.common.anko.dp
import com.common.anko.match_parent
import com.common.anko.wrap_content
import com.common.decoration.RecyclerLinearDivider
import com.common.property.Property.viewBinding
import com.sharker.R
import com.sharker.adapter.InterperBookAdapter
import com.sharker.adapter.STATE_EMPTY
import com.sharker.adapter.STATE_ERROR
import com.sharker.adapter.STATE_LOADING
import com.sharker.adapter.STATE_NORMAL
import com.sharker.adapter.StatusAdapter
import com.sharker.base.BaseKFragment
import com.sharker.databinding.ActivityInterperBookBinding
import com.sharker.ui.interperBook.InterperBookDetailsActivity
import com.sharker.ui.interperBook.viewmodel.InterperBookModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import splitties.views.recyclerview.verticalLayoutManager


class TeachCollectFragment : BaseKFragment() {

    private val binding by viewBinding(ActivityInterperBookBinding::bind)
    private val viewModel by viewModel<InterperBookModel>()
    private val mAdapter by lazy {
        InterperBookAdapter {
            InterperBookDetailsActivity.launch(context, it.interpretId)
        }
    }

    //    fun newInstance(): TeachCollectFragment {
//        return TeachCollectFragment()
//    }
    override fun getLayoutId(): Int {
        return R.layout.activity_interper_book
    }

    override fun initView() {
        binding.toolBar.isVisible = false
        initRecyclerView()
    }

    //不是第一次请求
    private var flag: Boolean = false
    private fun initRecyclerView() {
        val stateAdapter = StatusAdapter {
            mAdapter.refresh()
        }
        binding.rv.apply {
            layoutManager = verticalLayoutManager()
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
                    displayLayout(1)
                    //第一次请求结果为空
                    stateAdapter.submit(STATE_EMPTY)
                    flag = true

                } else {
                    //已经有数据但请求结果为空
                    if (mAdapter.itemCount == 0) {
                        displayLayout(1)
                        stateAdapter.submit(STATE_EMPTY)
                    } else {
                        displayLayout(0)

                        stateAdapter.submit(STATE_NORMAL)
                    }
                }
            }
        }
        stateAdapter.submit(STATE_LOADING)
        displayLayout(1)
        getData()
        viewModel.course?.observe(this) { pd ->
            lifecycleScope.launchWhenCreated {
                mAdapter.submitData(pd)
                binding.rv.requestLayout()
            }
        }
    }

    fun displayLayout(displayCount: Int) {
        if (displayCount == 1) {
            val layoutParams = ViewGroup.LayoutParams(match_parent, match_parent)
            binding.rv.layoutParams = layoutParams
        } else {
            val layoutParams = RelativeLayout.LayoutParams(match_parent, wrap_content)
            layoutParams.setMargins(12.dp, 15.dp, 12.dp, 0);
            binding.rv.layoutParams = layoutParams

        }
    }

    fun getData() {
        viewModel.getRefreshPagingParamCollect()
    }

    companion object {
        @JvmStatic
        fun newInstance(): Fragment {
            return TeachCollectFragment()
        }
    }
}