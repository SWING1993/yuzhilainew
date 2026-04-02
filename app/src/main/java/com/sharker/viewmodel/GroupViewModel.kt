package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharker.bean.ApiResult
import com.sharker.bean.group.Group
import com.sharker.http.ApiRepository
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * @description:
 * @author:  79120
 * @date :   2022/12/8 17:20
 */
class GroupViewModel(private val repository: ApiRepository) : ViewModel() {
    private val _groupsData = MutableLiveData<ApiResult<List<Group>>>()
    val groupsData: LiveData<ApiResult<List<Group>>> get() = _groupsData

    fun fetchData() {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            Timber.e(e.message)
        }) {
            _groupsData.postValue(repository.getGroups())
        }
    }

}