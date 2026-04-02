package com.sharker.ui

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import com.common.anko.dp
import com.common.anko.gone
import com.common.anko.onClick
import com.common.anko.visible
import com.common.decoration.RecyclerLinearDivider
import com.common.property.Property.viewBinding
import com.common.tools.bundleOf
import com.common.view.Toasty
import com.sharker.R
import com.sharker.adapter.*
import com.sharker.app.PersistentStorage
import com.sharker.bean.COLLEGE_MIDDLE
import com.sharker.bean.NoteForAdapter
import com.sharker.databinding.FragmentCourseNoteBinding
import com.sharker.dialog.BottomInputDialog
import com.sharker.dialog.MessageTipDialog
import com.sharker.viewmodel.AlbumDetailViewModel
import com.sharker.viewmodel.NoteViewModel
import com.umeng.analytics.MobclickAgent
import org.koin.android.ext.android.get
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

/**
 * @description:
 * @author:  79120
 * @date :   2022/11/4 9:30
 */
class NoteCourseFragment : Fragment(R.layout.fragment_course_note) {
    private val binding by viewBinding(FragmentCourseNoteBinding::bind)
    private val viewModel by sharedViewModel<AlbumDetailViewModel>()
    private val noteViewModel by viewModel<NoteViewModel>()
    private val stateAdapter by lazy { NoteStateAdapter { showWarning() } }
    private val contentAdapter by lazy { NoteListAdapter { deleteNote(it) } }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.rv.layoutManager = LinearLayoutManager(context)

        binding.rv.adapter = ConcatAdapter(stateAdapter, contentAdapter)
        binding.rv.addItemDecoration(RecyclerLinearDivider(15.dp, Color.TRANSPARENT))

        binding.bnWrite.onClick = { showInput() }
        noteViewModel.delResult.observe(viewLifecycleOwner) { result ->
            result.doOnSuccessWithMsg { msg ->
                Toasty.success(requireContext(), msg).show()
                contentAdapter.delNote(result.ext as? String)
                if (contentAdapter.itemCount == 0) {
                    stateAdapter.submit(STATE_EMPTY)
                }
            }
        }
        noteViewModel.addResult.observe(viewLifecycleOwner) { result ->
            result.doOnSuccess { msg, value ->
                Toasty.success(requireContext(), msg ?: "发布成功").show()
                if (stateAdapter.isAbnormal()) {
                    stateAdapter.submit(STATE_NORMAL)
                    binding.bnWrite.visibility = visible
                }
                contentAdapter.addNote(value, viewModel.browseObserver.value?.courseTitle)
                binding.rv.post {
                    binding.rv.smoothScrollToPosition(0)
                }
            }
            result.doOnFailure { _, s ->
                Toasty.error(requireContext(), s ?: "发布失败")
            }
        }
        noteViewModel.targetResult.observe(viewLifecycleOwner) { result ->
            result.doOnSuccessWithValue { data ->
                //如果没权限或者有权限但内容为空则不显示，否则显示
                if (data.isEmpty()) {
                    binding.bnWrite.visibility = gone
                    contentAdapter.addNotes(emptyList())
                    stateAdapter.submit(STATE_EMPTY)
                } else {
                    if (viewModel.loadObserver.value?.result?.accessPermission == true) {
                        binding.bnWrite.visibility = visible
                    }
                    stateAdapter.submit(STATE_NORMAL)
                    val mapResult = data.asSequence()
                        .flatMap { it.noteList.map { map -> NoteForAdapter(it.courseTitle, map) } }
                        .toList().reversed()
                    contentAdapter.addNotes(mapResult)
                }
            }
            result.doOnFailure { _, _ -> stateAdapter.submit(STATE_ERROR) }
        }
        viewModel.loadObserver.observe(viewLifecycleOwner) { result ->
            result.doOnSuccessWithValue { data ->
                noteViewModel.getTargetNote(data.albumId)
            }
        }
    }

    private fun showInput() {
        val inputDialog = get<BottomInputDialog>()
        val currentAlbumId = viewModel.loadObserver.value?.result?.albumId
        val previewText = PersistentStorage.note?.split("-")
        if (!previewText.isNullOrEmpty() && previewText[0] == currentAlbumId) {
            inputDialog.arguments = bundleOf("param_arg_text" to previewText.getOrNull(1))
        }
        inputDialog.setOnEditPublishedListener {
            val currentCourseId = viewModel.browseObserver.value?.courseId
            if (currentCourseId != null) {
                noteViewModel.addNote(currentCourseId, it)
                MobclickAgent.onEvent(context, "noteBrowse")
            } else {
                Toasty.warning(requireContext(), "请先选择对应课程播放").show()
            }
        }
        //保存未完成的笔记
        inputDialog.setOnEditAfterDismissListener {
            if (currentAlbumId != null) {
                PersistentStorage.note = "$currentAlbumId-$it"
            }
        }
        inputDialog.show(childFragmentManager, "note")
    }

    private fun deleteNote(noteId: String) {
        val dialog = get<MessageTipDialog>()
        dialog.setTitleText(getString(R.string.tip))
        dialog.setContentText("确认要删除此笔记？")
        dialog.setBtnText("确定删除")
        dialog.setShowCancel(true)
        dialog.setOnDialogButtonClickListener { noteViewModel.delNote(noteId) }
        dialog.show(childFragmentManager, "confirm")
    }

    private fun showWarning() {
        val data = viewModel.loadObserver.value?.result ?: return
        if (!data.accessPermission) {
            val dialog = get<MessageTipDialog>()
            dialog.setTitleText(getString(R.string.tip))
            val desc = if (data.albumType == COLLEGE_MIDDLE) {
                "加入中层班后可写笔记"
            } else {
                "购买单课或开通大年卡后可写笔记"
            }
            dialog.setContentText(desc)
            dialog.setBtnText("我知道了")
            dialog.show(childFragmentManager, "tip")
            return
        }
        showInput()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        val currentAlbumId = viewModel.loadObserver.value?.result?.albumId
        val previewText = PersistentStorage.note?.split("-")
        if (!previewText.isNullOrEmpty() && previewText[0] == currentAlbumId) {
            PersistentStorage.note = null
        }
    }
}