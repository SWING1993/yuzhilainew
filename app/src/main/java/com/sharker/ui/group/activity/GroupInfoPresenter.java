package com.sharker.ui.group.activity;

import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;

public class GroupInfoPresenter extends BasePresenter<GroupInfoContract.View> implements GroupInfoContract.Presenter {

    GroupInfoPresenter(GroupInfoContract.View view) {
        super(view);
    }

    @Override
    public void getGroupInfo(FragmentActivity activity, int groupId) {
//        RetrofitFactory.getInstance().getApiService()
//                .groupInfo(groupId)
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .as(bindLifecycle(activity))
//                .subscribe(new CommonSubscriber<BaseEntity<GroupDetail>>() {
//                    @Override
//                    public void onSuccess(BaseEntity<GroupDetail> groupDetailBaseEntity) {
//                        getView().getSuccess(groupDetailBaseEntity.getResult());
//                    }
//
//                    @Override
//                    public void onError(int code, String message) {
//                        getView().getFail();
//                    }
//                });
    }

    @Override
    public void add(FragmentActivity activity, int groupId, String newGroupMemberTel) {
//        Map<String, Object> map = new ArrayMap<>();
//        map.put("groupId", groupId);
//        map.put("newGroupMemberTel", newGroupMemberTel);
//        RetrofitFactory.getInstance().getApiService()
//                .groupAdd(map)
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .as(bindLifecycle(activity))
//                .subscribe(new CommonSubscriber<BaseEntity>() {
//                    @Override
//                    public void onSuccess(BaseEntity entity) {
//                        getView().addSuccess();
//                    }
//
//                    @Override
//                    public void onError(int code, String message) {
//                        getView().addFail(message);
//                    }
//
//                });
    }

    @Override
    public void quit(FragmentActivity activity, int groupId, @Nullable String groupMemberId) {
//        Map<String, Object> map = new ArrayMap<>();
//        map.put("groupId", groupId);
//        if (groupMemberId != null) {
//            map.put("groupMemberId", groupMemberId);
//        }
//        RetrofitFactory.getInstance().getApiService()
//                .groupQuit(map)
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .as(bindLifecycle(activity))
//                .subscribe(new CommonSubscriber<BaseEntity>() {
//                    @Override
//                    public void onSuccess(BaseEntity entity) {
//                        getView().quitSuccess(groupMemberId);
//                    }
//
//                    @Override
//                    public void onError(int code, String message) {
//
//                    }
//                });
    }
}
