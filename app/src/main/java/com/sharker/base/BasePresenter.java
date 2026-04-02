package com.sharker.base;

import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.LifecycleOwner;

import com.sharker.bean.BaseEntity;
import com.sharker.http.GlobalErrorTransformer;
import com.sharker.http.RxExceptionUtils;
import com.sharker.util.RxLifecycleUtils;
import com.uber.autodispose.AutoDisposeConverter;

/**
 * Created by Wanghg
 * on 2019/6/13
 */
public class BasePresenter<V> {
    protected V view;

    public BasePresenter(V view) {
        this.view = view;
    }

    /**
     * 解除绑定view，一般在onDestroy中调用
     */
    public void detach() {
        this.view = null;
    }

    public V getView() {
        return view;
    }

    protected <T> AutoDisposeConverter<T> bindLifecycle(LifecycleOwner lifecycleOwner) {
        if (null == lifecycleOwner)
            throw new NullPointerException("lifecycleOwner == null");
        return RxLifecycleUtils.bindLifecycle(lifecycleOwner);
    }

    protected <B extends BaseEntity> GlobalErrorTransformer<B> handleGlobalError(FragmentActivity activity) {
        if (null == activity)
            throw new NullPointerException("activity == null");
        return RxExceptionUtils.handleGlobalError(activity);
    }

}
