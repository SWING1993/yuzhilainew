package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.sharker.app.Constant
import com.sharker.bean.*
import com.sharker.bean.interpretBook.HomeInterperBook
import com.sharker.bean.lecture.LectureEntity
import com.sharker.bean.week.WeekEntity
import com.sharker.http.ApiRepository
import com.sharker.util.SingleLiveData
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch

/**
 * @description:
 * @author:  79120
 * @date :   2022/9/14 15:21
 */
class RecommendViewModel(private val repository: ApiRepository) : ViewModel() {

    private val _data = MutableLiveData<ApiResult<HomeData>>()
    val data: LiveData<ApiResult<HomeData>> get() = _data

    private val _liveState = SingleLiveData<ApiResult<LiveColumnData>>()
    val liveState: SingleLiveData<ApiResult<LiveColumnData>> get() = _liveState

    private val _hotCourse = MutableLiveData<ApiResult<PageData<AlbumData>>>()
    val hotCourse: LiveData<ApiResult<PageData<AlbumData>>> get() = _hotCourse

    private val _hotLive = MutableLiveData<ApiResult<List<LiveColumnData>>>()
    val hotLive: LiveData<ApiResult<List<LiveColumnData>>> get() = _hotLive
    private val _topicData = MutableLiveData<ApiResult<List<HomeLiveTopic>>>()
    val topicData: LiveData<ApiResult<List<HomeLiveTopic>>> get() = _topicData
    private val _weekBroadcastData = MutableLiveData<ApiResult<WeekEntity>>()
    val weekBroadcastData: LiveData<ApiResult<WeekEntity>> get() = _weekBroadcastData
    fun getHomeData(isCache: Boolean) {
        val cache = if (isCache) Constant.CACHE_CONTROL_NETWORK else null
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _data.value = ApiResult(e.message)
        }) {
            val result = repository.homeData()
            _data.postValue(result)
        }
    }
   //每周首播
    fun getWeekBroadcast(){
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _weekBroadcastData.value = ApiResult(e.message)
        }) {
            val result = repository.weekBroadcastData()
            _weekBroadcastData.postValue(result)
        }
    }

    fun getLiveStatus(columnId: Int) {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _liveState.value = ApiResult(e.message)
        }) {
            val result = repository.getLiveColumn(columnId)
            _liveState.postValue(result)
        }
    }

    fun getNewAndTopData() {
        getHotCourse()
        getHotLive()
    }

    private fun getHotCourse() {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _hotCourse.value = ApiResult(e.message)
        }) {
            _hotCourse.postValue(repository.getHotCourse())
        }   
    }

    private fun getHotLive() {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _hotLive.value = ApiResult(e.message)
        }) {
            _hotLive.postValue(repository.getLiveList(AVAILABLE_PLAYBACK))
        }
    }

    fun getHomeTopic() {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _topicData.value = ApiResult(e.message)
        }) {
            _topicData.postValue(repository.getHomeLiveTopic())
        }
    }

    val lectureObserver: LiveData<ApiResult<List<LectureEntity>>> get() = _lectureObserver
    private val _lectureObserver = MutableLiveData<ApiResult<List<LectureEntity>>>()
    fun getLecture() {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _lectureObserver.postValue(ApiResult(e.message))
        }) {
            _lectureObserver.postValue(repository.getLectureData())
        }
    }
    val interpretBookObserver: LiveData<ApiResult<List<HomeInterperBook>>> get() = _interpretBookObserver
    private val _interpretBookObserver = MutableLiveData<ApiResult<List<HomeInterperBook>>>()
    fun getInterpretBook() {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _interpretBookObserver.postValue(ApiResult(e.message))
        }) {
            _interpretBookObserver.postValue(repository.getInterpretBook())
        }
    }

}