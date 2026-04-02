package com.sharker.ui.lesson.activity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.tabs.TabLayout;
import com.sharker.R;
import com.sharker.base.BaseActivity;
import com.sharker.ui.interperBook.fragment.TeachHistoryFragment;
import com.sharker.ui.lesson.fragment.ConsultCasePlayFragment;
import com.sharker.ui.lesson.fragment.CoursePlayFragment;
import com.sharker.ui.lesson.fragment.ShortPlayFragment;
import com.sharker.widget.TopBar;

import butterknife.BindView;

public class PlayHistoryActivity extends BaseActivity {
    @BindView(R.id.top_bar)
    TopBar topBar;
    @BindView(R.id.tab)
    TabLayout tab;
    @BindView(R.id.view_pager)
    ViewPager viewPager;

    @Override
    public int layout() {
        return R.layout.activity_play_history;
    }

    @Override
    protected void init() {
        topBar.setTitle(getString(R.string.play_history))
                .setNavigationOnClickListener(v -> onBackPressed());
        String[] str = {getString(R.string.course), getString(R.string.consult_case), getString(R.string.knowledge),getString(R.string.consult_teach)};
        PlayPagerAdapter adapter = new PlayPagerAdapter(getSupportFragmentManager(), str);
        viewPager.setAdapter(adapter);
        tab.setupWithViewPager(viewPager);
    }

    static class PlayPagerAdapter extends FragmentPagerAdapter {
        private final String[] titles;

        PlayPagerAdapter(FragmentManager fm, String[] titles) {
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
                    fragment = CoursePlayFragment.newInstance();
                    break;
                case 1:
                    fragment = ConsultCasePlayFragment.newInstance();
                    break;
                case 2:
                    fragment = ShortPlayFragment.newInstance();
                    break;
                case 3:
                    fragment = TeachHistoryFragment.newInstance();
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
