package com.sharker.ui.user.activity

import android.text.SpannableString
import android.text.Spanned
import android.text.format.DateUtils
import android.text.style.AbsoluteSizeSpan
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import butterknife.BindView
import butterknife.OnClick
import com.common.FlowBus
import com.sharker.R
import com.sharker.app.Constant
import com.sharker.base.BaseActivity
import com.sharker.bean.user.Sign
import com.sharker.bean.user.SignData
import com.sharker.ui.user.adapter.SignAdapter
import com.sharker.util.ToastUtils
import com.sharker.widget.TopBar
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.*

class SignInActivity : BaseActivity(), SignInContract.View {
    @JvmField
    @BindView(R.id.top_bar)
    var topBar: TopBar? = null

    @JvmField
    @BindView(R.id.point)
    var point: TextView? = null

    @JvmField
    @BindView(R.id.day)
    var day: TextView? = null

    @JvmField
    @BindView(R.id.bn_sign)
    var bnSign: Button? = null

    @JvmField
    @BindView(R.id.rv)
    var rv: RecyclerView? = null
    private var presenter: SignInPresenter? = null
    private var adapter: SignAdapter? = null
    override fun layout(): Int {
        return R.layout.activity_sign_in
    }

    override fun init() {
        topBar!!.setTitle(getString(R.string.sign_in))
            .setNavigationOnClickListener {  onBackPressed() }
        val manager = LinearLayoutManager(this)
        manager.orientation = RecyclerView.HORIZONTAL
        rv!!.layoutManager = manager
        adapter = SignAdapter()
        rv!!.adapter = adapter
        presenter = SignInPresenter(this)
        presenter!!.getSign(this)
    }

    @OnClick(R.id.bn_sign)
    fun sign() {
        presenter!!.sign(this)
    }

    override fun getSuccess(data: SignData) {
        point!!.text = String.format(getString(R.string.my_point_is), data.userPoints)
        val string = SpannableString(data.signInDays.toString() + "天")
        string.setSpan(
            AbsoluteSizeSpan(38, true),
            0,
            string.length - 1,
            Spanned.SPAN_INCLUSIVE_EXCLUSIVE
        )
        string.setSpan(
            AbsoluteSizeSpan(13, true),
            string.length - 1,
            string.length,
            Spanned.SPAN_INCLUSIVE_EXCLUSIVE
        )
        day!!.text = string
        val pos = ParsePosition(0)
        val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA)
        val date = format.parse(data.lastSignInTime, pos)
        val signDay = data.consecutiveSignInDays
        if (date != null) {
            setData(date, signDay)
        }
    }

    private fun setData(time: Date, signDay: Int) {
        var date = time
        val mData: MutableList<Sign> = ArrayList(7)
        val isToday = DateUtils.isToday(date.time)
        if (isToday) {
            bnSign!!.isEnabled = false
            bnSign!!.text = getString(R.string.signed)
        } else {
            bnSign!!.isEnabled = true
            bnSign!!.text = getString(R.string.sign_in)
        }
        if (signDay % 7 == 0) { //如果没有连续签到，则以今天时间做基准
            date = Date()
        }
        for (i in 0..6) {
            val sign: Sign = if (signDay % 7 == 0) {
                Sign(false, getTime(date, i))
            } else {
                Sign(i + 1 - signDay <= 0, getTime(date, i + 1 - signDay))
            }
            mData.add(sign)
        }
        adapter!!.setNewData(mData)
    }

    //以date（上次签到日期--没有连续签到（0）则为今天）为基准第i天的差值amount
    private fun getTime(date: Date, amount: Int): Date {
        val calendar = Calendar.getInstance()
        calendar.time = date
        calendar.add(Calendar.DATE, amount)
        return calendar.time
    }

    override fun getFailure(code: Int, msg: String) {
        ToastUtils.show(this, msg)
        setData(Date(), 0)
    }

    override fun signSuccess() {
        ToastUtils.show(this, "今天签到成功")
        bnSign!!.isEnabled = false
        bnSign!!.text = getString(R.string.signed)
        presenter!!.getSign(this)
        FlowBus.with<String>(Constant.KEY_LOG).post(lifecycleScope, Constant.PERSONAL_UPDATE)
    }

    override fun signFail() {
        ToastUtils.show(this, "签到操作失败")
    }

    override fun onDestroy() {
        presenter!!.detach()
        super.onDestroy()
    }
}