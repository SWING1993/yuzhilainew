package com.sharker.ui.live.action

import android.content.Context
import android.os.Bundle
import android.text.InputType
import android.text.TextUtils
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.sdk.android.push.noonesdk.PushServiceFactory
import com.chad.library.adapter.base.BaseQuickAdapter
import com.common.anko.TextWatcher
import com.common.anko.onTextChange
import com.common.property.Property.viewBinding
import com.scwang.smart.refresh.layout.api.RefreshLayout
import com.scwang.smart.refresh.layout.listener.OnLoadMoreListener
import com.scwang.smart.refresh.layout.listener.OnRefreshListener
import com.sharker.R
import com.sharker.adapter.STATE_EMPTY
import com.sharker.app.Constant
import com.sharker.bean.LoginParam
import com.sharker.bean.MsgParam
import com.sharker.bean.lecture.LectureEntity
import com.sharker.bean.live.ChatEntity
import com.sharker.databinding.FragmentInteractItemBinding
import com.sharker.ui.live.adapter.ChatMsgAdapter
import com.sharker.ui.live.widght.TCFrequeControl
import com.sharker.util.IMUtil
import com.sharker.util.ToastUtils
import com.sharker.util.ViewUtil
import com.sharker.viewmodel.LiveBrowseViewModel
import com.tencent.imsdk.v2.V2TIMMessage
import com.tencent.imsdk.v2.V2TIMSendCallback
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import java.util.*

/**
 * A simple [Fragment] subclass.
 */
