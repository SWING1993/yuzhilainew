package com.sharker.ui.user.activity;

import androidx.collection.ArrayMap;
import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;
import com.sharker.http.RetrofitFactory;

import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class ExpressPresenter extends BasePresenter<ExpressContract.View> implements ExpressContract.Presenter {

    ExpressPresenter(ExpressContract.View view) {
        super(view);
    }

    @Override
    public void getExpress(FragmentActivity activity, String expNo, String userTel) {
        Map<String, String> params = new ArrayMap<>();
        //快递单号 【顺丰请输入单号 : 收件人或寄件人手机号后四位。例如：123456789:1234】
        params.put("no", expNo + ":" + userTel.substring(userTel.length() - 4));
        //快递公司字母简写：不知道可不填 95%能自动识别，填写查询速度会更快【见产品详情】,当前为顺丰
        params.put("type", "SFEXPRESS");
        RetrofitFactory.getInstance().getApiService()
                .getExpress(params)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(kd -> {
                    if ("0".equals(kd.getStatus())) {
                        getView().getSuccess(kd.getResult());
                    } else if ("201".equals(kd.getStatus())) {
                        getView().getFailure("快递单号错误 ");
                    } else if ("203".equals(kd.getStatus())) {
                        getView().getFailure("快递公司不存在 ");
                    } else if ("204".equals(kd.getStatus())) {
                        getView().getFailure("快递公司识别失败 ");
                    } else if ("205".equals(kd.getStatus())) {
                        getView().getFailure("没有信息 ");
                    } else if ("207".equals(kd.getStatus())) {
                        getView().getFailure("IP被限制，IP黑名单 ");
                    }
                }, throwable -> {
                    getView().getFailure(throwable.getMessage());
                });
    }

}
