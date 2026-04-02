package com.sharker.ui.user.activity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.tabs.TabLayout;
import com.sharker.R;
import com.sharker.base.BaseActivity;
import com.sharker.ui.user.fragment.MyOrderFragment;
import com.sharker.widget.TopBar;

import butterknife.BindView;

public class MyOrderActivity extends BaseActivity {
    @BindView(R.id.top_bar)
    TopBar topBar;
    @BindView(R.id.tab)
    TabLayout tab;
    @BindView(R.id.view_pager)
    ViewPager viewPager;

    @Override
    public int layout() {
        return R.layout.activity_my_order;
    }

    @Override
    protected void init() {
        topBar.setTitle(getString(R.string.my_order))
                .setNavigationOnClickListener(v -> finish());

        String[] str = {getString(R.string.shipped), getString(R.string.goods_received), getString(R.string.completed)};
        viewPager.setAdapter(new OrderFragmentPagerAdapter(getSupportFragmentManager(), str));
        tab.setupWithViewPager(viewPager);
    }

    static class OrderFragmentPagerAdapter extends FragmentPagerAdapter {
        private final String[] str;

        OrderFragmentPagerAdapter(FragmentManager fm, String[] str) {
            super(fm, FragmentPagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
            this.str = str;
        }

        @NonNull
        @Override
        public Fragment getItem(int position) {
            return MyOrderFragment.newInstance(position);
        }

        @Override
        public int getCount() {
            return str.length;
        }

        @Nullable
        @Override
        public CharSequence getPageTitle(int position) {
            return str[position];
        }
    }
}
