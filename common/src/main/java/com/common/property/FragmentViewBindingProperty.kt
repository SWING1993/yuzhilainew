package com.common.property

import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.annotation.MainThread
import androidx.fragment.app.Fragment
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.viewbinding.ViewBinding
import java.lang.ref.WeakReference
import kotlin.properties.ReadOnlyProperty
import kotlin.reflect.KProperty

/**
 * @description:
 * @author:  79120
 * @date :   2021/9/2 15:50
 */
open class FragmentViewBindingProperty<in F : Fragment, out VB : ViewBinding>(
    private val bind: (F) -> VB,
) : ReadOnlyProperty<F, VB> {
    private var viewBinding: VB? = null

    @MainThread
    override fun getValue(thisRef: F, property: KProperty<*>): VB {
        // Already bound
        this.viewBinding?.let { return it }
        val lifecycle = getLifecycleOwner(thisRef).lifecycle
        val viewBinding = bind(thisRef)
        if (lifecycle.currentState == Lifecycle.State.DESTROYED) {
            Log.w(
                "TAG",
                "Access to viewBinding after Lifecycle is destroyed or hasn't created yet. The instance of viewBinding will be not cached."
            )
            // We can access to ViewBinding after Fragment.onDestroyView(), but don't save it to prevent memory leak
        } else {
            lifecycle.addObserver(ClearObservable(this))
            this.viewBinding = viewBinding
        }
        return viewBinding
    }

    @MainThread
    private fun clear() {
        viewBinding = null
    }

    open fun getLifecycleOwner(thisRef: F): LifecycleOwner {
        return try {
            thisRef.viewLifecycleOwner
        } catch (ignored: IllegalStateException) {
            error("Fragment doesn't have view associated with it or the view has been destroyed")
        }
    }

    private inner class ClearObservable(property: FragmentViewBindingProperty<*, *>) :
        DefaultLifecycleObserver {
        private val mainHandler = Handler(Looper.getMainLooper())
        private val ref = WeakReference(property)

        @MainThread
        override fun onDestroy(owner: LifecycleOwner) {
            owner.lifecycle.removeObserver(this)
            mainHandler.post { ref.get()?.clear() }
        }
    }
}