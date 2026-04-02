package com.sharker.ui.live.adapter

import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.method.LinkMovementMethod
import android.text.style.ForegroundColorSpan
import android.text.style.UnderlineSpan
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.BaseViewHolder
import com.sharker.R
import com.sharker.app.Constant
import com.sharker.bean.live.ChatEntity
import com.sharker.ui.main.H5Activity
import com.sharker.util.CustomLinkify
import com.sharker.util.DensityUtils
import com.sharker.util.OnSpanClickListener
import com.sharker.util.ViewUtil.privacyStr
import org.koin.core.component.getScopeId
import java.util.*

class ChatMsgAdapter :
    BaseQuickAdapter<ChatEntity, BaseViewHolder>(R.layout.item_live_chat_message),
    OnSpanClickListener {
    var anonymousComment: Boolean? = null
    override fun convert(helper: BaseViewHolder, item: ChatEntity) {
        val tv = helper.getView<TextView>(R.id.send_content)
        if (item.type == Constant.IM_LOGIN_EXCEPTION || item.type == Constant.IM_INIT_EXCEPTION) {
            setInitException(tv, item)
        } else if (item.type == Constant.IM_TIP) {
            setInitTip(tv, item)
        } else {
            setRoutine(tv, item)
        }
    }

    private fun setInitException(tv: TextView, item: ChatEntity) {
        val content = SpannableStringBuilder(item.content)
        content.setSpan(UnderlineSpan(), 0, content.length, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
        tv.background = null
        tv.text = item.content
        tv.setTextColor(ContextCompat.getColor(mContext, R.color.main_color))
        tv.setPadding(0, 0, 0, 0)
    }

    private fun setInitTip(tv: TextView, item: ChatEntity) {
        println("gggggggggggg"+anonymousComment)
        var  username =""
        if (anonymousComment==true&&item.type!=Constant.IM_TIP){
            username =privacyStr(item.sendName)
        }else{
            username  =item.sendName?:""
        }
        val builder = SpannableStringBuilder(username + "\n" + item.content)
        builder.setSpan(
            ForegroundColorSpan(ContextCompat.getColor(mContext, R.color.main_color)),
            0,
            item.sendName?.length ?: 0,
            Spannable.SPAN_INCLUSIVE_EXCLUSIVE
        )
        builder.setSpan(
            ForegroundColorSpan(ContextCompat.getColor(mContext, R.color.mine_shaft)),
            item.sendName?.length ?: 0,
            builder.length,
            Spannable.SPAN_INCLUSIVE_EXCLUSIVE
        )
        tv.setBackgroundResource(R.drawable.bg_ff654f_f6f6f6)
        tv.movementMethod = LinkMovementMethod.getInstance()
        CustomLinkify.addLinks(
            builder,
            CustomLinkify.WEB_URLS,
            ContextCompat.getColor(mContext, R.color.main_color),
            ContextCompat.getColor(mContext, android.R.color.transparent),
            this
        )
        tv.text = builder
        tv.setPadding(
            DensityUtils.dp2px(mContext, 10f),
            DensityUtils.dp2px(mContext, 10f),
            DensityUtils.dp2px(mContext, 10f),
            DensityUtils.dp2px(mContext, 10f)
        )
    }

     fun setAnonymousComment(anonymousComment: Boolean) {
        this.anonymousComment =anonymousComment
    }

    private fun setRoutine(tv: TextView, item: ChatEntity) {
        println("ggggggggggggaaaaa"+privacyStr(item.sendName))
        var  username =""
        if (anonymousComment==true&&item.type!=Constant.IM_TIP){
            username =privacyStr(item.sendName)
        }else{
            username  =item.sendName?:""
        }
        val builder = SpannableStringBuilder(username + "：" + item.content)
        builder.setSpan(
            ForegroundColorSpan(ContextCompat.getColor(mContext, R.color.color909090)),
            0,
            item.sendName?.length ?: 0 + 1,
            Spannable.SPAN_INCLUSIVE_EXCLUSIVE
        )
        builder.setSpan(
            ForegroundColorSpan(ContextCompat.getColor(mContext, R.color.mine_shaft)),
            item.sendName?.length ?: 0 + 1,
            builder.length,
            Spannable.SPAN_INCLUSIVE_EXCLUSIVE
        )
        tv.movementMethod = null
        tv.background = null
        tv.text = builder
        tv.setTextColor(ContextCompat.getColor(mContext, R.color.roman))
        tv.setPadding(0, 0, 0, 0)
    }

    override fun addData(data: ChatEntity) {
        super.addData(data)
        recyclerView.post { recyclerView.smoothScrollToPosition(itemCount - 1) }
    }

    override fun addData(newData: Collection<ChatEntity>) {
        super.addData(newData)
        recyclerView.post { recyclerView.smoothScrollToPosition(itemCount - 1) }
    }

    override fun onSpanClick(text: String): Boolean {
        val schemeUrl = text.lowercase(Locale.getDefault())
        if (schemeUrl.startsWith("http") || schemeUrl.startsWith("https")) {
            H5Activity.launch(mContext, text)
            return true
        }
        return false
    }
}