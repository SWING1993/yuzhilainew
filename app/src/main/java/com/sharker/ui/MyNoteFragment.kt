package com.sharker.ui

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.transition.Fade
import com.common.anko.dp
import com.common.decoration.RecyclerLinearDivider
import com.common.property.Property.viewBinding
import com.sharker.R
import com.sharker.adapter.*
import com.sharker.bean.NoteByAlbum
import com.sharker.databinding.FragmentMyNoteBinding
import com.sharker.viewmodel.MyNoteViewModel
import org.koin.androidx.viewmodel.ext.android.sharedViewModel

/**
 * @description:
 * @author:  79120
 * @date :   2022/10/27 14:11
 */
class MyNoteFragment : Fragment(R.layout.fragment_my_note) {
    private val binding by viewBinding(FragmentMyNoteBinding::bind)
    private val viewModel by sharedViewModel<MyNoteViewModel>()
    private var onInteractListener: OnInteractListener? = null
    private var pageNo: Int = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        reenterTransition = Fade().setStartDelay(180)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.getPagingNotes(pageNo)
        val rvAdapter = MyNoteAdapter { v, data ->
            onInteractListener?.onInteract(v, data)
        }
        val stateAdapter = NoteStateAdapter()
        binding.swipe.setOnRefreshListener {
            pageNo = 1
            viewModel.getPagingNotes(pageNo)
        }
        binding.swipe.setOnLoadMoreListener {
            pageNo++
            viewModel.getPagingNotes(pageNo)
        }
        binding.rv.layoutManager = LinearLayoutManager(context)
        binding.rv.adapter = ConcatAdapter(rvAdapter, stateAdapter)
        binding.rv.addItemDecoration(RecyclerLinearDivider(15.dp, Color.TRANSPARENT))
        viewModel.notesResult.observe(viewLifecycleOwner) { result ->
            result.doOnSuccessWithValue { data ->
                rvAdapter.submit(data.records)
                if (data.current == 1) {
                    binding.swipe.finishRefresh()
                    if (data.total == 0) {
                        stateAdapter.submit(STATE_EMPTY)
                    } else {
                        stateAdapter.submit(STATE_NORMAL)
                    }
                    if (data.current * data.size >= data.total) {
                        binding.swipe.setNoMoreData(true)
                    }
                } else {
                    if (data.current * data.size < data.total) {
                        binding.swipe.finishLoadMore()
                    } else {
                        binding.swipe.finishLoadMoreWithNoMoreData()
                    }
                }
            }
            result.doOnFailure { _, _ ->
                rvAdapter.submit(emptyList())
                stateAdapter.submit(STATE_ERROR)
                if (pageNo == 1) {
                    binding.swipe.finishRefresh(false)
                } else {
                    binding.swipe.finishLoadMore(false)
                }
            }
        }
        viewModel.noteDelete.observe(viewLifecycleOwner) { target ->
            rvAdapter.notifyReduced(target.albumId)
        }
        viewModel.noteClear.observe(viewLifecycleOwner) { target ->
            rvAdapter.notifyRemoved(target)
            if (rvAdapter.itemCount == 0) {
                stateAdapter.submit(STATE_EMPTY)
            }
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnInteractListener) {
            onInteractListener = context
        }
    }

    override fun onDetach() {
        super.onDetach()
        onInteractListener = null
    }

    interface OnInteractListener {
        fun onInteract(view: View, data: NoteByAlbum)
    }
}