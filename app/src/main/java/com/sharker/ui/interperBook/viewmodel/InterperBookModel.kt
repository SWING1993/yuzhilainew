package com.sharker.ui.interperBook.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.sharker.R
import com.sharker.bean.AlbumRecord
import com.sharker.bean.AlbumRecordTeach

import com.sharker.bean.ApiResult
import com.sharker.bean.CourseData
import com.sharker.bean.interpretBook.BookTeachBean
import com.sharker.bean.interpretBook.InterperBookDetails

import com.sharker.bean.interpretBook.HomeInterperBook
import com.sharker.db.AppDatabase
import com.sharker.http.ApiRepository
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.util.concurrent.TimeUnit


class InterperBookModel (private val repository: ApiRepository ,private val database: AppDatabase) : ViewModel() {

    private var _paging: Pager<Int, HomeInterperBook>? = null
    val course: LiveData<PagingData<HomeInterperBook>>?
    get() = _paging?.flow?.cachedIn(viewModelScope)?.asLiveData(viewModelScope.coroutineContext)

    fun refreshPagingParam() {
        _paging = Pager(PagingConfig(10, 2)) {
            InterperBookPagingSource{no,size->
                repository.getInterperBookData(no,size)
            }
        }
    }

    fun getRefreshPagingParamCollect() {
        _paging = Pager(PagingConfig(10, 2)) {
            InterperBookPagingSource{no,size->
                repository.getRefreshPagingParamCollect(no,size)
            }
        }
    }

    private var _pagingHistory: Pager<Int, BookTeachBean>? = null
    val courseHistory: LiveData<PagingData<BookTeachBean>>?
        get() = _pagingHistory?.flow?.cachedIn(viewModelScope)?.asLiveData(viewModelScope.coroutineContext)
    fun getRefreshPagingParamTeachHistory() {
        _pagingHistory = Pager(PagingConfig(10, 2)) {
            BookHistoryPagingSource{no,size->
                repository.getRefreshPagingParamTeachHistory(no,size)
            }
        }
    }
    val interpretBookObserver: LiveData<ApiResult<InterperBookDetails>> get() = _interpretBookObserver
    private val _interpretBookObserver = MutableLiveData<ApiResult<InterperBookDetails>>()
    fun getInterpretBook(interpretId:String) {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _interpretBookObserver.postValue(ApiResult(e.message))
        }) {
//            _interpretBookObserver.postValue(repository.getInterpretBookDetails(interpretId))

            repository.getInterpretBookDetails(interpretId).let {
                _interpretBookObserver.postValue(it)
                setCollectStatus(it.result?.collectStatus == 1)
            }
        }
    }


    val browseObserver: LiveData<InterperBookDetails.TeachVideo> get() = _browseObserver
    private val _browseObserver = MutableLiveData<InterperBookDetails.TeachVideo>()

    fun play(data: InterperBookDetails.TeachVideo) {
        val last = _browseObserver.value
        if (last?.videoId != data.videoId) {
            _browseObserver.postValue(data)
        }
    }

    fun reportProgress(progress: Float) {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            Timber.e(e)
        }) {
            _browseObserver.value?.let { data ->
                data.vodPlayInfo.duration.let { duration ->
                  //  val percent = progress / TimeUnit.SECONDS.toMillis(duration.toLong())
                    repository.reportBookProgress(data.videoId, progress)
                }
            }
        }
    }

    //保存播放位置
    fun saveCurrentPlayPosition() {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            Timber.e(e)
        }) {
            val albumId = _interpretBookObserver.value?.result?.interpretId
            val data = _browseObserver.value
            if (albumId != null && data != null) {
                val saveObj = AlbumRecordTeach(albumId, data)
                try {
                    withContext(Dispatchers.IO) {
                        database.albumRecordTeachDao().insertData(saveObj)
                    }
                } catch (e: Exception) {
                    Timber.e(e)
                }
            }
        }
    }
    //获取播放位置
    fun getLastPlayPosition() {
        val album = _interpretBookObserver.value?.result ?: return
        var playMedia = album.videoList?.getOrNull(0)
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            Timber.e(e)
            playMedia?.let { play(it) }
        }) {
            try {
                withContext(Dispatchers.IO) {
                    database.albumRecordTeachDao().getData(album.interpretId)
                }?.let { playMedia = it.lastTeach }
                playMedia?.let { play(it) }
            } catch (e: Exception) {
                Timber.e(e)
                playMedia?.let { play(it) }
            }
        }
    }

    val broadcastObserver = MutableLiveData<Pair<String, Any?>>()
    fun setBroadcast(event: String, ext: Any? = null) {
        broadcastObserver.value = event to ext
    }

    //收藏
    fun collectTeach() {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            Timber.e(e)
        }) {
            _interpretBookObserver.value?.result?.let {
                repository.collectTeach(it.interpretId).doOnSuccess { _, _ ->
                    if (it.collectStatus==1){
                        it.collectStatus=0
                    }else{
                        it.collectStatus=1
                    }

                }
                if (it.collectStatus==1){
                    setCollectStatus(true)
                }else{
                    setCollectStatus(false)
                }

                //TODO(”添加SnakeBar跳转我的收藏“)
            }
        }
    }

    val collectButtonRes = MutableLiveData<Int>().apply {
        postValue(R.drawable.ic_collect)
    }
    private fun setCollectStatus(collect: Boolean = false) {
        collectButtonRes.value = when (collect) {
            true -> R.drawable.ic_collected
            false -> R.drawable.ic_collect
        }
    }
    fun reportStay(time: Long) {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            Timber.e(e)
        }) {
            val albumId = _interpretBookObserver.value?.result?.videoList
            if (albumId != null) {
               // repository.reportStay(albumId, time.toInt())
            }
        }
    }
}
