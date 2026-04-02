package com.sharker.util

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.sharker.app.Constant
import com.sharker.bean.live.CommonJson
import com.sharker.bean.live.CustomMessage
import com.sharker.ui.live.widght.GenerateTestUserSig
import com.tencent.imsdk.BaseConstants
import com.tencent.imsdk.v2.*
import java.nio.charset.StandardCharsets

/**
 * @description:
 * @author: 79120
 * @date :   2021/2/24 11:05
 */
object IMUtil {
    const val GROUP_ID_AND_NAME = "YZL_LIVE_IM"

    @JvmStatic
    fun addIMCallback(listener: V2TIMSDKListener?) {
        V2TIMManager.getInstance().addIMSDKListener(listener)
    }

    /**
     * @param context  应用的上下文，一般为对应应用的ApplicationContext
     * @param sdkAppID 您在腾讯云注册应用时分配的sdkAppID
     * @param config  IMSDK 的相关配置项，一般使用默认即可，需特殊配置参考API文档
     */
    fun init(context: Context?, sdkAppID: Int, config: V2TIMSDKConfig?) {
        V2TIMManager.getInstance().initSDK(context, sdkAppID, config)
    }

    @JvmStatic
    fun defaultInit(context: Context?) {
        val config = V2TIMSDKConfig()
        config.logLevel = V2TIMSDKConfig.V2TIM_LOG_NONE
        init(context, Constant.SDKAPPID, config)
    }

    @JvmStatic
    fun updateUserInfo(nickname: String?) {
        val userInfo = V2TIMUserFullInfo()
        userInfo.setNickname(nickname)
        V2TIMManager.getInstance().setSelfInfo(userInfo, null)
    }

    @JvmStatic
    fun login(userId: String?, callback: V2TIMCallback?) {
        V2TIMManager.getInstance()
            .login(userId, GenerateTestUserSig.genTestUserSig(userId), callback)
    }

    @JvmStatic
    fun logout(callback: V2TIMCallback?) {
        V2TIMManager.getInstance().logout(callback)
    }

    fun createGroup(callback: V2TIMValueCallback<String>?) {
        V2TIMManager.getInstance().createGroup(
            "AVChatRoom",
            GROUP_ID_AND_NAME, GROUP_ID_AND_NAME, callback
        )
    }

    fun joinGroup(callback: V2TIMCallback?) {
        V2TIMManager.getInstance().joinGroup(GROUP_ID_AND_NAME, GROUP_ID_AND_NAME, callback)
    }

    /**
     * @param text     文本消息
     * @param priority V2TIMMessage.V2TIM_PRIORITY_HIGH：云端会优先传输，适用于在群里发送重要消息，比如主播发送的文本消息等。
     * V2TIMMessage.V2TIM_PRIORITY_NORMAL：云端按默认优先级传输，适用于在群里发送非重要消息，比如观众发送的弹幕消息等。
     */
    @JvmStatic
    fun sendTextMessage(
        text: String?,
        userName: String?,
        callback: V2TIMSendCallback<V2TIMMessage>?
    ) {
        if (text == null) {
            callback?.onError(BaseConstants.ERR_INVALID_PARAMETERS, "text is null")
            return
        }
        val txtMsg: CommonJson<CustomMessage> = CommonJson<CustomMessage>()
        txtMsg.cmd = "CustomTextMsg"
        val info = CustomMessage()
        info.userName = userName
        txtMsg.data = info
        val strCmdMsg: String =
            Gson().toJson(txtMsg, object : TypeToken<CommonJson<CustomMessage?>?>() {}.type)
        val message: V2TIMMessage = V2TIMManager.getMessageManager()
            .createCustomMessage(strCmdMsg.toByteArray(StandardCharsets.UTF_8))
        val textElem = V2TIMTextElem()
        textElem.text = text
        message.customElem?.appendElem(textElem)
        V2TIMManager.getMessageManager().sendMessage(
            message,
            null,
            GROUP_ID_AND_NAME,
            V2TIMMessage.V2TIM_PRIORITY_DEFAULT,
            false,
            null,
            callback
        )
    }

    @JvmStatic
    fun sendCustomMessage(
        data: ByteArray?,
        priority: Int,
        callback: V2TIMValueCallback<V2TIMMessage?>?
    ) {
        V2TIMManager.getInstance()
            .sendGroupCustomMessage(data, GROUP_ID_AND_NAME, priority, callback)
    }

    @JvmStatic
    fun addMessageCallback(callback: OnMsgCallback?) {
        V2TIMManager.getMessageManager().addAdvancedMsgListener(callback)
    }

    @JvmStatic
    fun removeMessageCallback(callback: OnMsgCallback?) {
        V2TIMManager.getMessageManager().addAdvancedMsgListener(callback)
    }

    @JvmStatic
    fun addSystemMessageCallback(callback: OnGroupListener?) {
        V2TIMManager.getInstance().addGroupListener(callback)
    }

    @JvmStatic
    fun removeSystemMessageCallback(callback: OnGroupListener?) {
        V2TIMManager.getInstance().removeGroupListener(callback)
    }

    @JvmStatic
    fun refreshOnlineCount(callback: (Int) -> Unit) {
        V2TIMManager.getGroupManager()
            .getGroupOnlineMemberCount(GROUP_ID_AND_NAME, object : V2TIMValueCallback<Int?> {
                override fun onError(code: Int, desc: String) {}

                override fun onSuccess(p0: Int?) {
                    callback.invoke(p0 ?: 0)
                }
            })
    }

    @JvmStatic
    fun checkLoginStatus(): Boolean {
        return V2TIMManager.getInstance().loginStatus == V2TIMManager.V2TIM_STATUS_LOGINED
    }

    abstract class OnGroupListener : V2TIMGroupListener() {
        override fun onMemberEnter(groupID: String, memberList: List<V2TIMGroupMemberInfo>) {
            onOnlineCountChanged(1)
        }

        override fun onMemberLeave(groupID: String, member: V2TIMGroupMemberInfo) {
            onOnlineCountChanged(-1)
        }

        override fun onReceiveRESTCustomData(groupID: String, customData: ByteArray) {
            val data = String(customData)
            if ("refresh_live_info" == data) onRefreshInformation()
        }

        abstract fun onRefreshInformation()
        abstract fun onOnlineCountChanged(value: Int)
    }

    abstract class OnMsgCallback : V2TIMAdvancedMsgListener() {

        override fun onRecvNewMessage(msg: V2TIMMessage?) {
            super.onRecvNewMessage(msg)
            val elem = msg?.customElem ?: return
            val item = elem.nextElem
            if (item is V2TIMTextElem) {
                onMsgReceive(msg.sender, msg.nickName, item.text)
            }
        }

        abstract fun onMsgReceive(senderId: String?, senderName: String?, message: String?)
    }
}