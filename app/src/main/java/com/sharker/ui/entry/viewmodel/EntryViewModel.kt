package com.sharker.ui.entry.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.sharker.bean.EntryRecords
import com.sharker.http.ApiRepository

class EntryViewModel (private val repository: ApiRepository) : ViewModel() {

    private var _paging: Pager<Int, EntryRecords>? = null
    val course: LiveData<PagingData<EntryRecords>>?
        get() = _paging?.flow?.cachedIn(viewModelScope)
            ?.asLiveData(viewModelScope.coroutineContext)

    fun refreshPagingParam(lectureStatus: String) {
        _paging = Pager(PagingConfig(10, 2)) {
            EntryPagingSource{no,size->
                repository.getRecordsData(lectureStatus,no,size)
            }
        }
    }
}
