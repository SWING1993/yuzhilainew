package com.sharker.ui.shop.adapter;

import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.AbsoluteSizeSpan;

import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.book.Book;
import com.sharker.image.loader.ImageLoaderImpl;
import com.sharker.image.loader.ImageLoaderOptions;
import com.sharker.util.AmountUtils;
import com.sharker.util.AppUtil;

import java.util.List;

public class OrderConfirmInfoAdapter extends BaseQuickAdapter<Book, BaseViewHolder> {

    public OrderConfirmInfoAdapter(@Nullable List<Book> data) {
        super(R.layout.item_book_order, data);
    }

    @Override
    protected void convert(BaseViewHolder helper, Book item) {
        new ImageLoaderImpl().loadImage(mContext,
                AppUtil.unitUrl(item.getBookImageList()),
                new ImageLoaderOptions.Builder()
                        .placeholder(R.mipmap.icon_default_book)
                        .error(R.mipmap.icon_default_book)
                        .build())
                .into(helper.getView(R.id.iv_cover));
        SpannableString ss = new SpannableString(String.format(mContext.getString(R.string.price), AmountUtils.changeF2Y(item.getBookPrice())));
        ss.setSpan(new AbsoluteSizeSpan(13, true), 0, 1, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
        ss.setSpan(new AbsoluteSizeSpan(18, true), 1, ss.length(), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
        helper.setText(R.id.book_name, item.getBookTitle())
                .setText(R.id.price, ss)
                .setText(R.id.tv_num, "x" + item.getQuantity());
    }
}
