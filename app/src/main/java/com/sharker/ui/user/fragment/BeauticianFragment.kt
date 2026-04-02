package com.sharker.ui.user.fragment

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.appcompat.widget.ListPopupWindow
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.common.FlowBus
import com.common.anko.dp
import com.common.anko.margin_top
import com.common.anko.onClick
import com.common.wheel.DatePickDialogFragment
import com.sharker.R
import com.sharker.adapter.StoreDataAdapter
import com.sharker.adapter.StoreDataTitleAdapter
import com.sharker.bean.user.BeauticianStuff
import com.sharker.bean.user.StoreData
import com.sharker.databinding.FragmentBeauticianBinding
import com.sharker.ui.user.adapter.SpinnerStaffAdapter
import com.sharker.view.StatusView
import com.sharker.viewmodel.Data58ViewModel
import com.sharker.widget.RecyclerLinearDivider
import org.koin.android.ext.android.get
import org.koin.androidx.viewmodel.ext.android.sharedViewModel

class BeauticianFragment : Fragment(), IStoreTableTitle {
    private var _binding: FragmentBeauticianBinding? = null
    private val binding: FragmentBeauticianBinding get() = _binding!!
    private val viewModel by sharedViewModel<Data58ViewModel>()
    private val mContentAdapter by lazy { StoreDataAdapter() }
    private var mStatusView: StatusView? = null

    private val beauticianAdapter by lazy { SpinnerStaffAdapter(requireContext()) }
    private var modeWindow: ListPopupWindow? = null
    private var staffDataWindow: ListPopupWindow? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentBeauticianBinding.inflate(inflater, container, false)
        return _binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        initTopTitleScv()
        binding.rvContent.adapter = mContentAdapter
        mContentAdapter.setOnRecyclerViewScrolledListener { _, position, offset ->
            val layoutManager = binding.topTitleScv.layoutManager as? LinearLayoutManager
            val pair = getTitleScrollX(position, offset)
            layoutManager?.scrollToPositionWithOffset(pair.first, pair.second)
        }
        viewModel.selectedStaff.observe(viewLifecycleOwner) { result ->
            binding.tvBeautician.text = result?.staffName
        }
        viewModel.staffSelectedTime.observe(viewLifecycleOwner) { result ->
            binding.tvStandard.text = viewModel.getTimeSelectMode(false, result?.second)
            binding.tvTime.text = viewModel.getTimeString(result?.first, result?.second)
            binding.tvTag.text = viewModel.getTimeSelectMode(true, result?.second)
        }
        viewModel.staffs.observe(viewLifecycleOwner) { result ->
            result.doOnSuccessWithValue { onFetchStaffSuccess(it) }
            result.doOnFailure { _, _ -> onFetchStaffDataFailure(true) }
        }
        viewModel.staffData.observe(viewLifecycleOwner) { result ->
            result.doOnSuccessWithValue { onFetchStaffDataSuccess(it) }
            result.doOnFailure { _, _ -> onFetchStaffDataFailure(false) }
        }
        viewModel.storeId.observe(viewLifecycleOwner) { viewModel.getStaffs() }
        FlowBus.with<Pair<Int, Int?>>("staff")
            .register(viewLifecycleOwner) { value ->
                viewModel.setSelectTime(value.first, value.second)
                viewModel.getStaffData()
            }
        binding.tvBeautician.onClick = { showStaffList() }
        binding.tvStandard.onClick = { showTimeSelectMode() }
        binding.tvTime.onClick = {
            val isMonth = viewModel.staffSelectedTime.value?.second != null
            showTimeSelectedDialog(isMonth)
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

    private fun onFetchStaffSuccess(staffs: List<BeauticianStuff>) {
        beauticianAdapter.submitNewData(staffs)
        if (staffs.isNotEmpty()) {
            viewModel.setSelectStaff(staffs[0])
            viewModel.getStaffData()
        } else {
            onFetchStaffEmpty(true)
        }
    }

    private fun onFetchStaffEmpty(noStaff: Boolean) {
        if (noStaff) {
            beauticianAdapter.submitNewData(null)
            viewModel.setSelectStaff(null)
        }
        if (mStatusView == null) {
            mStatusView = StatusView(binding.container)
        }
        mStatusView?.empty {
            margin_top = 60
            findViewById<TextView>(R.id.text)?.text = if (noStaff) {
                "暂无美容师数据，请到PC端登录店务管理系统添加"
            } else "暂无数据，请稍后再试"
            onClick = {
                mStatusView?.loading { margin_top = 60 }
                if (noStaff) viewModel.getStaffs() else viewModel.getStaffData()
            }
        }
    }

    private fun onFetchStaffDataSuccess(storeData: List<StoreData>) {
        mStatusView?.dismiss()
        mContentAdapter.submitList(
            viewModel.map(storeData, viewModel.staffSelectedTime.value?.second != null)
        )
        binding.rvContent.post {
            binding.rvContent.smoothScrollToPosition(0)
        }
        if (storeData.isEmpty()) onFetchStaffEmpty(false)
    }

    private fun onFetchStaffDataFailure(noStaff: Boolean) {
        if (noStaff) {
            beauticianAdapter.submitNewData(null)
            viewModel.setSelectStaff(null)
        }
        if (mStatusView == null) {
            mStatusView = StatusView(binding.container)
        }
        mStatusView?.error {
            margin_top = 60
            onClick = {
                mStatusView?.loading { margin_top = 60 }
                if (noStaff) viewModel.getStaffs() else viewModel.getStaffData()
            }
        }
    }

    private fun showTimeSelectedDialog(isMonth: Boolean) {
        val dialog = get<DatePickDialogFragment>()
        dialog.setShowMonthSelect(isMonth)
        dialog.show(childFragmentManager, "staff")
    }

    private fun showTimeSelectMode() {
        if (modeWindow == null) {
            modeWindow = ListPopupWindow(requireContext()).apply {
                width = ViewGroup.LayoutParams.WRAP_CONTENT
                height = ViewGroup.LayoutParams.WRAP_CONTENT
                anchorView = binding.tvStandard
                setDropDownGravity(Gravity.BOTTOM)
                verticalOffset = 10.dp
                isModal = true
                setAdapter(
                    ArrayAdapter(
                        requireContext(),
                        R.layout.spinner_dropdown_item,
                        arrayOf("按年", "按月")
                    )
                )
                setOnItemClickListener { _, _, position: Int, _ ->
                    showTimeSelectedDialog(position == 1)
                    dismiss()
                }
            }
        }
        modeWindow?.show()
    }

    private fun showStaffList() {
        if (staffDataWindow == null) {
            staffDataWindow = ListPopupWindow(requireContext()).apply {
                width = ViewGroup.LayoutParams.WRAP_CONTENT
                height = ViewGroup.LayoutParams.WRAP_CONTENT
                anchorView = binding.tvBeautician
                setAdapter(beauticianAdapter)
                verticalOffset = 10.dp
                isModal = true
                setOnItemClickListener { _, _, position: Int, _ ->
                    val staff = beauticianAdapter.getItem(position)
                    viewModel.setSelectStaff(staff)
                    viewModel.getStaffData()
                    dismiss()
                }
            }
        }
        staffDataWindow?.show()
    }

    override fun onPause() {
        super.onPause()
        modeWindow?.dismiss()
        staffDataWindow?.dismiss()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}