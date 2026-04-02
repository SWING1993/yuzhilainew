package com.sharker.ui.group.activity;

import androidx.collection.ArrayMap;
import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;
import com.sharker.bean.BaseEntity;
import com.sharker.http.CommonSubscriber;
import com.sharker.http.RetrofitFactory;

import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class GroupPresenter extends BasePresenter<GroupContract.View> implements GroupContract.Presenter {

    GroupPresenter(GroupContract.View view) {
        super(view);
    }

    @Override
    public void newGroup(FragmentActivity activity, String groupName, String groupAvatar, String[] ids) {
//        Map<String, Object> map = new ArrayMap<>();
//        map.put("groupName", groupName);
//        map.put("groupAvatar", groupAvatar);
//        map.put("newGroupMemberIds", ids);
//        RetrofitFactory.getInstance().getApiService()
//                .newGroup(map)
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .as(bindLifecycle(activity))
//                .subscribe(new CommonSubscriber<BaseEntity>() {
//                    @Override
//                    public void onSuccess(BaseEntity entity) {
//                        getView().newSuccess();
//                    }
//
//                    @Override
//                    public void onError(int code, String message) {
//                        getView().newFail(message);
//                    }
//                });
    }

//    @Override
//    public void editGroup(String groupId, String groupName, String groupAvatar) {
//        Map<String, Object> map = new HashMap<>(3);
//        map.put("groupId", groupId);
//        map.put("groupName", groupName);
//        map.put("groupAvatar", groupAvatar);
//        RetrofitFactory.getInstance().getApiService()
//                .editAddress(map)
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .as(bindLifecycle())
//                .subscribe(new CommonSubscriber<BaseBean>() {
//                    @Override
//                    protected void onSuccess(BaseBean obj) {
//                        getView().editSuccess();
//                    }
//
//                    @Override
//                    public void onFail(BaseBean bean) {
//                        getView().editFail(bean.getMsg());
//                    }
//                });
//    }

}
