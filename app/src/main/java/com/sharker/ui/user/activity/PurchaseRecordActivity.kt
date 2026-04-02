package com.sharker.ui.user.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.sharker.databinding.ActivityPurchaseRecordBinding
import com.sharker.ui.user.OfflinePurchasedFragment
import com.sharker.ui.user.OnlinePurchasedFragment
import com.sharker.util.TabLayoutMediator
import com.sharker.util.immersive
import org.koin.android.ext.android.get

class PurchaseRecordActivity : AppCompatActivity() {
    private val binding by lazy { ActivityPurchaseRecordBinding.inflate(layoutInflater) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        immersive(darkMode = true)
        binding.topBar.setNavigationOnClickListener { finish() }
        binding.viewPager.adapter = PageAdapter(supportFragmentManager, lifecycle).also {
            it.add(get<OnlinePurchasedFragment>())
            it.add(get<OfflinePurchasedFragment>())
        }
        TabLayoutMediator(binding.tab, binding.viewPager, true) { tab, position ->
            tab.text = arrayOf("线上课程", "线下课程")[position]
        }.attach()
    }

    private inner class PageAdapter(
        fragmentManager: FragmentManager,
        lifecycle: Lifecycle
    ) : FragmentStateAdapter(fragmentManager, lifecycle) {

        private val mFragments = mutableListOf<Fragment>()
        override fun getItemCount(): Int = mFragments.size
        override fun createFragment(position: Int): Fragment = mFragments[position]

        fun add(fragment: Fragment) {
            mFragments.add(fragment)
        }
    }
}