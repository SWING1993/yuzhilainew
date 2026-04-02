package com.sharker.ui.user.activity;

import android.text.TextUtils;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;
import com.sharker.http.RetrofitFactory;
import com.sharker.http.ServerRefusedException;
import com.sharker.util.DateUtils;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class InviteRecordPresenter extends BasePresenter<InviteRecordContract.View> implements InviteRecordContract.Presenter {

    public InviteRecordPresenter(InviteRecordContract.View view) {
        super(view);
    }

    @Override
    public void getData(Fragment fragment, int pageNo, int PageSize, String start, String end, String phone) {
        RetrofitFactory.getInstance().getApiService()
                .getInviteRecord(pageNo, PageSize, phone, start, end)
                .compose(handleGlobalError(fragment.getActivity()))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(fragment))
                .subscribe(listBaseEntity -> {
                    getView().getSuccess(listBaseEntity.getResult());
                }, throwable -> {
                    if (throwable instanceof ServerRefusedException) {
                        getView().getFailure(0, throwable.getMessage());
                    } else {
                        getView().getFailure(-1, throwable.getMessage());
                    }
                });
    }

    @Override
    public void getData(FragmentActivity activity, int pageNo, int PageSize) {
        RetrofitFactory.getInstance().getApiService()
                .getInviteRecord(pageNo, PageSize, null, null, null)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .compose(handleGlobalError(activity))
                .as(bindLifecycle(activity))
                .subscribe(listBaseEntity -> getView().getSuccess(listBaseEntity.getResult()),
                        throwable -> {
                            if (throwable instanceof ServerRefusedException) {
                                getView().getFailure(0, throwable.getMessage());
                            } else {
                                getView().getFailure(-1, throwable.getMessage());
                            }
                        });
    }

    private boolean filterVip(String current, String cardType) {
        return "-1".equals(cardType) || TextUtils.equals(cardType, current);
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
