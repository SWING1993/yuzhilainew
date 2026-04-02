package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharker.app.PersistentStorage
import com.sharker.bean.ApiResult
import com.sharker.bean.GroupJoiner
import com.sharker.bean.group.Group
import com.sharker.http.ApiRepository
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * @description:
 * @author:  79120
 * @date :   2022/12/7 15:33
 */
class GroupNewViewModel(private val repository: ApiRepository) : ViewModel() {
    val userData = PersistentStorage.userInfo
    private val _createResult = MutableLiveData<ApiResult<Group>>()
    val createResult: LiveData<ApiResult<Group>> get() = _createResult

    fun createCreator(): GroupJoiner {
        return GroupJoiner(userData?.userNickname, userData?.userAvatar, userData?.userId, userData?.userTel)
    }

    fun createGroup(groupName: String, groupAvatar: String, ids: Array<String>) {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            Timber.e(e.message)
        }) {
            _createResult.postValue(repository.createGroup(groupName, groupAvatar, ids))
        }
    }
}