package com.sharker.ui.lesson

import android.media.browse.MediaBrowser
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.common.anko.*
import com.common.decoration.RecyclerLinearDivider
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.sharker.R
import com.sharker.adapter.AudioListAdapter
import com.sharker.bean.MediaItemData
import com.sharker.util.ToastUtils
import com.sharker.viewmodel.AudioBrowseViewModel
import org.koin.androidx.viewmodel.ext.android.sharedViewModel

/**
 *
 * A fragment that shows a list of items as a modal bottom sheet.
 *
 * You can show this modal bottom sheet from your activity like this:
 * <pre>
 *    PlayListDialogFragment.newInstance().show(supportFragmentManager, "dialog")
 * </pre>
 */
class PlayListDialogFragment : BottomSheetDialogFragment() {
    private lateinit var recyclerView: RecyclerView
    private val viewModel by sharedViewModel<AudioBrowseViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        return LinearLayout {
            layoutParams = ViewGroup.LayoutParams(match_parent, wrap_content)
            orientation = vertical

            TextView {
                layoutParams = ViewGroup.LayoutParams(wrap_content, wrap_content)
                padding_start = 12
                padding_top = 20
                padding_bottom = 10
                textStyle = bold
                textSize = 15F
                text = getString(R.string.play_list)
            }

            recyclerView = RecyclerView {
                layoutParams = ViewGroup.LayoutParams(match_parent, 360.dp)
                setFadingEdgeLength(10.dp)
                isVerticalFadingEdgeEnabled = true
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val viewParent = view.parent as View
        viewParent.setBackgroundResource(R.drawable.bg_dialog_bottom)
        val rvAdapter = AudioListAdapter {
        }


        rvAdapter.setOnItemSingleClickListener { it, position ->
            if (it.playable == MediaBrowser.MediaItem.FLAG_PLAYABLE) {
                // val nowPlaying = viewModel.nowPlayingMedia.value?.i
                viewModel.togglePlay(it.courseId, it.title)
                rvAdapter.notifyPlayingItem(position)
            } else {
                ToastUtils.show(context, getString(R.string.please_pay_learn))
            }
        }
        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = rvAdapter
        recyclerView.addItemDecoration(RecyclerLinearDivider())
        viewModel.getMediaItems()?.let { currentList ->
            rvAdapter.submitList(currentList)
            viewModel.nowPlayingMedia.value?.let { item ->
                val nowPlaying = viewModel.nowPlayingMedia.value?.id
                val currentIndex = currentList.indexOfFirst { nowPlaying == it.courseId }
                recyclerView.post { rvAdapter.notifyPlayingItem(currentIndex) }
            }
        }
        viewModel.nowPlayingMedia.observe(viewLifecycleOwner) { item ->
            val nowPlaying = viewModel.nowPlayingMedia.value?.id
            val currentIndex = rvAdapter.currentList.indexOfFirst { nowPlaying== it.courseId }
            rvAdapter.notifyPlayingItem(currentIndex)
        }
    }

    companion object {
        fun newInstance(): PlayListDialogFragment {
            return PlayListDialogFragment()
        }
    }
}