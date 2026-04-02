package com.sharker.ui.entry.fragment

import android.graphics.Color
import androidx.lifecycle.lifecycleScope
import androidx.paging.LoadState
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import com.common.anko.dp
import com.common.decoration.RecyclerLinearDivider
import com.common.property.Property.viewBinding
import com.common.view.Toasty
import com.google.gson.Gson
import com.sharker.R
import com.sharker.adapter.STATE_EMPTY
import com.sharker.adapter.STATE_ERROR
import com.sharker.adapter.STATE_LOADING
import com.sharker.adapter.STATE_NORMAL
import com.sharker.adapter.StatusAdapter
import com.sharker.base.BaseKFragment
import com.sharker.bean.other.ShareItem
import com.sharker.databinding.FragmentMyEntryBinding
import com.sharker.dialog.MessageTipDialog
import com.sharker.ui.common.dialog.ShareDialogFragment
import com.sharker.ui.entry.adapter.SpellGroupAdapter
import com.sharker.ui.entry.viewmodel.SpellGroupViewModel
import com.sharker.ui.main.H5Activity
import org.json.JSONArray
import org.json.JSONObject
import org.koin.android.ext.android.get
import org.koin.androidx.viewmodel.ext.android.viewModel


class MySpellGroupFragment : BaseKFragment() {
    private val binding by viewBinding(FragmentMyEntryBinding::bind)
    private val viewModel by viewModel<SpellGroupViewModel>()
    private var mShareDialogFragment: ShareDialogFragment? = null
    private var shareItem: ShareItem? = null
    private val mAdapter by lazy {
        SpellGroupAdapter {
            H5Activity.launch(context, it.groupUrl)
        }
    }
    private var status =""
    //不是第一次请求
    private var flag: Boolean = false

    override fun getLayoutId(): Int {
        return R.layout.fragment_my_entry
    }

    override fun initView() {
        val stateAdapter = StatusAdapter {
            mAdapter.refresh()
        }
        mAdapter?.setOnItemSingleCancelClickListener {
            val dialog = get<MessageTipDialog>()
            dialog.setTitleText(getString(R.string.tip))
            dialog.setContentText("确认要取消此拼团？")
            dialog.setBtnText("确定")
            dialog.setShowCancel(true)
            dialog.setOnDialogButtonClickListener {
                showLoading()
                viewModel.deleteGroupData(it.groupId?:"")}
            dialog.show(childFragmentManager, "confirm")
        }
        mAdapter?.setOnItemSingleShareClickListener {


            val josn = JSONObject()
       //    josn.put("desc", it?.lectureInfo?.lectureDesc)
            josn.put("desc", "超多好课!")
            josn.put("link", it?.groupUrl)
            josn.put("imgUrl", it?.lectureInfo?.lectureCover)
            josn.put("title", it?.lectureInfo?.lectureTitle)
            println("gggggggg$josn")
            shareItem = Gson().fromJson(josn.toString(), ShareItem::class.java)
            if (mShareDialogFragment == null) {
                mShareDialogFragment = ShareDialogFragment.getInstance()
            }
            mShareDialogFragment?.setShareItem(shareItem)
            if (mShareDialogFragment != null) {
                mShareDialogFragment?.show(childFragmentManager)
            }
        }
        mAdapter?.setOnItemSingleEndClickListener {
            getData()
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
        getData()
        viewModel.course?.observe(viewLifecycleOwner) { pd ->
            lifecycleScope.launchWhenCreated {
                mAdapter.submitData(pd)
            }
        }
        viewModel.delResult.observe(viewLifecycleOwner) { result ->
            hideLoading()
            result.doOnSuccessWithMsg { msg ->
                Toasty.success(requireContext(), msg).show()
                getData()
                mAdapter.refresh()
            }
            result.doOnFailure { i, msg ->
                msg?.let { Toasty.success(requireContext(), it).show() }
            }
        }
    }

    fun getData(){
        viewModel.refreshPagingParam(status)
    }


     override fun onDestroy() {
        super.onDestroy()
        if (mAdapter != null) {
            mAdapter.cancelAllTimers()
        }
    }
}