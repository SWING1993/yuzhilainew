package com.sharker.http;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.sharker.ui.LoginInActivity;
import com.sharker.util.RxLifecycleUtils;

import org.jetbrains.annotations.NotNull;

import io.reactivex.Single;
import io.reactivex.subjects.PublishSubject;

public class NavigatorFragment extends Fragment {

    private static final String TAG = "NavigatorFragment";

    private PublishSubject<Boolean> resultSubject;
    private PublishSubject<Boolean> cancelSubject;
    private final PublishSubject<Boolean> attachSubject = PublishSubject.create();

    public Single<Boolean> startLoginForResult(FragmentActivity activity) {
        FragmentManager fragmentManager = activity.getSupportFragmentManager();
        Fragment fragment = fragmentManager.findFragmentByTag(TAG);
        if (fragment == null) {
            FragmentTransaction transaction = fragmentManager.beginTransaction();
            transaction.add(this, TAG).commitAllowingStateLoss();
            return startLoginSingle();
        } else {
            return ((NavigatorFragment) fragment).startLoginSingle();
        }
    }

    @Override
    public void onAttach(@NotNull Context context) {
        super.onAttach(context);
        attachSubject.onNext(true);
        attachSubject.onComplete();
    }

    public Single<Boolean> startLoginSingle() {
        resultSubject = PublishSubject.create();
        cancelSubject = PublishSubject.create();
        startLogin();
        return resultSubject
                .takeUntil(cancelSubject)
                .single(false);
    }

    public void startLogin() {
        if (!isAdded()) {
            attachSubject
                    .as(RxLifecycleUtils.bindLifecycle(this))
                    .subscribe(__ -> startLoginForResult());
        } else {
            startLoginForResult();
        }
    }

    private void startLoginForResult() {
        startActivityForResult(new Intent(getContext(), LoginInActivity.class), 1);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK) {
            resultSubject.onNext(true);
            resultSubject.onComplete();
        } else {
            cancelSubject.onNext(true);
            if (getActivity() != null) {
                getActivity().finish();
            }
        }
    }
}