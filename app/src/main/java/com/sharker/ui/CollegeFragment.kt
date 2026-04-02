package com.sharker.ui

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
import com.sharker.bean.AlbumData
import com.sharker.bean.COLLEGE_SKILL
import com.sharker.bean.College
import com.sharker.databinding.FragmentCollegeBinding
import com.sharker.ui.lesson.activity.AudioListActivity
import com.sharker.ui.lesson.activity.VideoCourseActivity
import com.sharker.util.CheckLoginUtils
import com.sharker.viewmodel.CollegeViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class CollegeFragment : Fragment(R.layout.fragment_college) {
    private val binding by viewBinding(FragmentCollegeBinding::bind)
    private val viewModel by viewModel<CollegeViewModel>()
    private var albumType: Int = COLLEGE_SKILL

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            albumType = it.getInt(ARG_PARAM, COLLEGE_SKILL)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val rvAdapter = AlbumAdapter { toAlbumDetailPage(it) }
        val stateAdapter = StatusAdapter {
            if (it == STATE_ERROR) {
                viewModel.getCollegeData(albumType)
            }
        }
        binding.swipe.setOnRefreshListener {
            viewModel.getCollegeData(albumType)
        }
        binding.rv.layoutManager = LinearLayoutManager(context)
        binding.rv.adapter = ConcatAdapter(rvAdapter, stateAdapter)
        binding.rv.addItemDecoration(RecyclerLinearDivider(10.dp, Color.TRANSPARENT))
        viewModel.albumData.observe(viewLifecycleOwner) { result ->
            binding.swipe.finishRefresh()
            result.doOnSuccessWithValue {
                rvAdapter.submitList(it)
                if (it.isEmpty()) {
                    stateAdapter.submit(STATE_EMPTY)
                } else {
                    stateAdapter.submit(STATE_NORMAL)
                }
            }
            result.doOnFailure { _, _ ->
                stateAdapter.submit(STATE_ERROR)
            }
        }
        stateAdapter.submit(STATE_LOADING)
        viewModel.getCollegeData(albumType)
    }

    private fun toAlbumDetailPage(album: AlbumData?) {
        if (CheckLoginUtils.isLogout(context)) return
        album ?: return
        if (album.albumMediaType == 0) {
            VideoCourseActivity.launch(requireContext(), album.albumId)
        } else {
            AudioListActivity.launch(context, album.albumId)
        }
    }

    companion object {
        private const val ARG_PARAM = "arg_param"

        @JvmStatic
        fun newInstance(@College type: Int) =
            CollegeFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_PARAM, type)
                }
            }
    }
}