package com.sharker.ui.entry

import android.content.Context
import android.os.Bundle
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.common.anko.bold
import com.common.anko.dp
import com.common.anko.onClick
import com.common.anko.padding_horizontal
import com.common.anko.textStyle
import com.sharker.R
import com.sharker.databinding.ActivityMyEntryBinding
import com.sharker.ui.entry.fragment.MyEntryFragment
import com.sharker.util.ContextExt.color
import com.sharker.util.ViewPager2Helper.bind
import com.sharker.util.immersive
import com.sharker.view.ScaleTransitionPagerTitleView
import net.lucode.hackware.magicindicator.buildins.commonnavigator.CommonNavigator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.CommonNavigatorAdapter
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerIndicator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerTitleView
import net.lucode.hackware.magicindicator.buildins.commonnavigator.indicators.LinePagerIndicator

class MyEntryActivity : AppCompatActivity() {
    private val binding by lazy { ActivityMyEntryBinding.inflate(layoutInflater) }
    private var frags:ArrayList<Fragment> = arrayListOf()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        immersive(darkMode = true)
        binding.toolBar.setNavigationOnClickListener { onBackPressed() }
        initViewPager()

    }

    private fun initViewPager() {
        //2-报名成功  1-审核中  负1-报名失败，不传applyStatus查全部
        var allMyEntry=MyEntryFragment()
        var bundleAllMyEntry=Bundle()
        bundleAllMyEntry.putString("status","")
        allMyEntry.arguments=bundleAllMyEntry

        var reviewFrag=MyEntryFragment()
        var bundleReview=Bundle()
        bundleReview.putString("status","1")
        reviewFrag.arguments=bundleReview

        var successFrag=MyEntryFragment()
        var bundleSuccess=Bundle()
        bundleSuccess.putString("status","2")
        successFrag.arguments=bundleSuccess

        var failFrag=MyEntryFragment()
        var bundleFail=Bundle()
        bundleFail.putString("status","-1")
        failFrag.arguments=bundleFail

        frags.add(allMyEntry)
        frags.add(reviewFrag)
        frags.add(successFrag)
        frags.add(failFrag)
        //是否滑动
        binding.viewPager.isUserInputEnabled = true
        binding.viewPager.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount(): Int = frags.size

            override fun createFragment(position: Int): Fragment {
                return frags[position]
            }
        }
        initIndicator()
    }

    private fun initIndicator() {
        val tabTitles = arrayOf("全部", "审核中", "报名成功", "报名失败")
        val commonNavigator = CommonNavigator(this)
        //是否均分
        commonNavigator.isAdjustMode = false
        commonNavigator.adapter = object : CommonNavigatorAdapter() {


            override fun getCount(): Int {
                return tabTitles.size
            }

            override fun getTitleView(context: Context, index: Int): IPagerTitleView {
                return ScaleTransitionPagerTitleView(context).apply {
                    normalColor = context.color(R.color.color999999)
                    selectedColor = context.color(R.color.color000000)
                    text = tabTitles[index]
                    textStyle = bold
                    textSize = 15F
                    padding_horizontal = 4
                    onClick = {
                        binding.viewPager.currentItem = index
                    }
                }
            }

            override fun getIndicator(context: Context): IPagerIndicator {
                val indicator = LinePagerIndicator(context)
                indicator.mode = LinePagerIndicator.MODE_EXACTLY
                indicator.lineHeight = 3F.dp
                indicator.lineWidth = 16F.dp
                indicator.roundRadius = 1.5F.dp
                indicator.startInterpolator = AccelerateInterpolator()
                indicator.endInterpolator = DecelerateInterpolator(1.6f)
                indicator.setColors(context.color(R.color.colorF66C5E))
                return indicator
            }
        }
        binding.indicator.navigator = commonNavigator
        binding.indicator.bind(binding.viewPager)
    }

}

