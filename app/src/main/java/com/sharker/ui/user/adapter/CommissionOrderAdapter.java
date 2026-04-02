package com.sharker.ui.user.adapter;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.LiveColumnData;
import com.sharker.bean.user.Order;
import com.sharker.util.AmountUtils;

public class CommissionOrderAdapter extends BaseQuickAdapter<Order, BaseViewHolder> {

    public CommissionOrderAdapter() {
        super(R.layout.item_commission_order);
    }

    @Override
    protected void convert(BaseViewHolder helper, Order item) {
        if (item.getProductType() == 1) {
            if ("1".equals(item.getProductId())) {
                helper.setText(R.id.tv_title, "技能年卡");
            } else if ("2".equals(item.getProductId())) {
                helper.setText(R.id.tv_title, "大年卡");
            } else {
                helper.setText(R.id.tv_title, "普通用户");
            }
        } else if (item.getProductType() == 3 || item.getProductType() == 4) {
            LiveColumnData data= item.getLiveColumn();
            if (data!=null){
                helper.setText(R.id.tv_title,data.getColumnTitle());
            }
        } else {
            helper.setText(R.id.tv_title, "其他");
        }
        helper.setText(R.id.tv_time, item.getOrderCreateTime())
                .setText(R.id.tv_fee, String.format("-%s", AmountUtils.changeF2Y(item.getTotalFee())));
    }
}
