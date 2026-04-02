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
import com.sharker.databinding.ActivitySpellGroupBinding
import com.sharker.ui.entry.fragment.MyEntryFragment
import com.sharker.ui.entry.fragment.MySpellGroupFragment
import com.sharker.util.ContextExt.color
import com.sharker.util.ViewPager2Helper.bind
import com.sharker.util.immersive
import com.sharker.view.ScaleTransitionPagerTitleView
import net.lucode.hackware.magicindicator.buildins.commonnavigator.CommonNavigator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.CommonNavigatorAdapter
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerIndicator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerTitleView
import net.lucode.hackware.magicindicator.buildins.commonnavigator.indicators.LinePagerIndicator

class MySpellGroupActivity : AppCompatActivity() {
    private val binding by lazy { ActivitySpellGroupBinding.inflate(layoutInflater) }
    private var frags:ArrayList<Fragment> = arrayListOf()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        immersive(darkMode = true)
        binding.toolBar.setNavigationOnClickListener { onBackPressed() }
        initViewPager()

    }

    private fun initViewPager() {
        //2-拼团成功  1-已成团审核中  0-拼团中  负1-拼团失败，不传groupStatus查全部，1或2随便传一个，返回的都是groupStatus=1和2的合集（因为1和2在你们页面上都被归为拼团成功）
        var wholeEntry= MySpellGroupFragment()
        var wholeEntryEntry= Bundle()
        wholeEntryEntry.putString("status","")
        wholeEntry.arguments=wholeEntryEntry

        var inSpellEntry= MySpellGroupFragment()
        var bundleAllMyEntry= Bundle()
        bundleAllMyEntry.putString("status","0")
        inSpellEntry.arguments=bundleAllMyEntry

        var successSpellFrag= MySpellGroupFragment()
        var bundleReview= Bundle()
        bundleReview.putString("status","2")
        successSpellFrag.arguments=bundleReview

        var failSpellFrag= MySpellGroupFragment()
        var bundleSuccess= Bundle()
        bundleSuccess.putString("status","-1")
        failSpellFrag.arguments=bundleSuccess

        frags.add(wholeEntry)
        frags.add(inSpellEntry)
        frags.add(successSpellFrag)
        frags.add(failSpellFrag)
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
        val tabTitles = arrayOf("全部","拼团中", "拼团成功", "拼团失败")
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
