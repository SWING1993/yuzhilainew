package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.sharker.bean.ApiResult
import com.sharker.bean.BookList
import com.sharker.bean.lecture.LectureEntity
import com.sharker.http.ApiRepository
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch

class LectureViewModel (private val repository: ApiRepository) : ViewModel() {
    val lectureObserver: LiveData<ApiResult<List<LectureEntity>>> get() = _lectureObserver
    private val _lectureObserver = MutableLiveData<ApiResult<List<LectureEntity>>>()

    fun getLecture() {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _lectureObserver.postValue(ApiResult(e.message))
        }) {
            _lectureObserver.postValue(repository.getLectureData())
        }
    }
}