package com.sharker.ui.user.fragment

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.common.FlowBus
import com.common.anko.margin_top
import com.common.anko.onClick
import com.common.wheel.DatePickDialogFragment
import com.sharker.adapter.StoreDataAdapter
import com.sharker.adapter.StoreDataFooterAdapter
import com.sharker.adapter.StoreDataTitleAdapter
import com.sharker.bean.user.StoreData
import com.sharker.databinding.FragmentStoreBinding
import com.sharker.ui.user.activity.StoreHealthActivity
import com.sharker.util.ContextExt.startActivity
import com.sharker.view.StatusView
import com.sharker.viewmodel.Data58ViewModel
import com.sharker.widget.RecyclerLinearDivider
import org.koin.android.ext.android.get
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import java.util.*


class StoreFragment : Fragment(), IStoreTableTitle {
    private val viewModel by sharedViewModel<Data58ViewModel>()
    private val mContentAdapter by lazy { StoreDataAdapter() }
    private var _binding: FragmentStoreBinding? = null
    private val binding: FragmentStoreBinding get() = _binding!!
    private var statusView: StatusView? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentStoreBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val calendar = Calendar.getInstance()
        viewModel.storeSelectedYear.value = calendar[Calendar.YEAR]
        initTopTitleScv()
        binding.rvContent.adapter = ConcatAdapter(mContentAdapter, StoreDataFooterAdapter {
            this.startActivity<StoreHealthActivity>(("shopId" to viewModel.storeId.value))
        })
        mContentAdapter.setOnRecyclerViewScrolledListener { _, position, offset ->
            val layoutManager = binding.topTitleScv.layoutManager as? LinearLayoutManager
            val pair = getTitleScrollX(position, offset)
            layoutManager?.scrollToPositionWithOffset(pair.first, pair.second)
        }

        viewModel.storeData.observe(viewLifecycleOwner) { result ->
            result.doOnSuccessWithValue { onGetDataSuccess(it) }
            result.doOnFailure { _, _ -> onGetDataFailure() }
        }
        viewModel.storeId.observe(viewLifecycleOwner) { viewModel.getStoreData() }
        FlowBus.with<Pair<Int, Int?>>("store")
            .register(viewLifecycleOwner) {
                viewModel.storeSelectedYear.value = it.first
                viewModel.getStoreData()
            }
        binding.tvTime.onClick = { showPicker() }
        viewModel.storeSelectedYear.observe(viewLifecycleOwner) {
            binding.tvTime.text = it.toString()
        }
    }

    private fun initTopTitleScv() {
        val manager = LinearLayoutManager(context)
        manager.orientation = LinearLayoutManager.HORIZONTAL
        binding.topTitleScv.layoutManager = manager
        binding.topTitleScv.setHasFixedSize(true)
        binding.topTitleScv.addItemDecoration(RecyclerLinearDivider(color = Color.parseColor("#c0bfbf")))
        binding.topTitleScv.adapter = StoreDataTitleAdapter(requireContext())
        binding.topTitleScv.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                val contentManager = rv.layoutManager as? LinearLayoutManager ?: return
                val firstPosition: Int = contentManager.findFirstVisibleItemPosition()
                val firstVisibleItem = contentManager.getChildAt(0)
                if (firstVisibleItem != null) {
                    val firstRight: Int = contentManager.getDecoratedRight(firstVisibleItem)
                    val pair = getContentScrollX(firstPosition, firstRight)
                    mContentAdapter.relativeScroll(null, pair.first, pair.second)
                }
            }
        })
    }

    private fun onGetDataSuccess(data: List<StoreData>) {
        statusView?.dismiss()
        mContentAdapter.submitList(viewModel.map(data))
        binding.rvContent.post {
            binding.rvContent.smoothScrollToPosition(0)
            mContentAdapter.relativeScroll(null, 0, 0)
        }
    }

    private fun onGetDataFailure() {
        if (statusView == null) {
            statusView = StatusView(binding.container)
        }
        statusView?.error {
            margin_top = 60
            onClick = {
                statusView?.loading { margin_top = 60 }
                viewModel.getStoreData()
            }
        }
    }

    private fun showPicker() {
        val dialog = get<DatePickDialogFragment>()
        dialog.setShowMonthSelect(false)
        dialog.show(childFragmentManager, "store")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}