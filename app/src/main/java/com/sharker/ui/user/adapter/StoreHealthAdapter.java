package com.sharker.ui.user.adapter;

import android.graphics.Color;

import com.chad.library.adapter.base.BaseMultiItemQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.user.DataItem;

import java.text.DecimalFormat;

/**
 * @description:
 * @author: 79120
 * @date :   2021/7/30 17:14
 */
public class StoreHealthAdapter extends BaseMultiItemQuickAdapter<DataItem, BaseViewHolder> {
    private final DecimalFormat nf = new DecimalFormat("#.##");
    public StoreHealthAdapter() {
        super(null);
        addItemType(0, R.layout.item_store_health);
        addItemType(1, R.layout.item_store_health_multi);
    }

    @Override
    protected void convert(BaseViewHolder helper, DataItem item) {
        if (item.getChildItems() != null && item.getChildItems().length > 1) {
            helper.setText(R.id.tv_child1, item.getChildItems()[0]);
            helper.setText(R.id.tv_child2, item.getChildItems()[1]);
        }
        Float[] nums = item.getNums();
        if (nums != null && nums.length > 1) {
            helper.setText(R.id.tv1, String.valueOf(nf.format(nums[0])))
                    .setText(R.id.tv2, String.valueOf(nf.format(nums[1])))
                    .setText(R.id.tv3, nums[0] <= nums[1] ? "是" : "否");
            if (nums.length > 3) {
                helper.setText(R.id.tv4, String.valueOf(nf.format(nums[2])))
                        .setText(R.id.tv5, String.valueOf(nf.format(nums[3])))
                        .setText(R.id.tv6, nums[2] <= nums[3] ? "是" : "否");
            }
        } else {
            helper.setText(R.id.tv1, "-")
                    .setText(R.id.tv2, "-")
                    .setText(R.id.tv3, "-");
        }
        helper.setText(R.id.tv_start, item.getItem());
        if (helper.getAdapterPosition() % 2 == 0) {
            helper.itemView.setBackgroundColor(Color.WHITE);
        } else {
            helper.itemView.setBackgroundColor(Color.parseColor("#f1f1f1"));
        }
    }
}
