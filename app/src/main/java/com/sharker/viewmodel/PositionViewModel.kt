package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharker.bean.CourseColumn
import com.sharker.bean.CourseColumnDetail
import com.sharker.http.ApiRepository
import com.sharker.bean.ApiResult
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch

/**
 * @description:
 * @author:  79120
 * @date :   2022/6/7 15:53
 */
class PositionViewModel(private val repository: ApiRepository) : ViewModel() {

    private val _catalogResult = MutableLiveData<ApiResult<List<CourseColumn>>>()
    val catalogResult: LiveData<ApiResult<List<CourseColumn>>> get() = _catalogResult

    private val _detailResult = MutableLiveData<ApiResult<CourseColumnDetail>>()
    val detailResult: LiveData<ApiResult<CourseColumnDetail>> get() = _detailResult

    fun getList() {
        viewModelScope.launch(CoroutineExceptionHandler { _, _ ->
            _catalogResult.postValue(ApiResult(null))
        }) {
            _catalogResult.postValue(repository.getPositionList())
        }
    }

    fun getDetail(type: Int) {
        viewModelScope.launch(CoroutineExceptionHandler { _, _ ->
            _detailResult.postValue(ApiResult(null))
        }) {
            _detailResult.postValue(repository.getPositionData(type))
        }
    }
}