package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharker.bean.UserData
import com.sharker.bean.ApiResult
import com.sharker.http.RequestService
import kotlinx.coroutines.launch

/**
 * @description:
 * @author:  79120
 * @date :   2022/9/2 14:39
 */
class UnRegisterViewModel(private val apiService: RequestService) : ViewModel() {
    private val _userDataResult = MutableLiveData<UserData>()
    val userDataResult: LiveData<UserData> get() = _userDataResult

    private val _deleteResult = MutableLiveData<ApiResult<String>>()
    val deleteResult: LiveData<ApiResult<String>> get() = _deleteResult

    private val _cancelDeleteResult = MutableLiveData<ApiResult<String>>()
    val cancelDeleteResult: LiveData<ApiResult<String>> get() = _cancelDeleteResult

    fun getSelfData() {
        viewModelScope.launch {
            val result = apiService.getSelfInfo()
            result.doOnSuccess { _, userData ->
                _userDataResult.postValue(userData)
            }
        }
    }

    fun delete() {
        viewModelScope.launch {
            val result = apiService.deleteSelf()
            result.doOnSuccess { _, data ->
                _deleteResult.postValue(data)
            }
        }
    }

    fun undelete() {
        viewModelScope.launch {
            val result = apiService.cancelDeleteSelf()
            result.doOnSuccess { _, data ->
                _cancelDeleteResult.postValue(data)
            }
        }
    }
}