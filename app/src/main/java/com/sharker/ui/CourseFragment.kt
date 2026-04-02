package com.sharker.ui

import android.content.Context
import android.content.Intent
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.common.anko.*
import com.common.property.Property.viewBinding
import com.sharker.R
import com.sharker.bean.COLLEGE_SKILL
import com.sharker.bean.PAGE_LIVE
import com.sharker.databinding.ActivityCourseBinding
import com.sharker.ui.lesson.activity.CollegeCourseActivity
import com.sharker.ui.lesson.activity.SearchActivity
import com.sharker.util.ContextExt.color
import com.sharker.util.ContextExt.drawable
import com.sharker.util.ViewPager2Helper.bind
import com.sharker.view.ScaleTransitionPagerTitleView
import net.lucode.hackware.magicindicator.buildins.commonnavigator.CommonNavigator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.CommonNavigatorAdapter
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerIndicator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerTitleView
import net.lucode.hackware.magicindicator.buildins.commonnavigator.indicators.LinePagerIndicator
import org.koin.android.ext.android.get
import splitties.bundle.BundleSpec
import splitties.bundle.bundle
import splitties.bundle.put
import splitties.fragmentargs.arg
import splitties.fragmentargs.argOrDefault
import splitties.intents.ActivityIntentSpec
import splitties.intents.activitySpec

class CourseFragment : Fragment(R.layout.activity_course) {
    private val binding by viewBinding(ActivityCourseBinding::bind)
    var typeFrom: Int by argOrDefault(COLLEGE_SKILL)
    var backEnable: Boolean by argOrDefault(false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.viewPager.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount(): Int = 2

            override fun createFragment(position: Int): Fragment {
                return when (position) {
                    1 -> get<LiveCourseFragment>()
                    else -> get<OnlineCourseFragment>().also {
                        arguments?.put("type",typeFrom)
                        it.arguments = arguments
                    }
                }
            }
        }
        val tabTitles = arrayOf("线上课程", "直播课")
        val commonNavigator = CommonNavigator(context)
        commonNavigator.adapter = object : CommonNavigatorAdapter() {

            override fun getCount(): Int {
                return tabTitles.size
            }

            override fun getTitleView(context: Context, index: Int): IPagerTitleView {
                return ScaleTransitionPagerTitleView(context).apply {
                    normalColor = context.color(R.color.color909090)
                    selectedColor = context.color(R.color.mine_shaft)
                    text = tabTitles[index]
                    textSize = 18F
                    padding_horizontal = 2
                    onClick = { binding.viewPager.currentItem = index }
                }
            }

            override fun getIndicator(context: Context): IPagerIndicator {
                val indicator = LinePagerIndicator(context)
                indicator.mode = LinePagerIndicator.MODE_WRAP_CONTENT
                indicator.lineHeight = 2F.dp
                indicator.roundRadius = 1F.dp
                indicator.xOffset = 8F.dp
                indicator.yOffset = 5F.dp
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

        binding.tvRank.onClick = {
            startActivity(Intent(context, SearchActivity::class.java))
        }
        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                binding.tvRank.visibility = if (position == 0) visible else gone
            }
        })
        if (backEnable) {
            val icon = context?.drawable(R.mipmap.ic_back_grey)
            icon?.setBounds(0, 0, icon.intrinsicWidth, icon.intrinsicHeight)
            binding.toolBar.setNavigationIcon(icon)
            binding.toolBar.setNavigationOnClickListener { activity?.finish() }
        }
        if (typeFrom == PAGE_LIVE) {
            binding.viewPager.currentItem = 1
        }
    }
}