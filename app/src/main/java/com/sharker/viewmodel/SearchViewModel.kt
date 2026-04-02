package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharker.bean.AlbumData
import com.sharker.bean.ApiResult
import com.sharker.bean.KeywordRecord
import com.sharker.bean.SearchKeyword
import com.sharker.db.AppDatabase
import com.sharker.http.ApiRepository
import kotlinx.coroutines.*
import timber.log.Timber

/**
 * @description:
 * @author:  79120
 * @date :   2020/9/2 21:23
 */
class SearchViewModel(
    private val repository: ApiRepository,
    private val database: AppDatabase
) : ViewModel() {
    val hotObserver: LiveData<ApiResult<List<SearchKeyword>>> get() = _hotObserver
    private val _hotObserver = MutableLiveData<ApiResult<List<SearchKeyword>>>()

    val loadObserver: LiveData<ApiResult<List<AlbumData>>> get() = _loadObserver
    private val _loadObserver = MutableLiveData<ApiResult<List<AlbumData>>>()

    val historyObserver: LiveData<List<KeywordRecord>> get() = _historyObserver
    private val _historyObserver = MutableLiveData<List<KeywordRecord>>()

    fun search(keyword: String) {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _loadObserver.postValue(ApiResult(e.message))
        }) {
            _loadObserver.postValue(repository.search(keyword))
        }
    }

    fun getSearchHot() {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _hotObserver.postValue(ApiResult(e.message))
        }) {
            _hotObserver.postValue(repository.getHotSearch())
        }
    }

    fun saveRecord(keyword: String) {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            Timber.e(e)
        }) {
            withContext(Dispatchers.IO) {
                database.keywordDao().insertData(KeywordRecord(keyword))
            }
        }
    }

    fun removeRecord(record: KeywordRecord) {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            Timber.e(e)
        }) {
            withContext(Dispatchers.IO) {
                database.keywordDao().delete(record)
            }
            delay(300)
            getRecord()
        }
    }

    fun clearRecord() {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            Timber.e(e)
        }) {
            withContext(Dispatchers.IO) {
                database.keywordDao().deleteAll()
            }
            getRecord()
        }
    }

    fun getRecord() {
        viewModelScope.launch(CoroutineExceptionHandler { _, _ ->
            _historyObserver.value = emptyList()
        }) {
            val data = withContext(Dispatchers.IO) {
                database.keywordDao().getData()
            } ?: emptyList()
            _historyObserver.postValue(data)
        }
    }

}