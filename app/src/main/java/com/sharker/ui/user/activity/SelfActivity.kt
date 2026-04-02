package com.sharker.ui.user.activity

import android.content.Intent
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.common.FlowBus
import com.sharker.app.Constant
import com.sharker.base.BaseKActivity
import com.sharker.bean.user.SelfInfo
import com.sharker.databinding.ActivitySelfBinding
import com.sharker.ui.main.H5Activity
import com.sharker.ui.user.adapter.SelfAdapter
import com.sharker.ui.user.utils.ReadStateManager
import com.sharker.util.TimeUtil
import com.sharker.util.immersive
import com.sharker.viewmodel.MyNoteViewModel
import com.sharker.viewmodel.SelfModel
import org.koin.androidx.viewmodel.ext.android.viewModel


class SelfActivity : BaseKActivity() {
    private val binding by lazy { ActivitySelfBinding.inflate(layoutInflater) }
    private val viewModel by viewModel<SelfModel>()
    private var mAdapter: SelfAdapter? = null
    private var noDataView: View? = null


    override fun getLayoutId(): View {
        return binding.root
    }

    override fun initView() {
        immersive(darkMode = true)
        binding.topBar.setNavigationOnClickListener { onBackPressed() }
        viewModel.getMenuList()


        binding.rvSelf?.let { recyclerView ->
            val adapter = SelfAdapter()
            mAdapter = adapter
            //
            recyclerView.layoutManager = GridLayoutManager(this, 4)
            recyclerView.adapter = adapter
        }
        mAdapter?.setOnItemSingleClickListener { it, img ->
            //枚举值
            //0 不跳转
            //1 录播课程
            //2 H5页面
            //3 普通直播专栏
            //4 专题直播专栏
            // FlowBus.with<String>(Constant.KEY_LOG).post(lifecycleScope, Constant.PERSONAL_BADGE)
            if (img.visibility == View.VISIBLE) {
                ReadStateManager(this).setReadTime(it.title, TimeUtil.getLongDate(it?.badgeTime))
                img.visibility = View.GONE
            }
            if (it.redirect.redirectType == 2) {
                H5Activity.launch(this, it.redirect.redirectId)
            } else if (it.redirect.redirectType == 5) {
                if (it.redirect.redirectId == "PARKING_CODE") {//停车码
                    navigationAddAddressActivity()
                } else if (it.redirect.redirectId == "TEACH_VIDEO") { //视频教学
                    startActivity(Intent(this@SelfActivity, TeachActivity::class.java))
                }

            }

        }
        noDataView = layoutInflater.inflate(
            com.sharker.R.layout.layout_no_data1, binding.rvSelf?.parent as ViewGroup, false
        )
        viewModel.menuResult.observe(this) {

            if (it.result?.menuList != null) {
                mAdapter?.setNewData(it.result.menuList)
            } else {
                mAdapter?.emptyView = noDataView
            }

        }
    }

    private fun navigationAddAddressActivity() {
        val intent = Intent(this, ParkActivity1::class.java)
        intent.putExtra("type", "1")
        startActivity(intent)
    }

}