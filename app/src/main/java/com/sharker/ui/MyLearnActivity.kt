package com.sharker.ui

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.common.anko.*
import com.sharker.app.PersistentStorage
import com.sharker.databinding.ActivityMyLearnBinding
import com.sharker.ui.user.activity.ApplyMemberActivity
import com.sharker.util.ViewPager2Helper.bind
import com.sharker.util.immersive
import com.sharker.view.ScaleTransitionPagerTitleView
import com.sharker.viewmodel.LearnViewModel
import net.lucode.hackware.magicindicator.buildins.commonnavigator.CommonNavigator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.CommonNavigatorAdapter
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerIndicator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerTitleView
import net.lucode.hackware.magicindicator.buildins.commonnavigator.indicators.LinePagerIndicator
import org.koin.android.ext.android.get
import org.koin.androidx.viewmodel.ext.android.viewModel

class MyLearnActivity : AppCompatActivity() {
    private val binding by lazy { ActivityMyLearnBinding.inflate(layoutInflater) }
    private val viewModel by viewModel<LearnViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        immersive(darkMode = false)
        binding.ivBack.onClick = { finish() }
        binding.ivCard.onClick = { startActivity(Intent(this, ApplyMemberActivity::class.java)) }
        PersistentStorage.userInfo?.takeIf { it.vipInfo?.sVip == true && !it.isNewUser }
            ?.let { binding.ivCard.visibility = gone }
        viewModel.getStay()
        binding.viewPager.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount(): Int = 2

            override fun createFragment(position: Int): Fragment {
                return if (position == 1) {
                    get<LearnRankFragment>()
                } else {
                    get<MyLearnFragment>()
                }
            }
        }
        binding
            .viewPager.addItemDecoration(object : RecyclerView.ItemDecoration() {
                override fun getItemOffsets(
                    outRect: Rect,
                    view: View,
                    parent: RecyclerView,
                    state: RecyclerView.State
                ) {
                    outRect.set(12.dp, 15.dp, 12.dp, 40.dp)
                }
            })
        val tabTitles = arrayOf("我的学习", "学习榜单")
        val commonNavigator = CommonNavigator(this)
        commonNavigator.adapter = object : CommonNavigatorAdapter() {

            override fun getCount(): Int {
                return tabTitles.size
            }

            override fun getTitleView(context: Context, index: Int): IPagerTitleView {
                return ScaleTransitionPagerTitleView(context).apply {
                    normalColor = Color.WHITE
                    selectedColor = Color.WHITE
                    text = tabTitles[index]
                    textSize = 18F
                    textStyle = bold
                    padding_horizontal = 2
                    onClick = { binding.viewPager.currentItem = index }
                }
            }

            override fun getIndicator(context: Context): IPagerIndicator {
                val indicator = LinePagerIndicator(context)
                indicator.mode = LinePagerIndicator.MODE_EXACTLY
                indicator.lineHeight = 3F.dp
                indicator.lineWidth = 16F.dp
                indicator.roundRadius = 1.5F.dp
                indicator.xOffset = 20F.dp
                indicator.yOffset = 3F.dp
                indicator.startInterpolator = AccelerateInterpolator()
                indicator.endInterpolator = DecelerateInterpolator(1.6f)
                indicator.setColors(Color.WHITE)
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
}