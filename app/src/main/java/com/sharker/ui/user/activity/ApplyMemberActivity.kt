package com.sharker.ui.user.activity

import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import butterknife.BindView
import com.chad.library.adapter.base.BaseQuickAdapter
import com.sharker.R
import com.sharker.app.Constant
import com.sharker.base.BaseActivity
import com.sharker.bean.UserData
import com.sharker.bean.user.MemberData
import com.sharker.databinding.ActivityApplyMemberBinding
import com.sharker.http.HttpApi
import com.sharker.ui.main.H5Activity.Companion.launch
import com.sharker.ui.user.adapter.MemberAdapter
import com.sharker.util.DensityUtils
import com.sharker.util.ToastUtils
import com.sharker.util.immersive
import com.sharker.widget.TopBar

class ApplyMemberActivity : AppCompatActivity(), UserDataContract.View,
    BaseQuickAdapter.OnItemClickListener {
    private val binding by lazy { ActivityApplyMemberBinding.inflate(layoutInflater) }

    private var adapter: MemberAdapter? = null
    private var presenter: UserDataPresenter? = null
    private var userInfo: UserData? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        immersive(darkMode = true)
        binding.topBar.setTitle(getString(R.string.apply_member))
            .setNavigationOnClickListener {   onBackPressed() }
        val data: MutableList<MemberData> = ArrayList()
        data.add(
            MemberData(
                R.mipmap.icon_super_background,
                "创新实效", "科学运营", "大年卡", Constant.SUPER_PRICE
            )
        )
        //        data.add(new MemberData(R.mipmap.icon_normal_background,
//                "专业知识库 ", "一流美容师", "技能学院", Constant.SKILL_PRICE));
        adapter = MemberAdapter(data)
        val bot = TextView(this)
        bot.text = "一经购买，暂不支持退款"
        bot.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            DensityUtils.dp2px(this, 40f)
        )
        bot.gravity = Gravity.CENTER
        bot.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
        bot.setTextColor(ContextCompat.getColor(this, R.color.color909090))
        adapter!!.setFooterView(bot)
        adapter!!.onItemClickListener = this
        binding.rv.layoutManager = LinearLayoutManager(this)
        binding.rv.adapter = adapter
        presenter = UserDataPresenter(this)
    }

    override fun onResume() {
        super.onResume()
        presenter!!.getUserData(this)
    }

    override fun getUserDataSuccess(info: UserData) {
        val data = adapter!!.data
        userInfo = info
        try {
            if (userInfo!!.vipInfo!!.sVip) {
                adapter!!.setShowDescription(info.isNewUser)
                data[0].endTime = userInfo!!.vipInfo!!.sVipEndTime
            }
            //            if (userInfo.getVipInfo().getSkillVip()) {
//                data.get(1).setEndTime(userInfo.getVipInfo().getSkillVipEndTime());
//            }
            adapter!!.notifyDataSetChanged()
        } catch (e: Exception) {
        }
    }

    override fun getUserDataFailure(msg: String) {
        ToastUtils.show(this, msg)
    }

    override fun onDestroy() {
        presenter!!.detach()
        super.onDestroy()
    }

    override fun onItemClick(adapter: BaseQuickAdapter<*, *>?, view: View, position: Int) {
        if (userInfo != null && !userInfo!!.isNewUser && userInfo!!.vipInfo != null && userInfo!!.vipInfo!!.sVip) {
            ToastUtils.show(this, "您已经是大年卡会员")
            return
        }
        when (position) {
            0 -> launch(this, HttpApi.SUPER_GUIDE)
//            1 -> if (userInfo != null && (userInfo!!.vipInfo == null || !userInfo!!.vipInfo!!.skillVip)) {
//                launch(this, HttpApi.SKILL_GUIDE)
//            }
        }
    }
}