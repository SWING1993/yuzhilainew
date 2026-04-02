package com.sharker.ui.consult.adapter;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.sharker.R;
import com.sharker.bean.ConsultCaseData;
import com.sharker.util.AppUtil;
import com.sharker.image.loader.ImageLoaderImpl;
import com.sharker.image.loader.ImageLoaderOptions;

public class ConsultCaseAdapter extends BaseQuickAdapter<ConsultCaseData, BaseViewHolder> {

    public ConsultCaseAdapter() {
        super(R.layout.item_consult_case);
    }

    @Override
    protected void convert(BaseViewHolder helper, ConsultCaseData item) {
        new ImageLoaderImpl().loadImage(mContext,
                AppUtil.unitUrl(item.getCaseCover()),
                new ImageLoaderOptions.Builder()
                        .placeholder(R.mipmap.icon_default_short)
                        .error(R.mipmap.icon_default_short)
                        .build())
                .into(helper.getView(R.id.iv));
        helper.setText(R.id.tv_title, item.getCaseTitle())
                .setText(R.id.tv_subtitle, item.getCaseSubtitle());
    }
}
