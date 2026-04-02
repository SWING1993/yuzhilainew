package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharker.bean.LiveColumnData
import com.sharker.bean.other.Notice
import com.sharker.http.ApiRepository
import com.sharker.bean.ApiResult
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch

/**
 * @description:
 * @author:  79120
 * @date :   2022/9/14 16:47
 */
class ActionViewModel(private val repository: ApiRepository) : ViewModel() {
    val noticeObserver: LiveData<ApiResult<Notice>> get() = _noticeObserver
    private val _noticeObserver = MutableLiveData<ApiResult<Notice>>()

    private val _liveState = MutableLiveData<ApiResult<LiveColumnData>>()
    val liveState: LiveData<ApiResult<LiveColumnData>> get() = _liveState

    fun getNoticeData() {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _noticeObserver.postValue(ApiResult(e.message))
        }) {
            _noticeObserver.postValue(repository.getNoticeData())
        }
    }

    fun getLiveStatus(columnId: Int) {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _liveState.value = ApiResult(e.message)
        }) {
            _liveState.postValue(repository.getLiveColumn(columnId))
        }
    }
}