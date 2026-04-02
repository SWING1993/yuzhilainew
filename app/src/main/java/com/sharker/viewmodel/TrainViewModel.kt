package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.sharker.bean.TrainCourse
import com.sharker.http.ApiRepository

/**
 * @description:
 * @author:  79120
 * @date :   2022/4/25 9:02
 */
class TrainViewModel(private val repository: ApiRepository) : ViewModel() {

    private var _paging: Pager<Int, TrainCourse>? = null
    val course: LiveData<PagingData<TrainCourse>>?
        get() = _paging?.flow?.cachedIn(viewModelScope)
            ?.asLiveData(viewModelScope.coroutineContext)

    fun refreshPagingParam() {
        _paging = Pager(PagingConfig(10, 2)) {
            TrainPagingSource{no,size->
                repository.getTrainData(no,size)
            }
        }
    }
}