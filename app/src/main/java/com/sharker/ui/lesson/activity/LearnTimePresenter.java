package com.sharker.ui.lesson.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;
import com.sharker.bean.BaseEntity;
import com.sharker.bean.course.Rank;
import com.sharker.http.CommonSubscriber;
import com.sharker.http.RetrofitFactory;

import java.util.List;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class LearnTimePresenter extends BasePresenter<LearnTimeContract.View> implements LearnTimeContract.Presenter {

    LearnTimePresenter(LearnTimeContract.View view) {
        super(view);
    }

    @Override
    public void getRankData(FragmentActivity activity, int albumType) {
        RetrofitFactory.getInstance().getApiService()
                .getStay(albumType)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(new CommonSubscriber<BaseEntity<List<Rank>>>() {
                    @Override
                    public void onSuccess(BaseEntity<List<Rank>> listBaseEntity) {
                        getView().getDataSuccess(listBaseEntity.getResult());
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().getDataFailure(code, message);
                    }
                });
    }
}
