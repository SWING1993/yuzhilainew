package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharker.bean.ApiResult
import com.sharker.bean.Note
import com.sharker.http.ApiRepository
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch

/**
 * @description:
 * @author:  79120
 * @date :   2022/11/8 16:03
 */
class NoteDeleteViewModel(private val repository: ApiRepository) : ViewModel() {
    private val _delResult = MutableLiveData<ApiResult<Nothing>>()
    val delResult: LiveData<ApiResult<Nothing>> get() = _delResult

    /**
     * 删除笔记
     */
    fun delNote(note: Note) {
        viewModelScope.launch(CoroutineExceptionHandler { _, _ ->
            _delResult.postValue(ApiResult("操作失败"))
        }) {
            _delResult.postValue(repository.deleteNote(note.noteId).also { it.ext = note })
        }
    }
}