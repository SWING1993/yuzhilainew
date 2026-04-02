package com.sharker.ui.lesson.fragment

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.GridLayoutManager
import com.common.anko.dp
import com.common.property.Property.viewBinding
import com.sharker.R
import com.sharker.adapter.CourseSelectionAdapter
import com.sharker.bean.CourseData
import com.sharker.databinding.FragmentSelectionBinding
import com.sharker.image.browse.ImagePreviewActivity
import com.sharker.ui.lesson.activity.VideoCourseActivity
import com.sharker.ui.lesson.adapter.PptAdapter
import com.sharker.util.AppUtil
import com.sharker.util.ContextExt.width
import com.sharker.util.ToastUtils
import com.sharker.viewmodel.AlbumDetailViewModel
import com.sharker.widget.RecycleGridDivider
import org.koin.androidx.viewmodel.ext.android.sharedViewModel

class SelectionFragment : Fragment(R.layout.fragment_selection) {
    private val binding by viewBinding(FragmentSelectionBinding::bind)
    private val viewModel by sharedViewModel<AlbumDetailViewModel>()

    private val sectionAdapter by lazy {
        CourseSelectionAdapter { play(it) }
    }
    private val pptAdapter by lazy {
        PptAdapter(requireContext().width() - 28.dp) { toDetailPpt(it) }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvCourse.addItemDecoration(RecycleGridDivider(10.dp))
        binding.rvCourse.layoutManager = GridLayoutManager(context, 2).also { manager ->
            manager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                override fun getSpanSize(position: Int): Int {
                    val itemType = binding.rvCourse.adapter?.getItemViewType(position)
                    return if (itemType == CourseSelectionAdapter.VIEW_TYPE) 1 else 2
                }
            }
        }
        binding.rvCourse.adapter = ConcatAdapter(
            ConcatAdapter.Config.Builder().setIsolateViewTypes(false).build(),
            sectionAdapter,
            pptAdapter
        )
        viewModel.loadObserver.observe(viewLifecycleOwner) {
            it.doOnSuccessWithValue { album ->
                sectionAdapter.submitList(album.accessPermission, album.courseList)
            }
        }
        viewModel.browseObserver.observe(viewLifecycleOwner) { data ->
            val index = sectionAdapter.currentList.indexOfFirst { it.courseId == data.courseId }
            sectionAdapter.notifyPlayingItem(index)
            pptAdapter.submitList(data.coursePpt)
        }
        viewModel.broadcastObserver.observe(viewLifecycleOwner) { handleBroadcast(it) }
    }

    private fun handleBroadcast(pair: Pair<String, Any?>?) {
        if (pair?.first == VideoCourseActivity.REQUEST_NEXT) {
            val current = viewModel.browseObserver.value ?: return
            play(current, 1)
        } else if (pair?.first == VideoCourseActivity.REQUEST_PROGRESS) {
            val progress = pair.second as Float
            binding.rvCourse.post { sectionAdapter.notifyPlayingPosition(progress) }
        }
    }

    private fun play(data: CourseData, skip: Int = 0) {
        viewModel.loadObserver.value?.doOnSuccessWithValue { album ->
            val index = album.courseList.indexOfFirst { it.courseId == data.courseId }
            val target = if (skip == 0) data else album.courseList.getOrNull(index + skip)
            target ?: return@doOnSuccessWithValue
            if (album.accessPermission || (index + skip) == 0) {
                if (target.courseStatus != 1) {
                    ToastUtils.show(context, "正在更新课程，请稍后再试")
                    return@doOnSuccessWithValue
                }
                viewModel.play(target)
            } else {
                ToastUtils.show(context, getString(R.string.please_pay_learn))
            }
        }
    }

    private fun toDetailPpt(item: String) {
        val images = pptAdapter.currentList.map { AppUtil.unitUrl(it) } as ArrayList
        ImagePreviewActivity.launch(requireActivity(), images, item)
    }
}