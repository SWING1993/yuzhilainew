package com.sharker.ui.main

import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.common.FlowBus
import com.google.android.material.bottomnavigation.BottomNavigationItemView
import com.google.android.material.bottomnavigation.BottomNavigationMenuView
import com.microquation.linkedme.android.LinkedME
import com.sharker.R
import com.sharker.app.Constant
import com.sharker.app.PersistentStorage
import com.sharker.app.PersistentStorage.userInfo
import com.sharker.base.AudioBarActivity
import com.sharker.bean.other.AppUpdate
import com.sharker.databinding.ActivityMainBinding
import com.sharker.ui.CourseFragment
import com.sharker.ui.LoginInActivity
import com.sharker.ui.shop.fragment.BooksFragment
import com.sharker.ui.user.fragment.UserFragment
import com.sharker.util.IMUtil
import com.sharker.util.ToastUtils
import com.sharker.util.immersive
import com.sharker.viewmodel.ActionViewModel
import com.sharker.viewmodel.MainViewModel
import com.sharker.viewmodel.MediaItemViewModel
import com.sharker.viewmodel.RecommendViewModel
import com.sharker.viewmodel.SelfModel
import com.sharker.voice.notInPlayState
import com.taobao.sophix.SophixManager
import com.tencent.imsdk.v2.V2TIMCallback
import org.koin.android.ext.android.get
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf
import splitties.dimensions.dp
import splitties.resources.color
import splitties.views.dsl.core.frameLayout
import splitties.views.dsl.core.lParams
import splitties.views.dsl.core.startMargin
import splitties.views.gravityCenter


/**
 * Created by Wanghg
 * on 2019/6/13
 */
