package com.sharker.ui.user.fragment

import android.content.Intent
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.text.SpannableString
import android.text.style.AbsoluteSizeSpan
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.View
import android.widget.ImageView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import com.alibaba.sdk.android.feedback.impl.FeedbackAPI
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.common.anko.gone
import com.common.anko.onClick
import com.common.anko.span_format
import com.common.anko.visible
import com.common.property.Property.viewBinding
import com.sharker.R
import com.sharker.app.PersistentStorage
import com.sharker.bean.UserData
import com.sharker.databinding.FragmentUserBinding
import com.sharker.dialog.MessageTipDialog
import com.sharker.http.HttpApi
import com.sharker.ui.MyLearnActivity
import com.sharker.ui.MyNoteActivity
import com.sharker.ui.entry.MyEntryActivity
import com.sharker.ui.entry.MySpellGroupActivity
import com.sharker.ui.group.activity.MyGroupActivity
import com.sharker.ui.lesson.activity.PlayHistoryActivity
import com.sharker.ui.main.H5Activity
import com.sharker.ui.shop.activity.ShoppingCartActivity
import com.sharker.ui.user.activity.*
import com.sharker.ui.user.utils.ReadStateManager
import com.sharker.util.AppUtil
import com.sharker.util.ContextExt.color
import com.sharker.util.TimeUtil
import com.sharker.util.ViewUtil.isFastClick
import com.sharker.viewmodel.MainViewModel
import com.sharker.viewmodel.SelfModel
import com.sharker.viewmodel.UserViewModel
import org.koin.android.ext.android.get
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit


/**
 * A simple [Fragment] subclass.
 */
class UserFragment : Fragment(R.layout.fragment_user) {
    private val binding by viewBinding(FragmentUserBinding::bind)
    private val viewModel by sharedViewModel<MainViewModel>()
    private val userViewModel by viewModel<UserViewModel>()
    private val selfViewModel by viewModel<SelfModel>()
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.tvInvite.text = getSpan("分享好友", "一起改变未来")
        binding.tvSearch.text = getSpan("客户查询", "精准导向客户")
        binding.tvData.text = getSpan("查看58大数据", "科学经营门店")
        binding.tvBack.text = getSpan("我的后台", "便捷查看数据")
        binding.tvNotify.onClick = {
            startActivity(Intent(context, MessageActivity::class.java))
        }
        binding.tvSet.onClick = {
            startActivity(Intent(context, SetupActivity::class.java))
        }
        binding.tvItem1.onClick = { startActivity(Intent(context, AccountActivity::class.java)) }
        binding.tvItem2.onClick = { startActivity(Intent(context, MyLearnActivity::class.java)) }
        arrayOf(binding.tvSign, binding.tvItem4).onClick = {
            startActivity(Intent(context, SignInActivity::class.java))
        }
        arrayOf(binding.ivAvatar, binding.tvName).onClick = {
            startActivity(Intent(context, PersonalInfoActivity::class.java))
        }
        binding.tvItem3.onClick = {
            startActivity(Intent(context, PurchaseRecordActivity::class.java))
        }
        binding.ivCard.onClick = {
            startActivity(Intent(context, ApplyMemberActivity::class.java))
        }
        binding.tvInvite.onClick = {
            startActivity(Intent(context, InviteActivity::class.java))
        }
        binding.tvSearch.onClick = {
            startActivity(Intent(context, CustomerSearchActivity::class.java))
        }
        binding.tvData.onClick = {
            startActivity(Intent(context, DataLoginActivity::class.java))
        }
        binding.tvBack.onClick = {
            if (PersistentStorage.userInfo?.agentUser == true) {
                startActivity(Intent(context, PersonalBackActivity::class.java))
            } else {
                when (userViewModel.applyState.value?.result?.agentStatus) {
                    -2 -> H5Activity.launch(context, HttpApi.AGENT_AGREEMENT)
                    null -> userViewModel.getApplyState()
                    else -> ApplyForAgentReslutActivity.launch(context, 1)
                }
            }
        }
        binding.tvOrder.onClick = {
            startActivity(Intent(context, MyOrderActivity::class.java))
        }
        binding.tvCollect.onClick = {
            startActivity(Intent(context, MyCollectActivity::class.java))
        }
        binding.tvGroup.onClick = {
            startActivity(Intent(context, MyGroupActivity::class.java))
        }
        binding.tvCart.onClick = {
            startActivity(Intent(context, ShoppingCartActivity::class.java))
        }
        binding.tvRecord.onClick = {
            startActivity(Intent(context, PlayHistoryActivity::class.java))
        }
        binding.tvResult.onClick = {
            startActivity(Intent(context, TestHistoryActivity::class.java))
        }
        binding.tvAssemble.onClick = {
            //  startActivity(Intent(context, AssembleActivity::class.java))
            startActivity(Intent(context, MySpellGroupActivity::class.java))
        }
        binding.tvNote.onClick = {
            startActivity(Intent(context, MyNoteActivity::class.java))
        }
        binding.tvOnline.onClick = {
//            ReadStateManager(
//                activity
//            ).removeFavorite(activity)
            startActivity(Intent(context, OnlineCounselActivity::class.java))
        }
        //我的报名
        binding.tvEnroll.onClick = {
            if (!isFastClick()) {
                startActivity(Intent(context, MyEntryActivity::class.java))
            }
        }
        binding.tvSelf.onClick = {
              startActivity(Intent(context, SelfActivity::class.java))
          //  startActivity(Intent(context, TeachActivity::class.java))
        }
        binding.tvPhone.onClick = {
            val dialog = get<MessageTipDialog>()
            dialog.setTitleText(getString(R.string.customer_number))
            dialog.setContentText("是否要拨打此电话？")
            dialog.setOnDialogButtonClickListener {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:19906633780"))
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
            }
            dialog.show(childFragmentManager, "call")
        }
        binding.tvFeedback.onClick = {
            val userInfo = PersistentStorage.userInfo
            FeedbackAPI.setUserNick(userInfo?.userNickname)
            FeedbackAPI.setDefaultUserContactInfo(userInfo?.userTel)
            FeedbackAPI.openFeedbackActivity()
        }

