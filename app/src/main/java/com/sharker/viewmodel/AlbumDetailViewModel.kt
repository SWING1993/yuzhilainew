package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharker.R
import com.sharker.bean.AlbumData
import com.sharker.bean.AlbumRecord
import com.sharker.bean.ApiResult
import com.sharker.bean.CourseData
import com.sharker.db.AppDatabase
import com.sharker.http.ApiRepository
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.util.concurrent.TimeUnit

/**
 * @description:
 * @author:  79120
 * @date :   2022/5/20 10:49
 */
class AlbumDetailViewModel(
    private val repository: ApiRepository,
    private val database: AppDatabase
) : ViewModel() {
    val broadcastObserver = MutableLiveData<Pair<String, Any?>>()

    val loadObserver: LiveData<ApiResult<AlbumData>> get() = _loadObserver
    private val _loadObserver = MutableLiveData<ApiResult<AlbumData>>()

    val browseObserver: LiveData<CourseData> get() = _browseObserver
    private val _browseObserver = MutableLiveData<CourseData>()

    val collectButtonRes = MutableLiveData<Int>().apply {
        postValue(R.drawable.ic_collect)
    }

    fun getData(value: String) {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _loadObserver.postValue(ApiResult(e.message))
        }) {
            repository.getAlbumData(value).let {
                _loadObserver.postValue(it)
                setCollectStatus(it.result?.collectStatus == true)
            }
        }
    }

    fun play(data: CourseData) {
        val last = _browseObserver.value
        if (last?.courseId != data.courseId) {
            _browseObserver.postValue(data)
        }
    }

    fun collect() {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            Timber.e(e)
        }) {
            _loadObserver.value?.result?.let {
                repository.collectAlbum(it.albumId).doOnSuccess { _, _ ->
                    it.collectStatus = !it.collectStatus
                }
                setCollectStatus(it.collectStatus)
                //TODO(”添加SnakeBar跳转我的收藏“)
            }
        }
    }

    fun reportProgress(progress: Float) {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            Timber.e(e)
        }) {
            _browseObserver.value?.let { data ->
                data.vodPlayInfo.duration.let { duration ->
                    val percent = progress / TimeUnit.SECONDS.toMillis(duration.toLong())
                    repository.reportProgress(data.courseId, percent)
                }
            }
        }
    }

    fun reportStay(time: Long) {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            Timber.e(e)
        }) {
            val albumId = _loadObserver.value?.result?.albumId
            if (albumId != null) {
                repository.reportStay(albumId, time.toInt())
            }
        }
    }

    fun getLastPlayPosition() {
        val album = loadObserver.value?.result ?: return
        var playMedia = album.courseList.getOrNull(0)
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            Timber.e(e)
            playMedia?.let { play(it) }
        }) {
            try {
                withContext(Dispatchers.IO) {
                    database.albumRecordDao().getData(album.albumId)
                }?.let { playMedia = it.last }
                playMedia?.let { play(it) }
            } catch (e: Exception) {
                Timber.e(e)
                playMedia?.let { play(it) }
            }
        }
    }

    fun saveCurrentPlayPosition() {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            Timber.e(e)
        }) {
            val albumId = _loadObserver.value?.result?.albumId
            val data = _browseObserver.value
            if (albumId != null && data != null) {
                val saveObj = AlbumRecord(albumId, data)
                try {
                    withContext(Dispatchers.IO) {
                        database.albumRecordDao().insertData(saveObj)
                    }
                } catch (e: Exception) {
                    Timber.e(e)
                }
            }
        }
    }

    fun setBroadcast(event: String, ext: Any? = null) {
        broadcastObserver.value = event to ext
    }

    private fun setCollectStatus(collect: Boolean = false) {
        collectButtonRes.value = when (collect) {
            true -> R.drawable.ic_collected
            false -> R.drawable.ic_collect
        }
    }
}