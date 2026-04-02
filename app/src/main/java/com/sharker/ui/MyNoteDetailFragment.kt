package com.sharker.ui

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.transition.*
import com.common.anko.gravity_bottom
import com.common.property.Property.viewBinding
import com.common.view.Toasty
import com.sharker.R
import com.sharker.adapter.MyNoteAdapter
import com.sharker.adapter.NoteAdapterDivider
import com.sharker.adapter.NoteDetailAdapter
import com.sharker.bean.Note
import com.sharker.bean.Section
import com.sharker.databinding.FragmentMyNoteDetailBinding
import com.sharker.dialog.MessageTipDialog
import com.sharker.viewmodel.MyNoteViewModel
import com.sharker.viewmodel.NoteDeleteViewModel
import org.koin.android.ext.android.get
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel


class MyNoteDetailFragment : Fragment(R.layout.fragment_my_note_detail) {
    private val binding by viewBinding(FragmentMyNoteDetailBinding::bind)
    private val delViewModel by viewModel<NoteDeleteViewModel>()
    private val dataViewModel by sharedViewModel<MyNoteViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sharedElementEnterTransition = TransitionSet().also {
            it.ordering = TransitionSet.ORDERING_TOGETHER
            it.addTransition(ChangeBounds())
            it.addTransition(ChangeTransform())
            it.addTransition(ChangeImageTransform())
        }
        enterTransition = Slide().also {
            it.slideEdge = gravity_bottom
        }
        postponeEnterTransition()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val headerAdapter = MyNoteAdapter()
        val detailAdapter = NoteDetailAdapter { deleteNote(it) }
        binding.rv.layoutManager = LinearLayoutManager(context)
        binding.rv.adapter = ConcatAdapter(headerAdapter, detailAdapter)
        binding.rv.addItemDecoration(NoteAdapterDivider())
        dataViewModel.itemSelect.observe(viewLifecycleOwner) { result ->
            headerAdapter.submit(mutableListOf(result))
            val data = mutableListOf<Section<Note>>()
            //遍历课程
            result.courseList?.forEach { course ->
                if (course.noteList.isNotEmpty()) {
                    data.add(Section<Note>(true).also { it.headerText = course.courseTitle })
                    //遍历笔记
                    course.noteList.forEach { note ->
                        data.add(Section<Note>(false).also { it.data = note })
                    }
                }
            }
            detailAdapter.submit(data)
            binding.rv.post {
                startPostponedEnterTransition()
            }
        }
        delViewModel.delResult.observe(viewLifecycleOwner) { result ->
            result.doOnSuccessWithMsg { msg ->
                Toasty.success(requireContext(), msg).show()
                val note = result.ext
                if (note is Note) {
                    detailAdapter.notifyRemoved(note.noteId)
                    headerAdapter.notifyReduced(note.albumId)
                    dataViewModel.onDeleteNote(note)
                }
            }
            result.doOnFailure { _, s -> Toasty.success(requireContext(), s ?: "操作失败").show() }
        }
    }

    private fun deleteNote(note: Note) {
        val dialog = get<MessageTipDialog>()
        dialog.setTitleText(getString(R.string.tip))
        dialog.setContentText("确认要删除此笔记？")
        dialog.setBtnText("确定删除")
        dialog.setShowCancel(true)
        dialog.setOnDialogButtonClickListener {
            delViewModel.delNote(note)
        }
        dialog.show(childFragmentManager, "confirm")
    }
}