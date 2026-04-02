package com.sharker.ui.group.fragment;

import android.util.ArrayMap;

import androidx.fragment.app.Fragment;

import com.sharker.base.BasePresenter;
import com.sharker.bean.BaseEntity;
import com.sharker.bean.group.ApplyGroup;
import com.sharker.http.CommonSubscriber;
import com.sharker.http.RetrofitFactory;

import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class ApplyGroupPresenter extends BasePresenter<ApplyGroupContract.View> implements ApplyGroupContract.Presenter {

    public ApplyGroupPresenter(ApplyGroupContract.View view) {
        super(view);
    }

    @Override
    public void getGroupApply(Fragment fragment, int groupId) {
        RetrofitFactory.getInstance().getApiService()
                .groupReviewList(groupId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(fragment))
                .subscribe(new CommonSubscriber<BaseEntity<List<ApplyGroup>>>() {
                    @Override
                    public void onSuccess(BaseEntity<List<ApplyGroup>> listBaseEntity) {
                        getView().getSuccess(listBaseEntity.getResult());
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().getFailure(code, message);
                    }
                });
    }

    @Override
    public void apply(Fragment fragment, int groupId, String groupMemberId, int groupMemberStatus, int position) {
        Map<String, Object> map = new ArrayMap<>();
        map.put("groupId", groupId);
        map.put("groupMemberId", groupMemberId);
        map.put("groupMemberStatus", groupMemberStatus);
        RetrofitFactory.getInstance().getApiService()
                .groupReview(map)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(fragment))
                .subscribe(new CommonSubscriber<BaseEntity>() {
                    @Override
                    public void onSuccess(BaseEntity entity) {
                        getView().applySuccess(position);
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().applyFail();
                    }
                });
    }
}
