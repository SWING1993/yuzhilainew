package com.sharker.ui.user.adapter;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.user.LiveTestHistory;

public class LiveTestHistoryAdapter extends BaseQuickAdapter<LiveTestHistory, BaseViewHolder> {

    public LiveTestHistoryAdapter() {
        super(R.layout.item_test_history);
    }

    @Override
    protected void convert(BaseViewHolder helper, LiveTestHistory item) {
        helper.setText(R.id.name, item.getQuizTitle())
                .setText(R.id.time, item.getCreateTime())
                .setText(R.id.score, String.format("%s分", item.getScore()));
    }
}