package com.sharker.ui.user.activity;

import android.content.Context;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.tabs.TabLayout;
import com.sharker.R;
import com.sharker.base.BaseActivity;
import com.sharker.ui.user.fragment.TestHistoryFragment;
import com.sharker.widget.TopBar;

import org.jetbrains.annotations.NotNull;

import butterknife.BindView;

public class TestHistoryActivity extends BaseActivity {

    @BindView(R.id.top_bar)
    TopBar topBar;
    @BindView(R.id.tab)
    TabLayout tab;
    @BindView(R.id.viewPager)
    ViewPager viewPager;

    public static void launch(Context context, String userId) {
        Intent intent = new Intent(context, TestHistoryActivity.class);
        intent.putExtra("userId", userId);
        context.startActivity(intent);
    }

    @Override
    public int layout() {
        return R.layout.activity_test_history;
    }

    @Override
    protected void init() {
        topBar.setTitle(getString(R.string.history_result))
                .setNavigationOnClickListener(v -> finish());

        String[] titles = {getString(R.string.live_test), getString(R.string.lesson_test)};
        String userId = getIntent().getStringExtra("userId");
        viewPager.setAdapter(new FragmentPagerAdapter(getSupportFragmentManager(), FragmentPagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {
            @NonNull
            @Override
            public Fragment getItem(int position) {
                return TestHistoryFragment.getInstance(position, userId);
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
        tab.setupWithViewPager(viewPager);
    }


}
