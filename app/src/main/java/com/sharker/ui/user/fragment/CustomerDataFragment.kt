package com.sharker.ui.user.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.paging.LoadState
import androidx.recyclerview.widget.RecyclerView
import com.common.anko.dp
import com.common.anko.onClick
import com.sharker.R
import com.sharker.adapter.CustomerDataAdapter
import com.sharker.adapter.CustomerDataChildAdapter
import com.sharker.databinding.FragmentCustomerDataBinding
import com.sharker.ui.user.activity.CustomerProfileAnalysisActivity
import com.sharker.util.ContextExt.startActivity
import com.sharker.view.StatusView
import com.sharker.viewmodel.Data58ViewModel
import org.koin.androidx.viewmodel.ext.android.sharedViewModel

/**
 * @description:
 * @author:  79120
 * @date :   2021/12/17 13:13
 */
class CustomerDataFragment : Fragment() {
    private val viewModel by sharedViewModel<Data58ViewModel>()
    private var _binding: FragmentCustomerDataBinding? = null
    private val binding: FragmentCustomerDataBinding get() = _binding!!
    private val mContentAdapter by lazy { CustomerDataAdapter() }
    private var mStatusView: StatusView? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentCustomerDataBinding.inflate(inflater, container, false)
        return _binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val titleAdapter = CustomerDataChildAdapter(
            resources.getStringArray(R.array.customersData).toMutableList(),
            80.dp, R.color.colorF2F2F2
        )
        mContentAdapter.initRecyclerView(binding.rvTop)
        mContentAdapter.addLoadStateListener {
            if (it.refresh is LoadState.Error) {
                onFetchDataFailure()
            } else if (it.refresh is LoadState.NotLoading) {
                if (mContentAdapter.itemCount == 0) {
                    onFetchDataEmpty()
                } else {
                    mStatusView?.dismiss()
                }
            }
        }
        binding.rvTop.adapter = titleAdapter
        binding.rvContent.apply {
            setHasFixedSize(true)
            adapter = mContentAdapter
        }
        binding.rvContent.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            val showAnim = AnimationUtils.loadAnimation(context, R.anim.dialog_show)
            val hideAnim = AnimationUtils.loadAnimation(context, R.anim.dialog_hide)
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy > 0) {
                    binding.bn.visibility = View.GONE
                    binding.bn.startAnimation(hideAnim)
                } else {
                    binding.bn.visibility = View.VISIBLE
                    binding.bn.startAnimation(showAnim)
                }
            }
        })
        binding.bn.setOnClickListener { startActivity<CustomerProfileAnalysisActivity>("shopId" to viewModel.storeId.value) }
        viewModel.customerTitles.observe(viewLifecycleOwner) {
            titleAdapter.add(it)
            mContentAdapter.setAllServiceNameList(it)
        }

        viewModel.storeId.observe(viewLifecycleOwner) {
            viewModel.refreshPagingParam(it)
            viewModel.customerData?.observe(viewLifecycleOwner) { pd ->
                lifecycleScope.launchWhenCreated {
                    mContentAdapter.submitData(pd)
                }
            }
        }
    }

    private fun onFetchDataEmpty() {
        if (mStatusView == null) {
            mStatusView = StatusView(binding.container)
        }
        mStatusView?.empty {
            findViewById<TextView>(R.id.text)?.text = getString(R.string.no_customer_add_on_pc)
            onClick = {
                mStatusView?.loading()
                mContentAdapter.refresh()
            }
        }
    }

    private fun onFetchDataFailure() {
        if (mStatusView == null) {
            mStatusView = StatusView(binding.container)
        }
        mStatusView?.error {
            onClick = {
                mStatusView?.loading()
                mContentAdapter.refresh()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}