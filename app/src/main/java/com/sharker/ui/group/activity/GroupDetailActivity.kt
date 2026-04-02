package com.sharker.ui.group.activity

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.common.FlowBus
import com.common.anko.*
import com.sharker.R
import com.sharker.app.Constant
import com.sharker.bean.GroupModifiedState
import com.sharker.databinding.ActivityGroupDetailBinding
import com.sharker.dialog.BottomListDialog
import com.sharker.ui.group.fragment.GroupInfoFragment
import com.sharker.ui.group.fragment.GroupManageFragment
import com.sharker.util.ContextExt.color
import com.sharker.util.ViewPager2Helper.bind
import com.sharker.util.immersive
import com.sharker.view.ScaleTransitionPagerTitleView
import com.sharker.viewmodel.GroupDetailViewModel
import net.lucode.hackware.magicindicator.buildins.commonnavigator.CommonNavigator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.CommonNavigatorAdapter
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerIndicator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerTitleView
import net.lucode.hackware.magicindicator.buildins.commonnavigator.indicators.LinePagerIndicator
import org.koin.android.ext.android.get
import org.koin.androidx.viewmodel.ext.android.viewModel
import splitties.toast.UnreliableToastApi
import splitties.toast.toast

class GroupDetailActivity : AppCompatActivity() {
    private val binding by lazy { ActivityGroupDetailBinding.inflate(layoutInflater) }
    private val viewModel by viewModel<GroupDetailViewModel>()

    @Suppress("DEPRECATION")
    @OptIn(UnreliableToastApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        immersive(darkMode = true)
        binding.toolBar.setNavigationOnClickListener { onBackPressed() }
        initViewPager()

        val groupId = intent.getIntExtra("groupId", -1)

        viewModel.getGroupDetail(groupId)
        binding.ibList.onClick = { showBottomDialog() }
        binding.ibNews.onClick = {
            GroupMessageActivity.launch(this, groupId, viewModel.isLeader())
        }
        viewModel.dismissResult.observe(this) { result ->
            toast(result.msg ?: "未知结果")
            result.doOnSuccess { _, _ ->
                viewModel.groupData.value?.result?.let {
                    val state=GroupModifiedState(it,false)
                    FlowBus.with<GroupModifiedState>(Constant.KEY_MSG).post(lifecycleScope, state)
                }
                finish()
            }
        }
    }

    private fun initViewPager() {
        binding.viewPager.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount(): Int = 2

            override fun createFragment(position: Int): Fragment {
                return if (position == 1) {
                    get<GroupInfoFragment>()
                } else {
                    get<GroupManageFragment>()
                }
            }
        }
        val tabTitles = arrayOf("小组管理", "组员信息")
        val commonNavigator = CommonNavigator(this)
        commonNavigator.adapter = object : CommonNavigatorAdapter() {

            override fun getCount(): Int {
                return tabTitles.size
            }

            override fun getTitleView(context: Context, index: Int): IPagerTitleView {
                return ScaleTransitionPagerTitleView(context).apply {
                    normalColor = context.color(R.color.color909090)
                    selectedColor = Color.BLACK
                    text = tabTitles[index]
                    textSize = 16F
                    textStyle = bold
                    padding_horizontal = 2
                    onClick = { binding.viewPager.currentItem = index }
                }
            }

            override fun getIndicator(context: Context): IPagerIndicator {
                val indicator = LinePagerIndicator(context)
                indicator.mode = LinePagerIndicator.MODE_EXACTLY
                indicator.lineHeight = 3F.dp
                indicator.lineWidth = 20F.dp
                indicator.roundRadius = 1.5F.dp
                indicator.startInterpolator = AccelerateInterpolator()
                indicator.endInterpolator = DecelerateInterpolator(1.6f)
                indicator.setColors(context.color(R.color.main_color))
                return indicator
            }
        }
        binding.indicator.navigator = commonNavigator
        binding.indicator.bind(binding.viewPager)
        val titleContainer = commonNavigator.titleContainer // must after setNavigator\
        titleContainer.showDividers = divider_middle
        titleContainer.dividerDrawable = object : ColorDrawable() {
            override fun getIntrinsicWidth(): Int {
                return 10.dp
            }
        }
    }

    private fun showBottomDialog() {
        viewModel.groupData.value?.doOnSuccessWithValue { data ->
            val dialog = get<BottomListDialog>()
            val array = if (viewModel.isLeader()) {
                arrayOf("解散该组")
            } else {
                arrayOf("退出该组")
            }
            dialog.setData(data.groupName ?: "我的小组", array)
            dialog.setOnDescItemClickListener {
                viewModel.groupDismiss()
                dialog.dismiss()
            }
            dialog.show(supportFragmentManager, "group")
        }
    }

    @Suppress("DEPRECATION")
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (viewModel.mContentModified) {
            val group= viewModel.groupData.value?.result ?: return
            val state = GroupModifiedState(group, true)
            FlowBus.with<GroupModifiedState>(Constant.KEY_MSG).post(lifecycleScope, state)
            viewModel.mContentModified = false
        }
        super.onBackPressed()
    }

    companion object {
        @JvmStatic
        fun launch(context: Context, groupId: Int) {
            val intent = Intent(context, GroupDetailActivity::class.java)
            intent.putExtra("groupId", groupId)
            context.startActivity(intent)
        }
    }
}