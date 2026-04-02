package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharker.bean.ProfileAnalysis
import com.sharker.http.ApiRepository
import com.sharker.bean.ApiResult
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch

/**
 * @description:
 * @author:  79120
 * @date :   2022/1/7 14:45
 */
class CustomerProfileViewModel(private val repository: ApiRepository) : ViewModel() {
    private val _data = MutableLiveData<ApiResult<ProfileAnalysis>>()
    val data: LiveData<ApiResult<ProfileAnalysis>> get() = _data

    fun getData(id: Int) {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _data.value = ApiResult(e.message)
        }) {
            _data.postValue(repository.getCustomerAnalysis(id))
        }
    }
}