package com.sharker.ui.main

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.common.anko.bold
import com.common.anko.corner
import com.common.anko.dp
import com.common.anko.onClick
import com.common.anko.padding_horizontal
import com.common.anko.textStyle
import com.common.property.Property.viewBinding
import com.common.tools.intentOf
import com.huawei.hms.ml.scan.HmsScan
import com.sharker.R
import com.sharker.databinding.FragmentMainBinding
import com.sharker.ui.lesson.LectureFragment
import com.sharker.ui.lesson.OfflineCourseFragment
import com.sharker.ui.lesson.RecommendFragment
import com.sharker.ui.lesson.activity.PlayHistoryActivity
import com.sharker.ui.lesson.activity.SearchActivity
import com.sharker.ui.lesson.fragment.PositionFragment
import com.sharker.util.ContextExt.color
import com.sharker.util.ContextExt.startActivity
import com.sharker.util.ToastUtils
import com.sharker.util.TopPopup
import com.sharker.util.ViewPager2Helper.bind
import com.sharker.view.ScaleTransitionPagerTitleView
import net.lucode.hackware.magicindicator.buildins.commonnavigator.CommonNavigator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.CommonNavigatorAdapter
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerIndicator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerTitleView
import net.lucode.hackware.magicindicator.buildins.commonnavigator.indicators.LinePagerIndicator
import org.koin.android.ext.android.get
import java.util.Locale


class MainFragment : Fragment(R.layout.fragment_main) {
    private val binding by viewBinding(FragmentMainBinding::bind)
    private var scanResult: ActivityResultLauncher<Intent>? = null
    private var permit: ActivityResultLauncher<Array<String>>? = null
    private val topPopup = TopPopup()
    // 定义权限数组
    private val REQUIRED_PERMISSIONS = arrayOf(
        Manifest.permission.CAMERA,
        Manifest.permission.READ_EXTERNAL_STORAGE
        // 添加其他你需要的权限
    )
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.tvSearch.corner = 15F.dp
        binding.viewPager.isUserInputEnabled = false
        scanResult = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result -> result?.let { handleActivityResult(result) } }
        permit = registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { result ->
            result?.takeIf {

                isGranted(it) }
                .let {
                    topPopup.dismissPopup()
                    onPermissionsGranted() }
        }
        binding.tvSearch.onClick = {
            startActivity(Intent(context, SearchActivity::class.java))
        }
        binding.ibHistory.onClick = { startActivity<PlayHistoryActivity>() }
        binding.ibScan.onClick = {
            onPermissionsGranted()
//
//            if (activity?.let { it1 -> ContextCompat.checkSelfPermission(it1, Manifest.permission.CAMERA) } != PackageManager.PERMISSION_GRANTED
//                ||activity?.let { it1 -> ContextCompat.checkSelfPermission(it1, Manifest.permission.READ_EXTERNAL_STORAGE) } != PackageManager.PERMISSION_GRANTED) {
//                // 权限未授予，请求权限
//                permit?.launch(REQUIRED_PERMISSIONS)
//                topPopup.showPopup(binding.ibScan,activity,"相机和存储权限说明：","请允许打开相机权限，用于拍照、储存、访问照片、扫描二维码等功能，让你更好的体验学习课程~")
//            }else{
//                onPermissionsGranted()
//                topPopup.dismissPopup()
//            }
        }

        binding.viewPager.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount(): Int = 4

            override fun createFragment(position: Int): Fragment {
                return when (position) {
                    1 -> get<PositionFragment>()//职位专区
                    2 -> get<OfflineCourseFragment>()//线下课程
                //    3 -> get<ConsultantFragment>()//咨询师
                    3 -> get<LectureFragment>()//策略班报名
                    else -> get<RecommendFragment>()//推荐
                }
            }
//            fun destroyItem(container: ViewGroup?, position: Int, any: Any?) {
//                //重载该方法，防止其它视图被销毁，防止加载视图卡顿
//                //super.destroyItem(container, position, object);
//            }
        }
        binding.viewPager.offscreenPageLimit = 1
        val tabTitles = arrayOf("推荐", "职位专区", "线下课程", "策略班报名")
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
                    textStyle = bold
                    textSize = 18F
                    padding_horizontal=4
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
                indicator.setColors(context.color(R.color.main_color))
                return indicator
            }
        }
        binding.indicator.navigator = commonNavigator
        binding.indicator.bind(binding.viewPager)
        childFragmentManager.setFragmentResultListener("toConsultant", viewLifecycleOwner) { _, _ ->
          //  binding.viewPager.currentItem = 3
        }
        childFragmentManager.setFragmentResultListener("toLecture", viewLifecycleOwner) { _, _ ->
            binding.viewPager.currentItem = 3
        }
    }
    private  fun hasPermissions(permissions: Array<String>): Boolean {
        for (permission in permissions) {

            if (activity?.let { ContextCompat.checkSelfPermission(it, permission) }
                != PackageManager.PERMISSION_DENIED) {
                println("hhhhhhhhhhhh"+permission)
                return false
            }
        }
        return true
    }

    private fun onPermissionsGranted() {
        // 权限被授予，执行需要的操作
        scanResult?.launch(requireContext().intentOf<ScanActivity>())
    }

    private fun handleActivityResult(result: ActivityResult) {
        if (result.resultCode == Activity.RESULT_OK) {
            val obj: HmsScan = result.data?.getParcelableExtra(ScanActivity.SCAN_RESULT) ?: return
            val schemeUrl = obj.originalValue.lowercase(Locale.getDefault())
            if (schemeUrl.startsWith("http") || schemeUrl.startsWith("https")) {
                H5Activity.launch(context, obj.originalValue)
            } else {
                ToastUtils.show(context, "无法识别的二维码")
            }
        }
    }

    private fun isGranted(data: Map<String, Boolean>): Boolean {
        for (item in data) {
            if (!item.value) return false
        }
        return true
    }

    override fun onDestroy() {
        super.onDestroy()
        scanResult?.unregister()
        permit?.unregister()
    }
}