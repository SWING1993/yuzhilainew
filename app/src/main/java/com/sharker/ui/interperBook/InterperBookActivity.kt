package com.sharker.ui.interperBook

import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.widget.RelativeLayout
import androidx.lifecycle.lifecycleScope
import androidx.paging.LoadState
import androidx.recyclerview.widget.ConcatAdapter
import com.common.anko.dp
import com.common.anko.match_parent
import com.common.anko.wrap_content
import com.common.decoration.RecyclerLinearDivider
import com.sharker.adapter.InterperBookAdapter
import com.sharker.adapter.STATE_EMPTY
import com.sharker.adapter.STATE_ERROR
import com.sharker.adapter.STATE_LOADING
import com.sharker.adapter.STATE_NORMAL
import com.sharker.adapter.StatusAdapter
import com.sharker.base.BaseKActivity
import com.sharker.databinding.ActivityInterperBookBinding
import com.sharker.ui.interperBook.viewmodel.InterperBookModel
import com.sharker.ui.lesson.activity.VideoCourseActivity
import com.sharker.util.immersive
import org.koin.androidx.viewmodel.ext.android.viewModel
import splitties.views.recyclerview.verticalLayoutManager


class InterperBookActivity : BaseKActivity() {
    private val binding by lazy { ActivityInterperBookBinding.inflate(layoutInflater) }
    private val viewModel by viewModel<InterperBookModel>()
    private val mAdapter by lazy {
        InterperBookAdapter {
            InterperBookDetailsActivity.launch(this, it.interpretId)
        }
    }

    override fun getLayoutId(): View {
        return binding.root
    }

    override fun initView() {
        immersive(darkMode = true)
        binding.toolBar.setNavigationOnClickListener { onBackPressed() }
        initRecyclerView()
    }
    //不是第一次请求
    private var flag: Boolean = false
    private fun initRecyclerView(){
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
                    if(mAdapter.itemCount == 0){
                        displayLayout(1)
                        stateAdapter.submit(STATE_EMPTY)
                    }else{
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

    fun getData(){
        viewModel.refreshPagingParam()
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

}