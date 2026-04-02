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
import com.sharker.app.Constant.*
import com.sharker.app.PersistentStorage
import com.sharker.bean.ApiResult
import com.sharker.bean.LiveChatData
import com.sharker.bean.LiveItem
import com.sharker.bean.LoginParam
import com.sharker.bean.Msg.ChatMsgEntity
import com.sharker.bean.MsgParam
import com.sharker.bean.UserData
import com.sharker.bean.interpretBook.BookTeachBean
import com.sharker.bean.live.ChatEntity
import com.sharker.bean.week.WeekEntity
import com.sharker.db.AppDatabase
import com.sharker.http.ApiRepository
import com.sharker.ui.interperBook.viewmodel.BookHistoryPagingSource
import com.sharker.ui.live.adapter.ChatPagingSource
import com.sharker.util.IMUtil
import com.tencent.imsdk.v2.V2TIMCallback
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber

/**
 * @description:
 * @author:  79120
 * @date :   2021/12/10 15:59
 */
class LiveBrowseViewModel(
    private val repository: ApiRepository,
    private val database: AppDatabase
) : ViewModel() {
    val userInfo: UserData? = PersistentStorage.userInfo

    private val _liveData = MutableLiveData<LiveItem>()
    val liveData: LiveData<LiveItem> get() = _liveData

    private val _errorData = MutableLiveData<String>()
    val errorData: LiveData<String> get() = _errorData

    fun refreshLiveData(liveId: String) {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _errorData.postValue(e.message)
        }) {
            val data = repository.getLiveData(liveId)
            data.doOnSuccess { _, liveItem -> _liveData.postValue(liveItem) }
            data.doOnFailure { _, s -> _errorData.postValue(s) }

        }
      /*  viewModelScope.launch {
            val data = repository.getLiveData(liveId)
            data.doOnSuccess { _, liveItem -> _liveData.postValue(liveItem) }
            data.doOnFailure { _, s -> _errorData.postValue(s) }
        }*/
    }

    //ppt
    private val _mPptLockLivaData = MutableLiveData<Boolean>()
    val mPptLockLivaData: LiveData<Boolean> get() = _mPptLockLivaData

    fun unlock(pptId: Int) {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            // _errorData.value = ApiResult(null)
            _mPptLockLivaData.postValue(false)
        }) {
            val data = repository.unlock(pptId)
            data.doOnSuccess { _, _ -> _mPptLockLivaData.postValue(true) }
            data.doOnFailure { _, _ -> _mPptLockLivaData.postValue(false) }

        }
      /*  viewModelScope.launch {
            val data = repository.unlock(pptId)
            data.doOnSuccess { _, _ -> _mPptLockLivaData.postValue(true) }
            data.doOnFailure { _, _ -> _mPptLockLivaData.postValue(false) }
        }*/
    }

    //弹幕
    private val _mDanmuLivaData = MutableLiveData<Pair<String, Int>>()
    val mDanmuLivaData: LiveData<Pair<String, Int>> get() = _mDanmuLivaData

    fun receivedLiveMessageDanmu(message: String, role: Int) {
        _mDanmuLivaData.value = message to role
    }

    //消息
    private val _mMessageLivaData = MutableLiveData<String>()
    val mMessageLivaData: LiveData<String> get() = _mMessageLivaData

    fun sendMessage(message: String) {
        _mMessageLivaData.value = message
    }

    //消息
    private val _mIMInitLivaData = MutableLiveData<Int>()
    val mIMInitLivaData: LiveData<Int> get() = _mIMInitLivaData

    fun loginIMAccount() {
        if (userInfo == null) {
            _mIMInitLivaData.value = IM_LOGIN_EXCEPTION
            return
        }
        if (!IMUtil.checkLoginStatus()) {
            IMUtil.login(userInfo.userId, object : V2TIMCallback {
                override fun onError(code: Int, desc: String) {
                    _mIMInitLivaData.value = IM_LOGIN_EXCEPTION
                }

                override fun onSuccess() {
                    IMUtil.updateUserInfo(userInfo.userNickname)
                    joinIMGroup()
                }
            })
        } else {
            joinIMGroup()
        }
    }

    fun joinIMGroup() {
        IMUtil.joinGroup(object : V2TIMCallback {
            override fun onError(code: Int, desc: String) {
                _mIMInitLivaData.value = IM_INIT_EXCEPTION
            }

            override fun onSuccess() {
                _mIMInitLivaData.value = IM_TIP
            }
        })
    }

    val chatRecord: LiveData<LiveChatData> get() = _chatRecord
    private val _chatRecord = MutableLiveData<LiveChatData>()

    /**
     * 保存聊天记录
     */
    fun saveLiveChat(data: List<ChatEntity>, heart: Int) {
        val liveId = liveData.value?.liveId ?: return
        val savedObj = LiveChatData(liveId, data, heart)
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            Timber.e(e)
        }) {
            withContext(Dispatchers.IO) {
                database.liveChatDao().insertData(savedObj)
            }
        }
    }

    /**
     * 从数据库中获取聊天记录
     */
    fun getLiveChat() {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            Timber.e(e)
        }) {
            withContext(Dispatchers.IO) {
                database.liveChatDao().getData()
            }?.filter {
                it.roomId == liveData.value?.liveId
            }?.getOrNull(0)
                ?.let { _chatRecord.postValue(it) }
        }
    }

    /**
     * 清空数据库中聊天记录
     */
    fun clearChatData() {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            Timber.e(e)
        }) {
            withContext(Dispatchers.IO) {
                database.liveChatDao().clear()
            }
        }
    }

    private val _saveData = MutableLiveData<Boolean>()
    val saveData: LiveData<Boolean> get() = _saveData

    fun saveChatData() {
        if (_saveData.value != true) {
            _saveData.value = true
        }
    }

    fun reportStay(startTime: String, endTime: String) {
        val liveId = _liveData.value?.liveId ?: return
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            Timber.e(e)
        }) {
            repository.reportLiveTime(liveId.toInt(), startTime, endTime)
        }
    }

    private val _chatMsg = MutableLiveData<ApiResult<ChatMsgEntity>>()
    val chatMsg: LiveData<ApiResult<ChatMsgEntity>> get() = _chatMsg
    fun getMsg(liveId: Int,pageNo: Int,pageSize: Int){
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _chatMsg.value = ApiResult(e.message)
        }) {
            val result = repository.getMsg(liveId,pageNo,pageSize)
            _chatMsg.postValue(result)
        }
    }
    private val _saveMsgData = MutableLiveData<ApiResult<Any>>()
    val saveMsgData: LiveData<ApiResult<Any>> get() = _saveMsgData
    fun saveMsg(msgParam: MsgParam) {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _saveMsgData.postValue(ApiResult(e.message))
        }) {
            _saveMsgData.postValue(repository.saveMsg(msgParam))
        }
    }
}