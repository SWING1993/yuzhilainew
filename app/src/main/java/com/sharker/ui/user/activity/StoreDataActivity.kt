package com.sharker.ui.user.activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.sharker.R
import com.sharker.bean.user.Store
import com.sharker.ui.user.fragment.BeauticianFragment
import com.sharker.ui.user.fragment.CustomerDataFragment
import com.sharker.ui.user.fragment.StoreFragment
import com.sharker.util.StatusBarUtil
import com.sharker.util.TabLayoutMediator
import com.sharker.viewmodel.Data58ViewModel
import com.sharker.widget.TopBar
import org.koin.android.ext.android.get
import org.koin.androidx.viewmodel.ext.android.viewModel
import java.util.*

class StoreDataActivity : AppCompatActivity() {
    private val viewModel by viewModel<Data58ViewModel>()
    private lateinit var topBar: TopBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_store_data)
        StatusBarUtil.setTransparent(this)
        StatusBarUtil.setLightMode(this)
        val selected: Store = intent.getParcelableExtra("selected_store") ?: return
        val stores: ArrayList<Store> = intent.getParcelableArrayListExtra("store_list") ?: return
        topBar = findViewById(R.id.tool_bar)
        topBar.setTitle(selected.shopName)
            .setNavigationOnClickListener { onBackPressed() }
        val viewPager = findViewById<ViewPager2>(R.id.view_pager)
        val tabLayout = findViewById<TabLayout>(R.id.tab)
        if (stores.size > 1) {
            topBar.setRightTitle("切换门店")
                .setEndButtonOnClickListener {
                    val intent = Intent(this@StoreDataActivity, StoreListActivity::class.java)
                    intent.putExtras(getIntent())
                    @Suppress("DEPRECATION")
                    startActivityForResult(intent, 1)
                }
        }
        viewPager.offscreenPageLimit = 1
        viewPager.isUserInputEnabled = false
        viewPager.adapter = StoreFragmentAdapter()
        val titles = resources.getStringArray(R.array.storeData)
        TabLayoutMediator(tabLayout, viewPager, true) { tab, position ->
            tab.text = titles[position]
        }.attach()
        viewModel.setStoreId(selected.shopId)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        @Suppress("DEPRECATION")
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1 && resultCode == RESULT_OK && data != null) {
            val shop: Store = data.getParcelableExtra("selected_store") ?: return
            topBar.setTitle(shop.shopName)
            viewModel.setStoreId(shop.shopId)
        }
    }

    private inner class StoreFragmentAdapter : FragmentStateAdapter(this) {
        override fun getItemCount() = 3

        override fun createFragment(position: Int): Fragment {
            return when (position) {
                1 -> get<BeauticianFragment>()
                2 -> get<CustomerDataFragment>()
                else -> get<StoreFragment>()
            }
        }
    }

}