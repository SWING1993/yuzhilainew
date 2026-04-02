package com.sharker.ui

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.common.anko.*
import com.common.property.Property.viewBinding
import com.sharker.R
import com.sharker.app.PersistentStorage
import com.sharker.bean.*
import com.sharker.databinding.FragmentOnlineCourseBinding
import com.sharker.http.HttpApi
import com.sharker.ui.main.H5Activity
import com.sharker.util.ContextExt.color
import com.sharker.util.ViewPager2Helper.bind
import com.sharker.view.TabTransitionPagerTitleView
import net.lucode.hackware.magicindicator.buildins.commonnavigator.CommonNavigator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.CommonNavigatorAdapter
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerIndicator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerTitleView


class OnlineCourseFragment : Fragment(R.layout.fragment_online_course) {
    private val binding by viewBinding(FragmentOnlineCourseBinding::bind)
    private var type: Int = COLLEGE_SKILL

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.getInt("type", COLLEGE_SKILL)?.let { type = it }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val tabTitles = arrayOf(
            getString(R.string.skill_college),
            getString(R.string.manage_college),
            getString(R.string.market_college),
            getString(R.string.data_college),
            getString(R.string.free_area)
        )
        binding.viewPager.offscreenPageLimit = 1
        binding.viewPager.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount(): Int {
                return tabTitles.size
            }

            override fun createFragment(position: Int): Fragment {
                val type = when (position) {
                    1 -> COLLEGE_MANAGEMENT
                    2 -> COLLEGE_MARKETING
                    3 -> COLLEGE_DATA
                    4 -> COLLEGE_FREE
                    else -> COLLEGE_SKILL
                }
                return CollegeFragment.newInstance(type)
            }
        }

        val commonNavigator = CommonNavigator(context)
        commonNavigator.adapter = object : CommonNavigatorAdapter() {

            override fun getCount(): Int {
                return tabTitles.size
            }

            override fun getTitleView(context: Context, index: Int): IPagerTitleView {
                return TabTransitionPagerTitleView(context).apply {
                    normalColor = context.color(R.color.color909090)
                    selectedColor = Color.parseColor("#FFA000")
                    text = tabTitles[index]
                    textSize = 14F
                    corner = 14F.dp
                    padding_horizontal = 10
                    onClick = { binding.viewPager.currentItem = index }
                }
            }

            override fun getIndicator(context: Context): IPagerIndicator? = null
        }
        binding.indicator.navigator = commonNavigator
        binding.indicator.bind(binding.viewPager)
        val titleContainer = commonNavigator.titleContainer // must after setNavigator
        titleContainer.padding_horizontal = 12
        titleContainer.clipToPadding = false
        titleContainer.showDividers = LinearLayout.SHOW_DIVIDER_MIDDLE
        titleContainer.dividerDrawable = object : ColorDrawable() {
            override fun getIntrinsicWidth(): Int {
                return 6.dp
            }
        }
        val userData = PersistentStorage.userInfo
        if (userData?.vipInfo?.sVip == true && !userData.isNewUser) {
            binding.ivCard.visibility = gone
        } else {
            binding.ivCard.visibility = visible
        }
        binding.ivCard.onClick = {
            H5Activity.launch(context, HttpApi.SUPER_GUIDE)
        }
        binding.viewPager.setCurrentItem( when (type) {
            COLLEGE_MANAGEMENT -> 1
            COLLEGE_MARKETING -> 2
            COLLEGE_DATA -> 3
            COLLEGE_FREE -> 4
            else -> 0
        },false)
    }
}