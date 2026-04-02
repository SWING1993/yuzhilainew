package com.sharker.ui.user

import android.content.Intent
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
import com.sharker.adapter.*
import com.sharker.databinding.FragmentPurchaseRecordBinding
import com.sharker.ui.lesson.activity.AudioBrowseActivity
import com.sharker.ui.lesson.activity.VideoCourseActivity
import com.sharker.viewmodel.PurchasedOnlineViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

/**
 * @description:
 * @author:  79120
 * @date :   2022/4/25 11:21
 */
class OnlinePurchasedFragment : Fragment(R.layout.fragment_purchase_record) {
    private val binding by viewBinding(FragmentPurchaseRecordBinding::bind)
    private val viewModel by viewModel<PurchasedOnlineViewModel>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.swipe.setOnRefreshListener { viewModel.getAlbumData() }
        val mAdapter = AlbumAdapter {
            if (it.albumMediaType == 0) {
                VideoCourseActivity.launch(requireContext(), it.albumId)
            } else {
                startActivity(
                    Intent(
                        context,
                        AudioBrowseActivity::class.java
                    ).putExtra("albumId", it.albumId)
                )
            }
        }
        val stateAdapter = StatusAdapter {
            viewModel.getAlbumData()
        }
        binding.rv.apply {
            setHasFixedSize(true)
            layoutManager = LinearLayoutManager(context)
            addItemDecoration(RecyclerLinearDivider(20.dp, Color.TRANSPARENT))
            adapter = ConcatAdapter(mAdapter, stateAdapter)
        }
        viewModel.albumData.observe(viewLifecycleOwner) {
            binding.swipe.finishRefresh()
            it.doOnSuccess { _, list ->
                mAdapter.submitList(list)
                if (list.isNullOrEmpty()) {
                    stateAdapter.submit(STATE_EMPTY)
                } else {
                    stateAdapter.submit(STATE_NORMAL)
                }
            }
            it.doOnFailure { _, _ ->
                if (mAdapter.currentList.isNullOrEmpty())
                    stateAdapter.submit(STATE_ERROR)
            }
        }
        viewModel.getAlbumData()
    }

}