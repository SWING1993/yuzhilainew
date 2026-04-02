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
import com.sharker.ui.interperBook.fragment.TeachCollectFragment;
import com.sharker.ui.user.fragment.ConsultCaseCollectFragment;
import com.sharker.ui.user.fragment.CourseCollectFragment;
import com.sharker.ui.user.fragment.ShortCollectFragment;
import com.sharker.widget.TopBar;

import butterknife.BindView;

public class MyCollectActivity extends BaseActivity {

    @BindView(R.id.top_bar)
    TopBar topBar;
    @BindView(R.id.tab)
    TabLayout tab;
    @BindView(R.id.view_pager)
    ViewPager viewPager;

    @Override
    public int layout() {
        return R.layout.activity_my_collect;
    }

    @Override
    protected void init() {
        topBar.setTitle(getString(R.string.my_collect))
                .setNavigationOnClickListener(v -> onBackPressed());
        String[] str = {getString(R.string.course), getString(R.string.consult_case), getString(R.string.knowledge),getString(R.string.lectureColumn)};
        CollectPagerAdapter adapter = new CollectPagerAdapter(getSupportFragmentManager(), str);
        viewPager.setAdapter(adapter);
        tab.setupWithViewPager(viewPager);
    }

    static class CollectPagerAdapter extends FragmentPagerAdapter {
        private final String[] titles;

        CollectPagerAdapter(FragmentManager fm, String[] titles) {
            super(fm, FragmentPagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
            this.titles = titles;
        }

        @NonNull
        @Override
        public Fragment getItem(int i) {
            Fragment fragment;
            switch (i) {
                case 0:
                default:
                    fragment = CourseCollectFragment.newInstance();
                    break;
                case 1:
                    fragment = ConsultCaseCollectFragment.newInstance();
                    break;
                case 2:
                    fragment = ShortCollectFragment.newInstance();
                    break;
                case 3:
                    fragment = TeachCollectFragment.newInstance();
                    break;
            }
            return fragment;
        }

        @Override
        public int getCount() {
            return titles.length;
        }

        @Nullable
        @Override
        public CharSequence getPageTitle(int position) {
            return titles[position];
        }
    }
}