class InteractItemFragment : Fragment(R.layout.fragment_interact_item), OnRefreshListener,
    OnLoadMoreListener {
    private var page = 1
    private var pageSize = 20
    private val binding by viewBinding(FragmentInteractItemBinding::bind)
    private var mChatMsgListAdapter: ChatMsgAdapter? = null
    private var roomId: String? = null
    private var assistId: String? = null
    private var anonymousComment:Boolean =false
    private var heartCount = 0
    private var mLikeFrequeControl: TCFrequeControl? = null
    private val viewModel by sharedViewModel<LiveBrowseViewModel>()
    private var empty: View? = null
    var chatEntity: ArrayList<ChatEntity> = arrayListOf()
    private val messageListener = object : IMUtil.OnMsgCallback() {

        override fun onMsgReceive(senderId: String?, senderName: String?, message: String?) {
            if (senderId.isNullOrEmpty() || senderName.isNullOrEmpty() || message.isNullOrEmpty()) {
                return
            }
            handleMessage(senderId, senderName, message)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.tvPraise.setOnClickListener { praise() }
        binding.sure.setOnClickListener { send() }
        viewModel.liveData.observe(viewLifecycleOwner) {
            anonymousComment =it.anonymousComment
            roomId = it.liveId
            assistId = it.assistantUserId
            if (it.liveStatus == 4) {
                setChatMessage()
                binding.clPlayback.visibility = View.GONE
                binding.clLive.visibility = View.VISIBLE
            } else {

//                roomId?.let {
//                    viewModel.getMsg(it.toInt(), 1, 2)
//                }
                binding.clPlayback.visibility = View.VISIBLE
                binding.clLive.visibility = View.GONE
                setChatMessage1()
            }

        }


        viewModel.chatMsg.observe(viewLifecycleOwner) {
    //        var chatEntity: ArrayList<ChatEntity> = arrayListOf()
            if (binding?.swipe?.isLoading == true) {
                binding?.swipe?.finishLoadMore()
            }
            if (binding?.swipe?.isRefreshing == true) {
                binding?.swipe?.finishRefresh()
            }
            val root = binding.llShowEmpty.parent as ViewGroup
            it.result?.records?.forEach {  records->
                var entity = ChatEntity(records.userNickname, records.msg, Constant.IM_TEXT_TYPE)
                chatEntity.add(entity)
            }

            if (chatEntity.isNullOrEmpty()) {
                binding.llShowEmpty.visibility = View.VISIBLE
                binding.rvPlayback.visibility = View.GONE
                if (empty == null) {
                    empty = layoutInflater.inflate(R.layout.layout_no_data1, root, false)
                    empty!!.findViewById<TextView>(R.id.text).text =
                        getString(R.string.no_information)
                }
                ViewUtil.show(empty, root)
            } else {
                binding.llShowEmpty.visibility = View.GONE
                binding.rvPlayback.visibility = View.VISIBLE
                ViewUtil.hide(root, empty)
//                it.result?.records?.forEach {
//                    var entity = ChatEntity(it.userNickname, it.msg, Constant.IM_TEXT_TYPE)
//                    chatEntity.add(entity)
//                }
                mChatMsgListAdapter?.setNewData(chatEntity)
//                if (page == 1) {
//             //       mChatMsgListAdapter!!.setNewData(chatEntity)
//                    mChatMsgListAdapter?.addData(chatEntity)
//                    binding?.swipe?.finishRefresh()
//                } else {
//                    mChatMsgListAdapter?.addData(chatEntity)
//                    binding?.swipe?.finishLoadMore()
//                }
            }

        }
        viewModel.mMessageLivaData.observe(viewLifecycleOwner) { sendMessage(it) }
        viewModel.chatRecord.observe(viewLifecycleOwner) {
            if (it?.roomId != roomId) {
                viewModel.clearChatData()
            } else {
                mChatMsgListAdapter!!.addData(it.chat)
                heartCount = it.heart
                binding.tvPraise.text = heartCount.toString()
            }
        }
        viewModel.mIMInitLivaData.observe(viewLifecycleOwner) {
            when (it) {
                Constant.IM_LOGIN_EXCEPTION -> {
                    val entity =
                        ChatEntity(null, "用户信息获取失败，请稍后重试", Constant.IM_LOGIN_EXCEPTION)
                    mChatMsgListAdapter!!.setNewData(arrayListOf(entity))
                }

                Constant.IM_INIT_EXCEPTION -> {
                    val entity =
                        ChatEntity(null, "加入互动失败，点击重试", Constant.IM_INIT_EXCEPTION)
                    mChatMsgListAdapter!!.setNewData(arrayListOf(entity))
                }

                Constant.IM_TIP -> {
                    val entity = ChatEntity("提示", "欢迎进入直播间", Constant.IM_TIP)
                    mChatMsgListAdapter!!.setNewData(arrayListOf(entity))
                    viewModel.getLiveChat()
                }
            }
        }
        viewModel.saveData.observe(viewLifecycleOwner) {
            if (it) {
                saveChatData()
            }
        }
        IMUtil.addMessageCallback(messageListener)
        initEdit()
        sendPeriodTask()
    }

    private fun sendPeriodTask() {
        val random = Random()
        lifecycleScope.launch {
            while (true) {
                val randomValue = random.nextInt(10) + 1
                heartCount += randomValue
                binding.tvPraise.text = heartCount.toString()
                delay(10000)
            }
        }
    }

    private fun setChatMessage() {
        mChatMsgListAdapter = ChatMsgAdapter()
        binding.rv.layoutManager = LinearLayoutManager(context)
        mChatMsgListAdapter!!.bindToRecyclerView(binding.rv)
        mChatMsgListAdapter?.setAnonymousComment(anonymousComment)
        mChatMsgListAdapter!!.onItemClickListener =
            BaseQuickAdapter.OnItemClickListener { _, _, position: Int ->
                val entity = mChatMsgListAdapter!!.getItem(position)
                if (entity != null && (entity.type == Constant.IM_INIT_EXCEPTION || entity.type == Constant.IM_LOGIN_EXCEPTION)) {
                    viewModel.joinIMGroup()
                }
            }
    }

    private fun setChatMessage1() {
        binding?.swipe?.apply {
            setEnableRefresh(true)
            setEnableLoadMore(true)
            setOnRefreshListener(this@InteractItemFragment)
            setOnLoadMoreListener(this@InteractItemFragment)
            autoRefresh()
        }
        mChatMsgListAdapter = ChatMsgAdapter()
        binding.rvPlayback.layoutManager = LinearLayoutManager(context)
        mChatMsgListAdapter!!.bindToRecyclerView(binding.rvPlayback)
        mChatMsgListAdapter?.setAnonymousComment(anonymousComment)
        mChatMsgListAdapter!!.onItemClickListener =
            BaseQuickAdapter.OnItemClickListener { _, _, position: Int ->
                val entity = mChatMsgListAdapter!!.getItem(position)
                if (entity != null && (entity.type == Constant.IM_INIT_EXCEPTION || entity.type == Constant.IM_LOGIN_EXCEPTION)) {
                    viewModel.joinIMGroup()
                }
            }
    }

    private fun saveChatData() {
        if (mChatMsgListAdapter == null) {
            return
        }
        val entities = mChatMsgListAdapter!!.data
        if (entities.size > 0) {
            entities.removeAt(0)
        }
        viewModel.saveLiveChat(entities, heartCount)
    }

    private fun initEdit() {
        if (TextUtils.equals(viewModel.userInfo?.userId, assistId)) {
            binding.et.inputType = InputType.TYPE_TEXT_FLAG_MULTI_LINE
            binding.et.maxLines = 4
            binding.et.isSingleLine = false
        } else {
            binding.et.inputType = InputType.TYPE_CLASS_TEXT
            binding.et.maxLines = 1
            binding.et.isSingleLine = true
        }
        binding.et.requestFocus()
        val imm = context?.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        binding.et.setOnEditorActionListener { _, actionId: Int, _ ->
            when (actionId) {
                KeyEvent.KEYCODE_ENDCALL, KeyEvent.KEYCODE_ENTER -> {
                    if (binding.et.text.isNotEmpty()) {
                        imm?.hideSoftInputFromWindow(binding.et.windowToken, 0)
                    } else {
                        ToastUtils.show(context, "输入内容不能为空！")
                    }
                    return@setOnEditorActionListener true
                }

                KeyEvent.KEYCODE_BACK -> {
                    imm?.hideSoftInputFromWindow(binding.et.windowToken, 0)
                    return@setOnEditorActionListener false
                }

                else -> return@setOnEditorActionListener false
            }
        }
        binding.et.onTextChange = TextWatcher(afterTextChanged = {
            if (binding.et.text.toString().trim { it <= ' ' }.isNotEmpty()) {
                binding.sure.visibility = View.VISIBLE
                binding.tvPraise.visibility = View.GONE
            } else {
                binding.sure.visibility = View.GONE
                binding.tvPraise.visibility = View.VISIBLE
            }
        })
    }

    /**
     * 处理消息和弹幕 role 0:普通观众，1：自己，2：助理
     *
     * @param sendUserName 消息发送者名字
     * @param message      消息
     */
    private fun handleMessage(sendUserId: String, sendUserName: String, message: String) {
        val entity = ChatEntity(sendUserName, message, Constant.IM_TIP)
        when {
            TextUtils.equals(assistId, sendUserId) -> {
                entity.type = Constant.IM_TIP
                viewModel.receivedLiveMessageDanmu(message, 2)
            }

            TextUtils.equals(viewModel.userInfo?.userId, sendUserId) -> {
                entity.type = Constant.IM_TEXT_TYPE
                viewModel.receivedLiveMessageDanmu(message, 1)
            }

            else -> {
                entity.type = Constant.IM_TEXT_TYPE
                viewModel.receivedLiveMessageDanmu(message, 0)
            }
        }
        mChatMsgListAdapter!!.addData(entity)
    }

    private fun send() {
        viewModel.sendMessage(binding.et.text.toString().trim { it <= ' ' })
    }

    private fun praise(value: Int = 1) {
        repeat(value) {
            binding.heartLayout.addFavor()
        }
        //点赞发送请求限制
        if (mLikeFrequeControl == null) {
            mLikeFrequeControl = TCFrequeControl()
            mLikeFrequeControl!!.init(1, 1)
        }
        if (mLikeFrequeControl!!.canTrigger()) {
            heartCount += value
            binding.tvPraise.text = heartCount.toString()
        }
    }

//    override fun onPause() {
//        super.onPause()
//        saveChatData()
//    }

    override fun onDestroyView() {
        IMUtil.removeMessageCallback(messageListener)
        super.onDestroyView()
    }

    private fun sendMessage(message: String) {
        if (TextUtils.isEmpty(message)) {
            ToastUtils.show(context, "请发送合适的内容")
            return
        }
        IMUtil.sendTextMessage(message,
            viewModel.userInfo?.userNickname,
            object : V2TIMSendCallback<V2TIMMessage> {
                override fun onError(code: Int, desc: String) {
//                    ToastUtils.show(context, desc)
                }

                override fun onSuccess(p0: V2TIMMessage?) {
                    handleMessage(
                        viewModel.userInfo!!.userId, viewModel.userInfo!!.userNickname, message
                    )
                }

                override fun onProgress(p0: Int) = Unit
            })
        val imm = context?.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.hideSoftInputFromWindow(binding.et.windowToken, 0)
        binding.et.setText("")
        val uniqueId = UUID.randomUUID().toString();
        val msgParam = MsgParam(
            liveId = roomId?.toInt() ?: 0,
            msg = message,
            msgId = uniqueId,
            userNickname = viewModel.userInfo?.userNickname ?: "",

            )
        viewModel.saveMsg(msgParam)
    }

    override fun onRefresh(refreshLayout: RefreshLayout) {
        chatEntity.clear()
        page =1
        roomId?.let {
            viewModel.getMsg(it.toInt(), page, pageSize)
        }
    }

    override fun onLoadMore(refreshLayout: RefreshLayout) {
        page ++
        roomId?.let {
            viewModel.getMsg(it.toInt(), page, pageSize)
        }
    }
}