package com.sharker.ui.group.activity;

import android.content.Context;
import android.content.Intent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.tabs.TabLayout;
import com.sharker.R;
import com.sharker.base.BaseActivity;
import com.sharker.ui.group.fragment.ApplyGroupFragment;
import com.sharker.ui.group.fragment.GroupMessageFragment;
import com.sharker.widget.TopBar;

import butterknife.BindView;

public class GroupMessageActivity extends BaseActivity {
    @BindView(R.id.top_bar)
    TopBar topBar;
    @BindView(R.id.tab)
    TabLayout tab;
    @BindView(R.id.view_pager)
    ViewPager viewPager;

    public static void launch(Context context, int groupId, boolean isLeader) {
        Intent intent = new Intent(context, GroupMessageActivity.class);
        intent.putExtra("groupId", groupId);
        intent.putExtra("isLeader", isLeader);
        context.startActivity(intent);
    }

    @Override
    public int layout() {
        return R.layout.activity_group_message;
    }

    @Override
    protected void init() {
        topBar.setTitle(getString(R.string.message))
                .setNavigationOnClickListener(v -> onBackPressed());
        int groupId = getIntent().getIntExtra("groupId", -1);
        boolean isLeader = getIntent().getBooleanExtra("isLeader", false);
        if (isLeader) {
            String[] str = {getString(R.string.group_message), getString(R.string.apply_group)};
            GroupMessagePagerAdapter adapter = new GroupMessagePagerAdapter(getSupportFragmentManager(), str, groupId);
            viewPager.setAdapter(adapter);
            tab.setupWithViewPager(viewPager);
        } else {
            tab.setVisibility(View.GONE);
            GroupMessagePagerAdapter adapter = new GroupMessagePagerAdapter(getSupportFragmentManager(), null, groupId);
            viewPager.setAdapter(adapter);
        }
    }


    static class GroupMessagePagerAdapter extends FragmentPagerAdapter {
        private final String[] titles;
        private final int groupId;

        GroupMessagePagerAdapter(FragmentManager fm, String[] titles, int groupId) {
            super(fm, FragmentPagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
            this.titles = titles;
            this.groupId = groupId;
        }

        @NonNull
        @Override
        public Fragment getItem(int i) {
            Fragment fragment;
            switch (i) {
                case 0:
                default:
                    fragment = GroupMessageFragment.newInstance(groupId);
                    break;
                case 1:
                    fragment = ApplyGroupFragment.newInstance(groupId);
                    break;
            }
            return fragment;
        }

        @Override
        public int getCount() {
            return titles == null ? 1 : titles.length;
        }

        @Nullable
        @Override
        public CharSequence getPageTitle(int position) {
            return titles == null ? null : titles[position];
        }
    }
}
