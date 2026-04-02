package com.sharker.ui.user.activity;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.sharker.R;
import com.sharker.base.BaseActivity;
import com.sharker.ui.user.fragment.OrderBackFragment;
import com.sharker.ui.user.fragment.StatisticsFragment;
import com.sharker.ui.user.fragment.UserBackFragment;
import com.sharker.widget.TopBar;

import butterknife.BindView;

public class PersonalBackActivity extends BaseActivity {
    @BindView(R.id.top_bar)
    public TopBar topBar;
    @BindView(R.id.viewPager)
    ViewPager viewPager;
    @BindView(R.id.navigation)
    BottomNavigationView navigation;

    @Override
    public int layout() {
        return R.layout.activity_personal_back;
    }

    @Override
    protected void init() {
        topBar.setTitle(getString(R.string.my_back))
                .setNavigationOnClickListener(v -> finish());

        setViewPager();

        setNavigation();

    }

    private void setViewPager() {
        viewPager.setAdapter(new FragmentPagerAdapter(getSupportFragmentManager(),
                FragmentPagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {
            @NonNull
            @Override
            public Fragment getItem(int position) {
                switch (position) {
                    case 0:
                    default:
                        return UserBackFragment.newInstance();
                    case 1:
                        return OrderBackFragment.newInstance();
                    case 2:
                        return StatisticsFragment.newInstance();
                }
            }

            @Override
            public int getCount() {
                return 3;
            }
        });
        viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {
                navigation.getMenu().getItem(position).setChecked(true);
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });
        viewPager.setCurrentItem(0);
    }

    private void setNavigation() {
        navigation.setItemIconTintList(null);
        navigation.setOnNavigationItemSelectedListener(menuItem -> {
            switch (menuItem.getItemId()) {
                case R.id.navigation_user:
                    viewPager.setCurrentItem(0, true);
                    return true;
                case R.id.navigation_order:
                    viewPager.setCurrentItem(1, true);
                    return true;
                case R.id.navigation_statistics:
                    viewPager.setCurrentItem(2, true);
                    return true;
            }
            return false;
        });
    }

}
