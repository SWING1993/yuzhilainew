package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharker.bean.UserData
import com.sharker.bean.VersionData
import com.sharker.http.ApiRepository
import com.sharker.bean.ApiResult
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch

/**
 * @description:
 * @author:  79120
 * @date :   2022/6/9 17:48
 */
class MainViewModel(private val repository: ApiRepository) : ViewModel() {
    val userObserver: LiveData<ApiResult<UserData>> get() = _userObserver
    private val _userObserver = MutableLiveData<ApiResult<UserData>>()

    val versionObserver: LiveData<ApiResult<VersionData>> get() = _versionObserver
    private val _versionObserver = MutableLiveData<ApiResult<VersionData>>()

    fun getUserData() {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _userObserver.postValue(ApiResult(e.message))
        }) {
            _userObserver.postValue(repository.getUserData())
        }
    }

    fun getVersionData() {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _versionObserver.postValue(ApiResult(e.message))
        }) {
            _versionObserver.postValue(repository.getVersionData())
        }
    }
}