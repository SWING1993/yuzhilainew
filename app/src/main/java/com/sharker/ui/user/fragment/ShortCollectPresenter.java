package com.sharker.ui.user.fragment;

import androidx.fragment.app.Fragment;

import com.sharker.base.BasePresenter;
import com.sharker.bean.BaseEntity;
import com.sharker.bean.PageData;
import com.sharker.bean.ShortCourseData;
import com.sharker.http.CommonSubscriber;
import com.sharker.http.RetrofitFactory;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class ShortCollectPresenter extends BasePresenter<ShortCollectContract.View> implements ShortCollectContract.Presenter {

    public ShortCollectPresenter(ShortCollectContract.View view) {
        super(view);
    }

    @Override
    public void getCollect(Fragment fragment) {
        RetrofitFactory.getInstance().getApiService()
                .getShortCollectList()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(fragment))
                .subscribe(new CommonSubscriber<BaseEntity<PageData<ShortCourseData>>>() {
                    @Override
                    public void onSuccess(BaseEntity<PageData<ShortCourseData>> pageDataBaseEntity) {
                        getView().getDataSuccess(pageDataBaseEntity.getResult().getRecords());
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().getDataFailure(code, message);
                    }
                });
    }

    @Override
    public void collect(Fragment fragment, int albumId, int position) {
        RetrofitFactory.getInstance().getApiService()
                .collectShortVideo(albumId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(fragment))
                .subscribe(new CommonSubscriber<BaseEntity>() {
                    @Override
                    public void onSuccess(BaseEntity entity) {
                        getView().collectSuccess(entity.getMsg(), position);
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().collectFail(message);
                    }
                });
    }
}
