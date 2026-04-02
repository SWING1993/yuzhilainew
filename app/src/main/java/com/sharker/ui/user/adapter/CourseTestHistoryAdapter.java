package com.sharker.ui.user.adapter;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.course.CourseTestHistory;

public class CourseTestHistoryAdapter extends BaseQuickAdapter<CourseTestHistory, BaseViewHolder> {

    public CourseTestHistoryAdapter() {
        super(R.layout.item_test_history);
    }

    @Override
    protected void convert(BaseViewHolder helper, CourseTestHistory item) {
        helper.setText(R.id.name, item.getExerciseRecord().getAlbumTitle())
                .setText(R.id.time, item.getCreateTime())
                .setText(R.id.score, String.format("%s分", item.getExerciseScore()));
    }
}
