package com.sharker.base;


import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.LayoutRes;
import androidx.annotation.MainThread;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;

import butterknife.ButterKnife;
import butterknife.Unbinder;

/**
 * Created by Wanghg
 * on 2019/6/13
 */
public abstract class BaseFragment extends Fragment {
    private View rootView;
    private Unbinder unbinder;
    public FragmentActivity supportActivity;

    @MainThread
    public abstract @LayoutRes
    int layout();

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        supportActivity = (FragmentActivity) context;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        rootView = inflater.inflate(layout(), container, false);
        return rootView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        unbinder = ButterKnife.bind(this, rootView);
        init();
    }

    @Override
    public void onDestroyView() {
        unbinder.unbind();
        super.onDestroyView();
    }

    @Override
    public void onDestroy() {
        dismissLoading();
        this.rootView = null;
        super.onDestroy();
    }

    @MainThread
    protected abstract void init();

    public void showLoading() {

    }

    public void dismissLoading() {

    }

}
