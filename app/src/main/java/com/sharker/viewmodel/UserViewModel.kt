package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharker.bean.user.ApplyForAgentResult
import com.sharker.http.ApiRepository
import com.sharker.bean.ApiResult
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch

/**
 * @description:
 * @author:  79120
 * @date :   2022/6/15 10:00
 */
class UserViewModel(private val repository: ApiRepository) : ViewModel() {
    val applyState: LiveData<ApiResult<ApplyForAgentResult>> get() = _applyState
    private val _applyState = MutableLiveData<ApiResult<ApplyForAgentResult>>()

    fun getApplyState() {
        viewModelScope.launch(CoroutineExceptionHandler { _, _ ->
            _applyState.postValue(ApiResult(null))
        }) {
            _applyState.postValue(repository.applyAgentState())
        }
    }

}