package com.sharker.ui.user.activity;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.tabs.TabLayout;
import com.sharker.R;
import com.sharker.base.BaseActivity;
import com.sharker.ui.user.fragment.AssembleFragment;
import com.sharker.widget.TopBar;

import org.jetbrains.annotations.NotNull;

import butterknife.BindView;

import static androidx.fragment.app.FragmentPagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT;

public class AssembleActivity extends BaseActivity {
    @BindView(R.id.top_bar)
    TopBar topBar;
    @BindView(R.id.tab)
    TabLayout tab;
    @BindView(R.id.viewPager)
    ViewPager viewPager;

    @Override
    public int layout() {
        return R.layout.activity_assemble;
    }

    @Override
    protected void init() {
        topBar.setTitle(getString(R.string.my_assemble))
                .setNavigationOnClickListener(v -> finish());
        String[] titles = {getString(R.string.assembling), getString(R.string.assemble_sucess), getString(R.string.assemble_failure)};
        viewPager.setAdapter(new FragmentPagerAdapter(getSupportFragmentManager(), BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {
            @NonNull
            @Override
            public Fragment getItem(int position) {
                return AssembleFragment.getInstance(position);
            }

            @Override
            public int getCount() {
                return titles.length;
            }

            @NotNull
            @Override
            public CharSequence getPageTitle(int position) {
                return titles[position];
            }
        });
        viewPager.setCurrentItem(0);
        tab.setupWithViewPager(viewPager);
    }

}
