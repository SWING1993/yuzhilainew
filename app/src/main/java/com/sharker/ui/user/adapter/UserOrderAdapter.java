package com.sharker.ui.user.adapter;

import com.chad.library.adapter.base.BaseMultiItemQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.user.Order;
import com.sharker.image.loader.ImageLoaderImpl;
import com.sharker.image.loader.ImageLoaderOptions;
import com.sharker.util.AmountUtils;
import com.sharker.util.AppUtil;
import com.sharker.util.DensityUtils;
import com.sharker.util.NumberUtils;

public class UserOrderAdapter extends BaseMultiItemQuickAdapter<Order, BaseViewHolder> {

    public UserOrderAdapter() {
        super(null);
        addItemType(Order.ITEM_CARD, R.layout.item_order_card);
        addItemType(Order.ITEM_BOOK, R.layout.item_order_book);
        addItemType(Order.ITEM_LIVE, R.layout.item_order_live);
        addItemType(Order.ITEM_LECTURE, R.layout.item_order_lecture);
    }

    @Override
    protected void convert(BaseViewHolder helper, Order item) {
        switch (helper.getItemViewType()) {
            case Order.ITEM_CARD:
                setCardOrder(helper, item);
                break;
            case Order.ITEM_BOOK:
                setBookOrder(helper, item);
                break;
            case Order.ITEM_LIVE:
                setLiveOrder(helper, item);
                break;
            case Order.ITEM_LECTURE:
                setLectureOrder(helper, item);
                break;
        }
    }

    private void setLectureOrder(BaseViewHolder helper, Order item) {
        //true-团购 false-单买
        if (item.getLectureApply().getGroupMode() == true) {
            helper.setText(R.id.tv_order_lecture_host_number, "团长账号：" + item.getLectureApply().getGroupLeaderTel());
            helper.setText(R.id.tv_order_lecture_secondary_number, "拼友账号：" + item.getLectureApply().getGroupMemberTel());
            Long applyFee = Long.parseLong(item.getLectureApply().getApplyFee());
            helper.setText(R.id.tv_order_lecture_price, "团购价：" + NumberUtils.changeF2Y(applyFee)+"元");
            helper.setGone(R.id.img_order_lecture_icon, true);
            helper.setGone(R.id.tv_order_lecture_secondary_number, true);
            helper.setGone(R.id.tv_order_lecture_price, true);
            helper.setGone(R.id.tv_order_lecture_user_price, false);
        } else {
            helper.setText(R.id.tv_order_lecture_host_number, "用户账号：" + item.getLectureApply().getUserTel());
            Long applyFee = Long.parseLong(item.getLectureApply().getApplyFee());
            helper.setText(R.id.tv_order_lecture_user_price, "价格：" + NumberUtils.changeF2Y(applyFee)+"元");
            helper.setGone(R.id.tv_order_lecture_secondary_number, false);
            helper.setGone(R.id.img_order_lecture_icon, false);
            helper.setGone(R.id.tv_order_lecture_price, false);
            helper.setGone(R.id.tv_order_lecture_user_price, true);
        }
        helper.setText(R.id.tv_order_lecture_title, "策略班：" + item.getLectureApply().getLectureTitle());
        helper.setText(R.id.tv_order_lecture_time, "报名时间：" + item.getLectureApply().getApplyTime());
    }

    private void setCardOrder(BaseViewHolder helper, Order item) {
        String payMethod = "其他方式";
        if (item.getPaymentMethod().contains("wxPay")) {
            payMethod = "微信";
        } else if (item.getPaymentMethod().contains("alipay")) {
            payMethod = "支付宝";
        } else if (item.getPaymentMethod().contains("IAP")) {
            payMethod = "苹果内购";
        }
        String type;
        if ("1".equals(item.getProductId())) {
            type = "技能年卡";
        } else if ("2".equals(item.getProductId())) {
            type = "大年卡";
        } else {
            type = "普通用户";
        }
        String startTime, endTime;
        if (item.getVipRecord() == null) {
            startTime = "无";
            endTime = "无";
        } else {
            startTime = item.getVipRecord().getVipBeginTime();
            endTime = item.getVipRecord().getVipEndTime();
        }
        String builder = "用户账号：" + item.getUser().getUserTel() + "\n" + "会员类型：" + type + "\n" + "消费金额：" + AmountUtils.changeF2Y(item.getTotalFee()) + "元\n" + "支付方式：" + payMethod + "\n" + "开始时间：" + startTime + "\n" + "到期时间：" + endTime;
        helper.setText(R.id.tv_content, builder);
    }

    private void setBookOrder(BaseViewHolder helper, Order item) {
        new ImageLoaderImpl().loadImage(mContext, AppUtil.unitUrl(item.getBook().getBookImageCover().get(0)), new ImageLoaderOptions.Builder().placeholder(R.mipmap.icon_default_book).error(R.mipmap.icon_default_book).build()).into(helper.getView(R.id.iv_cover));
        helper.setText(R.id.tv_title, item.getBook().getBookTitle()).setText(R.id.tv_price, String.format("￥ %s", AmountUtils.changeF2Y(item.getBook().getBookPrice()))).setText(R.id.tv_time, item.getOrderCreateTime()).setText(R.id.tv_num, String.format("* %s", item.getProductQuantity()));
    }

    private void setLiveOrder(BaseViewHolder helper, Order item) {
        new ImageLoaderImpl().loadImage(mContext, AppUtil.unitUrl(item.getLiveColumn().getColumnCoverImg()), new ImageLoaderOptions.Builder().placeholder(R.mipmap.icon_default_album).error(R.mipmap.icon_default_album).roundCorner(DensityUtils.dp2px(mContext, 3f)).build()).into(helper.getView(R.id.live_cover));
        helper.setText(R.id.live_title, item.getLiveColumn().getColumnTitle()).setText(R.id.live_price, String.format("￥ %s", AmountUtils.changeF2Y(item.getLiveColumn().getColumnPrice()))).setText(R.id.live_time, item.getOrderCreateTime());
    }
}
