package com.sharker.ui.user.adapter;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.book.Book;
import com.sharker.bean.user.Order;
import com.sharker.image.loader.ImageLoaderImpl;
import com.sharker.util.AmountUtils;
import com.sharker.util.AppUtil;

public class MyOrderAdapter extends BaseQuickAdapter<Order, BaseViewHolder> {

    public MyOrderAdapter() {
        super(R.layout.item_my_order);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder helper, Order item) {
        String type = mContext.getString(R.string.total);
        switch (item.getOrderStatus()) {
            case 1:
                type = mContext.getString(R.string.shipped);
                break;
            case 2:
                type = mContext.getString(R.string.goods_received);
                break;
            case 3:
                type = mContext.getString(R.string.order_completed);
                break;
        }
        helper.setText(R.id.time, item.getOrderCreateTime())
                .setText(R.id.status, type);
        Book book = item.getBook();
        if (book != null) {
            helper.setText(R.id.name, book.getBookTitle())
                    .setText(R.id.des, book.getBookSubtitle())
                    .setText(R.id.price, String.format(mContext.getString(R.string.price), AmountUtils.changeF2Y(book.getBookPrice())))
                    .setText(R.id.num, "× ".concat(String.valueOf(item.getProductQuantity())))
                    .setText(R.id.total, String.format(mContext.getString(R.string.order_total_look), item.getProductQuantity(), AmountUtils.changeF2Y(item.getProductQuantity() * book.getBookPrice())));
            new ImageLoaderImpl().loadImage(mContext,
                    AppUtil.unitUrl(book.getBookImageOrder()))
                    .into(helper.getView(R.id.cover));
        }
    }
}
