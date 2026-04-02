package com.sharker.ui.user.activity;

import androidx.fragment.app.FragmentActivity;

import com.sharker.base.BasePresenter;
import com.sharker.bean.BaseEntity;
import com.sharker.bean.user.InviteSite;
import com.sharker.http.CommonSubscriber;
import com.sharker.http.RetrofitFactory;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class InvitePresenter extends BasePresenter<InviteContract.View> implements InviteContract.Presenter {

    public InvitePresenter(InviteContract.View view) {
        super(view);
    }

    @Override
    public void getData(FragmentActivity activity) {
        RetrofitFactory.getInstance().getApiService()
                .getInviteSite()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .as(bindLifecycle(activity))
                .subscribe(new CommonSubscriber<BaseEntity<InviteSite>>() {

                    @Override
                    public void onSuccess(BaseEntity<InviteSite> inviteSiteBaseEntity) {
                        getView().getSuccess(inviteSiteBaseEntity.getResult());
                    }

                    @Override
                    public void onError(int code, String message) {

                    }

                });
    }
}
