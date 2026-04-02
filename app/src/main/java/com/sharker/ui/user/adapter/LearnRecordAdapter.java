package com.sharker.ui.user.adapter;


import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.user.LearnRecord;
import com.sharker.util.DateUtils;

import java.util.Date;


public class LearnRecordAdapter extends BaseQuickAdapter<LearnRecord, BaseViewHolder> {

    public LearnRecordAdapter() {
        super(R.layout.item_learn_record);
    }

    @Override
    protected void convert(BaseViewHolder helper, LearnRecord item) {
        helper.setText(R.id.tv_title, item.getAlbumTitle());
        Date date = DateUtils.toDate(item.getCreateTime());
        if (date != null) {
            helper.setText(R.id.tv_time,  DateUtils.getRelativeTime(date));
        } else {
            helper.setText(R.id.tv_time, item.getCreateTime());
        }
    }
}
