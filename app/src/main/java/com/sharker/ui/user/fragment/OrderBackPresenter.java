package com.sharker.ui.user.fragment;

import android.text.TextUtils;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;
import com.sharker.bean.user.Order;
import com.sharker.http.RetrofitFactory;
import com.sharker.http.ServerRefusedException;
import com.sharker.util.DateUtils;

import java.util.ArrayList;
import java.util.List;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class OrderBackPresenter extends BasePresenter<OrderBackContract.View> implements OrderBackContract.Presenter {

    public OrderBackPresenter(OrderBackContract.View view) {
        super(view);
    }

    @Override
    public void getOrderBack(Fragment fragment, String orderType,
                             String cardType, String start, String end, String phone) {
        RetrofitFactory.getInstance().getApiService()
                .listByOldUser()
                .compose(handleGlobalError(fragment.getActivity()))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(fragment))
                .subscribe(baseEntity -> {
                            List<Order> records = new ArrayList<>();
                            for (Order order : baseEntity.getResult()) {
                                if (filterOrder(String.valueOf(order.getProductType()), orderType) &&
                                        filterVip(order.getProductId(), cardType) &&
                                        filterPhone(order.getUser().getUserTel(), phone) &&
                                        filterTime(order.getOrderCreateTime(), start, end)) {
                                    records.add(order);
                                }
                            }
                            getView().getSuccess(records);
                        },
                        throwable -> {
                            if (throwable instanceof ServerRefusedException) {
                                getView().getFailure(0, throwable.getMessage());
                            } else {
                                getView().getFailure(-1, throwable.getMessage());
                            }
                        });
    }

    @Override
    public void getOrderBack(FragmentActivity activity, String newUserId, int productType) {
        RetrofitFactory.getInstance().getApiService()
                .listByType(newUserId, productType)
                .compose(handleGlobalError(activity))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(baseEntity -> getView().getSuccess(baseEntity.getResult()),
                        throwable -> {
                            if (throwable instanceof ServerRefusedException) {
                                getView().getFailure(0, throwable.getMessage());
                            } else {
                                getView().getFailure(-1, throwable.getMessage());
                            }
                        });
    }

    /**
     * @param orderType 1（年卡）,2（书籍）,3，4（直播）三个取值
     * @param current   当前订单类型
     */
    private boolean filterOrder(String current, String orderType) {
        return ("4".equals(current) && "3".equals(orderType)) || TextUtils.equals(current, orderType);
    }

    /**
     * @param cardType 0（全部），1（技能），2（大年卡）
     * @param current  当前年卡类型
     */
    private boolean filterVip(String current, String cardType) {
        return cardType.equals("-1") || cardType.equals(current);
    }

    private boolean filterTime(String current, String start, String end) {
        return TextUtils.isEmpty(start)
                || TextUtils.isEmpty(end)
                || DateUtils.belongCalendar(DateUtils.toDate(current),
                DateUtils.toDate2(start),
                DateUtils.toDate2(end));
    }

    private boolean filterPhone(String current, String input) {
        return TextUtils.isEmpty(input) || TextUtils.equals(input, current);
    }
}
