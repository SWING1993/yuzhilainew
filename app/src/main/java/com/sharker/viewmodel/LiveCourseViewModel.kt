package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharker.bean.LiveColumnData
import com.sharker.http.ApiRepository
import com.sharker.bean.ApiResult
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch

/**
 * @description:
 * @author:  79120
 * @date :   2022/9/14 10:55
 */
class LiveCourseViewModel(private val repository: ApiRepository) : ViewModel() {
    val livesObserver: LiveData<ApiResult<List<LiveColumnData>>> get() = _livesObserver
    private val _livesObserver = MutableLiveData<ApiResult<List<LiveColumnData>>>()

    val liveItemObserver: LiveData<ApiResult<LiveColumnData>> get() = _liveItemObserver
    private val _liveItemObserver = MutableLiveData<ApiResult<LiveColumnData>>()

    fun getLiveList() {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _livesObserver.postValue(ApiResult(e.message))
        }) {
            _livesObserver.postValue(repository.getLiveList())
        }
    }

    fun getLive(columnId: Int) {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _liveItemObserver.postValue(ApiResult(e.message))
        }) {
            _liveItemObserver.postValue(repository.getLiveColumn(columnId))
        }
    }
}