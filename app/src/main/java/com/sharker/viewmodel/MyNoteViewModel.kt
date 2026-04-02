package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharker.bean.ApiResult
import com.sharker.bean.Note
import com.sharker.bean.NoteByAlbum
import com.sharker.bean.PageData
import com.sharker.http.ApiRepository
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch

/**
 * @description:
 * @author:  79120
 * @date :   2022/11/8 16:14
 */
class MyNoteViewModel(private val repository: ApiRepository) : ViewModel() {
    //笔记清空事件
    private val _noteClear = MutableLiveData<NoteByAlbum>()
    val noteClear: LiveData<NoteByAlbum> get() = _noteClear

    //笔记删除事件
    private val _noteDelete = MutableLiveData<NoteByAlbum>()
    val noteDelete: LiveData<NoteByAlbum> get() = _noteDelete

    private val _itemSelect = MutableLiveData<NoteByAlbum>()
    val itemSelect: LiveData<NoteByAlbum> get() = _itemSelect

    fun onClickItem(note: NoteByAlbum) {
        _itemSelect.value = note
    }

    fun onDeleteNote(note: Note) {
        val currentDetail = _itemSelect.value ?: return
        if (currentDetail.albumId != note.albumId) return
        val targetCourse = currentDetail.courseList?.find { it.courseId == note.courseId } ?: return
        if (targetCourse.noteList.remove(note)) {
            val allNotes = currentDetail.courseList!!.flatMap { it.noteList }.toList()
            if (allNotes.isEmpty()) {
                _noteClear.value = currentDetail
            } else {
                _noteDelete.value = currentDetail
            }
        }
    }

    private val _notesResult = MutableLiveData<ApiResult<PageData<NoteByAlbum>>>()
    val notesResult: LiveData<ApiResult<PageData<NoteByAlbum>>> get() = _notesResult

    /**
     * 删除笔记
     */
    fun getPagingNotes(pageNo: Int) {
        viewModelScope.launch(CoroutineExceptionHandler { _, _ ->
            _notesResult.postValue(ApiResult("获取失败"))
        }) {
            _notesResult.postValue(repository.getAllNote(pageNo, pageSize))
        }
    }

    companion object {
        const val pageSize = 10
    }
}