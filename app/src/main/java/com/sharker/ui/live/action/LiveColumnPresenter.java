package com.sharker.ui.live.action;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;
import com.sharker.bean.BaseEntity;
import com.sharker.bean.LiveColumnData;
import com.sharker.http.CommonSubscriber;
import com.sharker.http.RetrofitFactory;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class LiveColumnPresenter extends BasePresenter<LiveColumnContract.View> implements LiveColumnContract.Presenter {

    public LiveColumnPresenter(LiveColumnContract.View view) {
        super(view);
    }

    @Override
    public void getColumnInfo(FragmentActivity activity, String columnId) {
        RetrofitFactory.getInstance().getApiService()
                .getColumnInfo(columnId)
                .compose(handleGlobalError(activity))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(new CommonSubscriber<BaseEntity<LiveColumnData>>() {
                    @Override
                    public void onSuccess(BaseEntity<LiveColumnData> liveColumnBaseEntity) {
                        getView().getColumnSuccess(liveColumnBaseEntity.getResult(), null);
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().getColumnFailure(message);
                    }
                });
    }

    @Override
    public void getColumnInfo(Fragment fragment, String columnId) {
        RetrofitFactory.getInstance().getApiService()
                .getColumnInfo(columnId)
                .compose(handleGlobalError(fragment.getActivity()))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(fragment))
                .subscribe(new CommonSubscriber<BaseEntity<LiveColumnData>>() {
                    @Override
                    public void onSuccess(BaseEntity<LiveColumnData> liveColumnBaseEntity) {
                        getView().getColumnSuccess(liveColumnBaseEntity.getResult(), null);
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().getColumnFailure(message);
                    }
                });
    }

    @Override
    public void getColumnInfo(FragmentActivity activity, String columnId, String liveId) {
        RetrofitFactory.getInstance().getApiService()
                .getColumnInfo(columnId)
                .compose(handleGlobalError(activity))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(new CommonSubscriber<BaseEntity<LiveColumnData>>() {
                    @Override
                    public void onSuccess(BaseEntity<LiveColumnData> liveColumnBaseEntity) {
                        getView().getColumnSuccess(liveColumnBaseEntity.getResult(), liveId);
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().getColumnFailure(message);
                    }
                });
    }
}
