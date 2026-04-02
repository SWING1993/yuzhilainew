package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharker.bean.ApiResult
import com.sharker.bean.group.GroupMember
import com.sharker.http.ApiRepository
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * @description:
 * @author:  79120
 * @date :   2023/2/3 16:54
 */
class GroupKickViewModel(private val repository: ApiRepository) : ViewModel() {
    //the result of kicked out by group leader
    private val _kicksResult = MutableLiveData<List<ApiResult<Nothing>>>()
    val kicksResult: LiveData<List<ApiResult<Nothing>>> get() = _kicksResult

    //群主踢人(列表操作)
    fun groupKicks(groupId: Int, members: List<GroupMember>) {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            Timber.e(e.message)
        }) {
            _kicksResult.postValue(repository.groupKicks(groupId, members))
        }
    }
}