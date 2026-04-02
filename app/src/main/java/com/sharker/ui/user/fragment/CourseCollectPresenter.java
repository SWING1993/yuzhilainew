package com.sharker.ui.user.fragment;

import androidx.fragment.app.Fragment;

import com.sharker.base.BasePresenter;
import com.sharker.bean.AlbumData;
import com.sharker.bean.BaseEntity;
import com.sharker.bean.PageData;
import com.sharker.http.CommonSubscriber;
import com.sharker.http.RetrofitFactory;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class CourseCollectPresenter extends BasePresenter<CourseCollectContract.View> implements CourseCollectContract.Presenter {

    public CourseCollectPresenter(CourseCollectContract.View view) {
        super(view);
    }

    @Override
    public void getCollect(Fragment fragment, int pageNo, int pageSize) {
        RetrofitFactory.getInstance().getApiService()
                .getCollect(pageNo, pageSize)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(fragment))
                .subscribe(new CommonSubscriber<BaseEntity<PageData<AlbumData>>>() {

                    @Override
                    public void onSuccess(BaseEntity<PageData<AlbumData>> pageDataBaseEntity) {
                        getView().getDataSuccess(pageDataBaseEntity.getResult().getRecords());
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().getDataFailure(code, message);
                    }
                });
    }
}
