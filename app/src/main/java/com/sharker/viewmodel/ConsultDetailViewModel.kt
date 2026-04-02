package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharker.bean.ConsultCaseData
import com.sharker.http.ApiRepository
import com.sharker.bean.ApiResult
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch

/**
 * @description:
 * @author:  79120
 * @date :   2022/2/24 17:47
 */
class ConsultDetailViewModel(private val repository: ApiRepository) : ViewModel() {

    private val _collectState = MutableLiveData<ApiResult<Nothing>>()
    val collectState: LiveData<ApiResult<Nothing>> get() = _collectState

    fun collect() {
        val consultId = consultData.value?.result?.caseId ?: return
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _collectState.value = ApiResult(e.message)
        }) {
            _collectState.postValue(repository.collectConsult(consultId))
        }
    }

    private val _consultData = MutableLiveData<ApiResult<ConsultCaseData>>()
    val consultData: LiveData<ApiResult<ConsultCaseData>> get() = _consultData

    fun getConsultData(consultId: String) {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _consultData.value = ApiResult(e.message)
        }) {
            _consultData.postValue(repository.getConsultInfo(consultId))
        }
    }
}