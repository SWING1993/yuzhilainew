package com.sharker.ui.group.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;

public class GroupListPresenter extends BasePresenter<GroupListContract.View> implements GroupListContract.Presenter {

    GroupListPresenter(GroupListContract.View view) {
        super(view);
    }

    @Override
    public void getGroup(FragmentActivity activity) {
//        RetrofitFactory.getInstance().getApiService()
//                .getGroupList()
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .as(bindLifecycle(activity))
//                .subscribe(new CommonSubscriber<BaseEntity<List<Group>>>() {
//                    @Override
//                    public void onSuccess(BaseEntity<List<Group>> listBaseEntity) {
//                        getView().getSuccess(listBaseEntity.getResult());
//                    }
//
//                    @Override
//                    public void onError(int code, String message) {
//
//                    }
//                });
    }
}
