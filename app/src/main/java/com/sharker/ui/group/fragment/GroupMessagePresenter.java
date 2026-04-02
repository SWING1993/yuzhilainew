package com.sharker.ui.group.fragment;

import androidx.fragment.app.Fragment;

import com.sharker.base.BasePresenter;
import com.sharker.bean.BaseEntity;
import com.sharker.bean.group.GroupMessage;
import com.sharker.http.CommonSubscriber;
import com.sharker.http.RetrofitFactory;

import java.util.List;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class GroupMessagePresenter extends BasePresenter<GroupMessageContract.View> implements GroupMessageContract.Presenter {

    public GroupMessagePresenter(GroupMessageContract.View view) {
        super(view);
    }

    @Override
    public void getGroupMessage(Fragment fragment, int groupId) {
        RetrofitFactory.getInstance().getApiService()
                .groupMessage(groupId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(fragment))
                .subscribe(new CommonSubscriber<BaseEntity<List<GroupMessage>>>() {
                    @Override
                    public void onSuccess(BaseEntity<List<GroupMessage>> listBaseEntity) {
                        getView().getSuccess(listBaseEntity.getResult());
                    }

                    @Override
                    public void onError(int code, String message) {
                        getView().getFailure(code, message);
                    }
                });
    }
}