        viewModel.userObserver.observe(viewLifecycleOwner) { result ->
            result.doOnSuccessWithValue { setData(it) }
            result.doOnFailure { _, _ ->
                binding.tvName.text = "未登录"
                binding.tvDesc.text = ""
                binding.ivAvatar.setImageResource(R.drawable.ic_default_avatar)
                binding.tvItem1.text = null
                binding.tvItem2.text = null
                binding.tvItem3.text = null
                binding.tvItem4.text = null
            }
        }

        userViewModel.applyState.observe(viewLifecycleOwner) { result ->
            result.doOnSuccessWithValue { data ->
                if (data.agentStatus == -2) {
                    H5Activity.launch(context, HttpApi.AGENT_AGREEMENT)
                } else {
                    ApplyForAgentReslutActivity.launch(context, 1)
                }
            }
        }

        viewModel.userObserver.value ?: PersistentStorage.userInfo?.let { setData(it) }
        selfViewModel.getMenuList()
        selfViewModel.menuResult.observe(this) {
            if (it.result?.menuList != null) {
                var booleanList: MutableList<Boolean> = mutableListOf()
                it.result?.menuList.forEach { item ->
                    val isIdConsistent =
                        item?.badgeTime != null && TimeUtil.getLongDate(item?.badgeTime) > ReadStateManager(
                            activity
                        ).getReadTime(item.title)
                    if (isIdConsistent) {
                        booleanList.add(isIdConsistent)
                    }
                }

                if (booleanList.size == 0) {
                    binding.dotImageView.visibility = View.GONE
                } else {
                    binding.dotImageView.visibility = View.VISIBLE
                }

            }

        }
    }

    override fun onResume() {
        super.onResume()
        selfViewModel.getMenuList()
    }

    private fun getSpan(title: String, subtitle: String): SpannableString {
        val spannable = SpannableString(String.format("%s\n%s", title, subtitle))
        val titleSize = AbsoluteSizeSpan(14, true)
        val subtitleSize = AbsoluteSizeSpan(12, true)
        val titleColor = ForegroundColorSpan(requireContext().color(R.color.mine_shaft))
        val subtitleColor = ForegroundColorSpan(requireContext().color(R.color.color909090))
        val boldSpan = StyleSpan(Typeface.BOLD)
        spannable.setSpan(titleSize, 0, title.length, span_format)
        spannable.setSpan(subtitleSize, title.length, spannable.length, span_format)
        spannable.setSpan(titleColor, 0, title.length, span_format)
        spannable.setSpan(subtitleColor, title.length, spannable.length, span_format)
        spannable.setSpan(boldSpan, 0, title.length, span_format)
        return spannable
    }

    private fun getItemSpan(value1: String, value2: String, value3: String): SpannableString {
        val spannable = SpannableString("${value1}${value2}\n${value3}")
        val value1Size = AbsoluteSizeSpan(16, true)
        val value2Size = AbsoluteSizeSpan(10, true)
        val value3Size = AbsoluteSizeSpan(12, true)
        val value1Color = ForegroundColorSpan(requireContext().color(R.color.mine_shaft))
        val otherColor = ForegroundColorSpan(requireContext().color(R.color.color666666))
        val boldSpan = StyleSpan(Typeface.BOLD)
        val firstIndex = value1.length
        val secondIndex = firstIndex + value2.length
        spannable.setSpan(value1Size, 0, firstIndex, span_format)
        spannable.setSpan(value2Size, firstIndex, secondIndex, span_format)
        spannable.setSpan(value3Size, secondIndex, spannable.length, span_format)
        spannable.setSpan(value1Color, 0, firstIndex, span_format)
        spannable.setSpan(otherColor, firstIndex, spannable.length, span_format)
        spannable.setSpan(boldSpan, 0, firstIndex, span_format)
        return spannable
    }

    private fun setData(userData: UserData) {
        binding.tvName.text = userData.userNickname
        binding.tvDesc.text = if (userData.vipInfo?.sVip == true) {
            if (userData.isNewUser) {
                getString(R.string.new_user)
            } else {
                getString(R.string.big_card)
            }
        } else if (userData.vipInfo?.skillVip == true) {
            getString(R.string.skill_card)
        } else {
            getString(R.string.normal_user)
        }
        Glide.with(this).load(AppUtil.unitUrl(userData.userAvatar))
            .placeholder(R.drawable.ic_default_avatar).error(R.mipmap.icon_default_avatar)
            .transform(CircleCrop()).into(binding.ivAvatar)
        if (userData.userBalance == 0) {
            binding.tvItem1.visibility = gone
        } else {
            binding.tvItem1.visibility = visible
            binding.tvItem1.text =
                getItemSpan("${userData.userBalance / 100}", "知识币", "余额 . 充值")
        }
        binding.tvItem2.text = getItemSpan("${userData.learnSeconds / 3600}", "小时", "累计学习")
        binding.tvItem3.text = getItemSpan("${userData.albumHoldNum}", "", "已购课程")
        binding.tvItem4.text = getItemSpan("${userData.userPoints}", "", "我的积分")
        binding.tvOpen.visibility = if (userData.vipInfo?.sVip == true) gone else visible
        binding.tvCardDesc.text = if (userData.vipInfo?.sVip == true) {
            "有效期至${userData.vipInfo!!.sVipEndTime}"
        } else if (userData.vipInfo?.sVipEndTime.isNullOrEmpty()) {
            getString(R.string.open_learn_year)
        } else {
            val sdf = SimpleDateFormat(TimeUtil.FORMAT_ONE, Locale.getDefault())
            try {
                val targetDate = sdf.parse(userData.vipInfo!!.sVipEndTime!!)
                val millionSeconds =
                    Calendar.getInstance().timeInMillis - requireNotNull(targetDate).time
                val time = TimeUnit.MILLISECONDS.toDays(millionSeconds).toString()
                "已过期${time}天"
            } catch (e: Exception) {
                ""
            }
        }
    }
}