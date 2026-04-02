package com.sharker.ui.lesson.fragment

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import com.common.anko.dp
import com.common.anko.onClick
import com.common.decoration.RecyclerLinearDivider
import com.common.property.Property.viewBinding
import com.sharker.R
import com.sharker.adapter.AlbumAdapter
import com.sharker.adapter.LiveAdapter
import com.sharker.databinding.FragmentPositionBinding
import com.sharker.ui.lesson.activity.VideoCourseActivity
import com.sharker.ui.lesson.adapter.ColumnAdapter
import com.sharker.util.AppUtil
import com.sharker.view.StatusView
import com.sharker.viewmodel.PositionViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class PositionFragment : Fragment(R.layout.fragment_position) {
    private val binding by viewBinding(FragmentPositionBinding::bind)
    private val viewModel by viewModel<PositionViewModel>()
    private val mStatusView by lazy { StatusView(binding.container) }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvLeft.layoutManager = LinearLayoutManager(context)
        binding.rvRight.layoutManager = LinearLayoutManager(context)
        binding.rvRight.addItemDecoration(RecyclerLinearDivider(12.dp, Color.TRANSPARENT))
        val catalogAdapter = ColumnAdapter {
            viewModel.getDetail(it.columnType)
        }
        binding.rvLeft.adapter = catalogAdapter
        val columnAdapter = LiveAdapter {
            AppUtil.toLive(context, it)
        }
        val albumAdapter = AlbumAdapter {
            VideoCourseActivity.launch(context, it.albumId)
        }
        binding.rvRight.adapter = ConcatAdapter(columnAdapter, albumAdapter)
        viewModel.catalogResult.observe(viewLifecycleOwner) { result ->
            result.doOnSuccessWithValue { data ->
                catalogAdapter.submitList(data)
                data.getOrNull(0)?.let {
                    viewModel.getDetail(it.columnType)
                }
            }
        }
        viewModel.detailResult.observe(viewLifecycleOwner) { result ->
            result.doOnSuccessWithValue { data ->
                columnAdapter.submitList(data.liveColumnList)
                albumAdapter.submitList(data.albumList)
                mStatusView.dismiss()
            }
            result.doOnFailure { _, _ ->
                mStatusView.error {
                    onClick = {
                        mStatusView.loading()
                        viewModel.getList()
                    }
                }
            }
        }
        mStatusView.loading()
        viewModel.getList()
    }
}