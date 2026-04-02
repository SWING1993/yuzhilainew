package com.common.banner.util

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner

class BannerLifecycleObserverAdapter(
    private val mLifecycleOwner: LifecycleOwner,
    private val mObserver: BannerLifecycleObserver
) : LifecycleEventObserver {

    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        if (event == Lifecycle.Event.ON_START) mObserver.onStart(mLifecycleOwner)
        else if (event == Lifecycle.Event.ON_STOP) mObserver.onStop(mLifecycleOwner)
        else if (event == Lifecycle.Event.ON_DESTROY) mObserver.onDestroy(mLifecycleOwner)
    }
}