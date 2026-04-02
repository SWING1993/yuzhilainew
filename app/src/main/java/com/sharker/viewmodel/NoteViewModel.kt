package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharker.bean.ApiResult
import com.sharker.bean.Note
import com.sharker.bean.NoteByCourse
import com.sharker.http.ApiRepository
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch

/**
 * @description:
 * @author:  79120
 * @date :   2022/11/4 13:59
 */
class NoteViewModel(private val repository: ApiRepository) : ViewModel() {
    private val _addResult = MutableLiveData<ApiResult<Note>>()
    val addResult: LiveData<ApiResult<Note>> get() = _addResult

    /**
     * 获取默认地址
     */
    fun addNote(courseId: String, note: String) {
        viewModelScope.launch(CoroutineExceptionHandler { _, _ ->
            _addResult.postValue(ApiResult("提交失败"))
        }) {
            _addResult.postValue(repository.addNote(courseId, note))
        }
    }

    private val _delResult = MutableLiveData<ApiResult<Nothing>>()
    val delResult: LiveData<ApiResult<Nothing>> get() = _delResult

    /**
     * 删除笔记
     */
    fun delNote(noteId: String) {
        viewModelScope.launch(CoroutineExceptionHandler { _, _ ->
            _delResult.postValue(ApiResult("删除失败"))
        }) {
            _delResult.postValue(repository.deleteNote(noteId).also { it.ext = noteId })
        }
    }

    private val _targetResult = MutableLiveData<ApiResult<List<NoteByCourse>>>()
    val targetResult: LiveData<ApiResult<List<NoteByCourse>>> get() = _targetResult

    /**
     * 获取指定专辑笔记
     */
    fun getTargetNote(albumId: String) {
        viewModelScope.launch(CoroutineExceptionHandler { _, _ ->
            _targetResult.postValue(ApiResult(""))
        }) {
            _targetResult.postValue(repository.getTargetNote(albumId))
        }
    }
}