class MainActivity : AudioBarActivity() {
    private val binding by lazy { ActivityMainBinding.inflate(layoutInflater) }
    private val homeViewModel by viewModel<RecommendViewModel>()
    private val viewModel by viewModel<MainViewModel>()
    private val actionViewModel by viewModel<ActionViewModel>()
    private val selfViewModel by viewModel<SelfModel>()
    private val mediaViewModel by viewModel<MediaItemViewModel> { parametersOf(true) }
    private var exitTime: Long = 0
    private var updateTipDialog: UpdateDialogFragment? = null
    private var noticeDialog: ActionDialogFragment? = null
    private var mBadgeView: View? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        SophixManager.getInstance().queryAndLoadNewPatch()
        immersive(darkMode = true)
        observe()
        viewModel.getVersionData()
        actionViewModel.getNoticeData()
        if (intent.getStringExtra(Constant.KEY_LOG) == Constant.LOGIN) {
            viewModel.getUserData()
        }
        initViewPager()
        addBadge()
        homeViewModel.getHomeData(false)
//                reportFullyDrawn()
    }

    private fun addBadge() {
        //获取底部菜单view
        val menuView = binding.navigation.getChildAt(0) as BottomNavigationMenuView
        //获取第1个itemView
        val itemView = menuView.getChildAt(0) as BottomNavigationItemView
        //引入badgeView
        mBadgeView = menuView.frameLayout {
            layoutParams = lParams(dp(8), dp(8)) {
                gravity = gravityCenter
                startMargin = dp(12)
                bottomMargin = dp(12)
            }
            background = GradientDrawable().apply {
                setColor(color(R.color.main_color))
                cornerRadius = dp(4F)
            }
        }
        //把badgeView添加到itemView中
        itemView.addView(mBadgeView)
        mBadgeView?.isVisible = false
    }

    private fun observe() {
        viewModel.userObserver.observe(this) { result ->
            result.doOnSuccessWithValue {
                PersistentStorage.userInfo = it
            }
        }
        homeViewModel.data.observe(this) { result ->
            result.doOnSuccess { _, homeData ->
                val version = homeData?.courseBadgeVersion
                if (version.isNullOrBlank() || PersistentStorage.badgeVersion == version) {
                    mBadgeView?.isVisible = false
                } else {
                    mBadgeView?.isVisible = true
                    PersistentStorage.badgeVersion = version
                }
            }
        }
        actionViewModel.noticeObserver.observe(this) { result ->
            result.doOnSuccessWithValue {
                if (noticeDialog == null) {
                    noticeDialog = get()
                }
                if (updateTipDialog?.dialog?.isShowing != true) {
                    noticeDialog?.show(supportFragmentManager)
                }
            }
        }
        actionViewModel.liveState.observe(this) { result ->
            result.doOnSuccessWithValue {
                it.jump(this@MainActivity)
            }
        }
        viewModel.versionObserver.observe(this) { result ->
            result.doOnSuccessWithValue {
                if (!it.canUpdate()) {
//                    if (BuildConfig.VERSION_NAME=="4.11.0"&&PersistentStorage.showUpdateDesc) {
//                        get<NewDescDialogFragment>().show(supportFragmentManager)
//                        PersistentStorage.showUpdateDesc=false
//                    }
                } else {
                    if (updateTipDialog == null) {
                        val data = AppUpdate()
                        data.androidDownloadUrl = it.latestAndroidDownloadUrl
                        data.fileDomain = it.fileDomain
                        data.latestVersionId = it.latestVersionId
                        data.latestVersionDesc = it.latestVersionDesc
                        data.updateStrategy = it.updateStrategy
                        updateTipDialog = UpdateDialogFragment.getInstance(data)
                    }
                    if (noticeDialog?.dialog?.isShowing != true) {
                        noticeDialog?.dismiss()
                    }
                    updateTipDialog?.show(supportFragmentManager)
                }
            }
        }
        mediaViewModel.mediaPlayState.observe(this) { playbackState ->
            if (playbackState.notInPlayState) {
                hideAudioFragment()
            } else {
                showAudioFragment()
            }
        }
        FlowBus.with<String>(Constant.KEY_LOG).register(this) {
            if (it == Constant.PERSONAL_UPDATE) {
                viewModel.getUserData()
            }else if (it == Constant.PERSONAL_BADGE){
                selfViewModel.getMenuList()
            }
        }
        FlowBus.with<Int>(Constant.KEY_MSG).register(this) {
            binding.navigation.getOrCreateBadge(it).apply {
                this.backgroundColor = color(R.color.main_color)
            }
        }
    }

    private fun initViewPager() {
        binding.navigation.itemIconTintList = null
        binding.navigation.setOnItemSelectedListener { menuItem: MenuItem ->
            when (menuItem.itemId) {
                R.id.navigation_course -> {
                    binding.viewPager.setCurrentItem(1, false)
                }
                R.id.navigation_shop -> {
                    binding.viewPager.setCurrentItem(2, false)
                }
                R.id.navigation_mine -> {
                    binding.viewPager.setCurrentItem(3, false)
                }
                else -> {
                    binding.viewPager.setCurrentItem(0, false)
                    mBadgeView?.isVisible=false
                }
            }
            return@setOnItemSelectedListener true
        }

        binding.viewPager.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount(): Int = 4

            override fun createFragment(position: Int): Fragment {
                return when (position) {
                    1 -> get<CourseFragment>()
                    2 -> get<BooksFragment>()
                    3 -> get<UserFragment>()
                    else -> get<MainFragment>()
                }
            }
        }
        binding.viewPager.isUserInputEnabled = false
        binding.navigation.selectedItemId = R.id.navigation_home
    }

    override fun onResume() {
        super.onResume()
        LinkedME.getInstance().setImmediate(true)
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        val login = intent?.getStringExtra(Constant.KEY_LOG)
        if (login == Constant.LOGOUT) {
            startActivity(Intent(this, LoginInActivity::class.java))
            finish()
        } else if (login == Constant.LOGIN) {
            viewModel.getUserData()
        }
    }

    override fun onBackPressed() {
        if (System.currentTimeMillis() - exitTime > 2000) {
            ToastUtils.show(this, "再按一次退出程序")
            exitTime = System.currentTimeMillis()
        } else {
//            App.getInstance().exitApp()
            finish()
        }
    }
}