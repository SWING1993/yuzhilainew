package com.common

import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

/**
 *  遵循传统 LiveData 所遵循的开发理念，通过唯一可信源分发状态，来方便事件源头的追溯。
 *  对于 “去中心化” 的 Bus 方式,尽量少使用
 */
object FlowBus {
    private val busMap = mutableMapOf<String, EventBus<*>>()

    @Suppress("UNCHECKED_CAST")
    @Synchronized
    fun <T : Any> with(key: String): EventBus<T> {
        var bus = busMap[key]
        if (bus == null) {
            bus = EventBus<T>(key)
            busMap[key] = bus
        }
        return bus as EventBus<T>
    }

    class EventBus<T>(private val key: String) : DefaultLifecycleObserver {
        private val _event = MutableSharedFlow<T>()
        private val event get() = _event.asSharedFlow()

        suspend fun post(data: T) {
            _event.emit(data)
        }

        fun post(scope: CoroutineScope, data: T) {
            scope.launch { post(data) }
        }

        fun register(owner: LifecycleOwner, action: (T) -> Unit) {
            owner.lifecycle.addObserver(this)
            owner.lifecycleScope.launch {
                try {
                    event.collect { action.invoke(it) }
                } catch (e: Exception) {
                    Log.e(this.javaClass.simpleName, key + "---------" + e.message)
                }
            }
        }

        override fun onDestroy(owner: LifecycleOwner) {
            val subscriberCount = _event.subscriptionCount.value
            if (subscriberCount <= 0) busMap.remove(key)
        }
    }
}

