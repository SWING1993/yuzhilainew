package com.sharker.ui.interperBook.fragment

import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.GridLayoutManager
import com.common.FlowBus
import com.common.anko.dp
import com.common.property.Property.viewBinding
import com.sharker.R
import com.sharker.app.Constant

import com.sharker.base.BaseKFragment
import com.sharker.bean.CourseData
import com.sharker.bean.GroupModifiedState
import com.sharker.bean.interpretBook.InterperBookDetails
import com.sharker.databinding.FragmentSelectionBinding
import com.sharker.ui.interperBook.Adapter.TeachSelectionAdapter
import com.sharker.ui.interperBook.GroupUpdate
import com.sharker.ui.interperBook.InterperBookDetailsActivity
import com.sharker.ui.interperBook.viewmodel.InterperBookModel

import com.sharker.util.ToastUtils
import com.sharker.viewmodel.AlbumDetailViewModel
import com.sharker.widget.RecycleGridDivider
import org.koin.androidx.viewmodel.ext.android.sharedViewModel

class TeachSelectionFragment : BaseKFragment() {
    private val binding by viewBinding(FragmentSelectionBinding::bind)
    private val viewModel by sharedViewModel<InterperBookModel>()

    private val sectionAdapter by lazy {
        TeachSelectionAdapter { play(it) }
    }


    override fun getLayoutId(): Int {
        return R.layout.fragment_selection
    }

    override fun initView() {

        binding.rvCourse.addItemDecoration(RecycleGridDivider(10.dp))
        binding.rvCourse.layoutManager = GridLayoutManager(context, 2).also { manager ->
            manager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                override fun getSpanSize(position: Int): Int {
                    val itemType = binding.rvCourse.adapter?.getItemViewType(position)
                    return if (itemType ==   TeachSelectionAdapter.VIEW_TYPE) 1 else 2
                }
            }
        }
        //配置适配器数据
        viewModel.interpretBookObserver.observe(this) { data ->
            sectionAdapter.submitList(data.result?.hasPurchased?:false, data.result?.videoList)
            sectionAdapter.notifyDataSetChanged()
        }

        binding.rvCourse.adapter = ConcatAdapter(
            ConcatAdapter.Config.Builder().setIsolateViewTypes(false).build(),
            sectionAdapter
        )

        viewModel.browseObserver.observe(viewLifecycleOwner) { data ->
            val index = sectionAdapter.currentList.indexOfFirst { it.videoId == data.videoId }
            sectionAdapter.notifyPlayingItem(index)

        }
      viewModel.broadcastObserver.observe(viewLifecycleOwner) { handleBroadcast(it) }

    }

    private fun handleBroadcast(pair: Pair<String, Any?>?) {
        if (pair?.first == InterperBookDetailsActivity.REQUEST_NEXT) {
            val current = viewModel.browseObserver.value ?: return
            play(current, 1)
        } else if (pair?.first == InterperBookDetailsActivity.REQUEST_PROGRESS) {
            val progress = pair.second as Float
            binding.rvCourse.post { sectionAdapter.notifyPlayingPosition(progress) }
        }
    }

    private fun play(data: InterperBookDetails.TeachVideo, skip: Int = 0) {
        viewModel.interpretBookObserver.value?.doOnSuccessWithValue { album ->
            val index = album.videoList?.indexOfFirst { it.videoId == data.videoId }
            val target = if (skip == 0) data else album.videoList?.getOrNull(index?.plus(skip) ?: 0)
            target ?: return@doOnSuccessWithValue
            if (album.hasPurchased || (index?.plus(skip)) == 0) {
                if (target.status != 1) {
                    ToastUtils.show(context, "正在更新课程，请稍后再试")
                    return@doOnSuccessWithValue
                }
                viewModel.play(target)
            } else {
                ToastUtils.show(context, getString(R.string.teach_pay_learn))
            }
        }
    }


}