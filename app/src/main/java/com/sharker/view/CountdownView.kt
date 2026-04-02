package com.sharker.view

import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView
import com.sharker.util.DateUtils
import java.lang.ref.WeakReference
import java.util.concurrent.TimeUnit
import kotlin.math.floor

class CountdownView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : AppCompatTextView(context, attrs, defStyleAttr) {
    /**
     * A callback that notifies when the chronometer has incremented on its own.
     */
    fun interface OnCountdownTickListener {
        /**
         * Notification that the chronometer has changed.
         */
        fun onCountdownTick(day: String, hour: String, minute: String, second: String): CharSequence
    }

    private val mTickRunnable by lazy { TickRunnable(this) }
    private var mBase: Long = System.currentTimeMillis()
    private var mOnCountdownTickListener: OnCountdownTickListener? = null

    fun setBaseTimeMills(time: Long) {
        mBase = time
        updateText()
    }

    fun setCountText(listener: OnCountdownTickListener) {
        mOnCountdownTickListener = listener
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        removeCallbacks(mTickRunnable)
    }

    @Synchronized
    private fun updateText() {
        val elapsedSeconds = TimeUnit.MILLISECONDS.toSeconds(mBase - System.currentTimeMillis())
        if (elapsedSeconds < 0) {
            removeCallbacks(mTickRunnable)
            return
        }
        val day = floor(elapsedSeconds.toFloat() / (60 * 60 * 24)).toInt()
        val hour = floor((elapsedSeconds.toFloat() / (60 * 60)) % 24).toInt()
        val minute = floor((elapsedSeconds.toFloat() / 60 ) % 60).toInt()
        val second = floor(elapsedSeconds.toFloat() % 60).toInt()
        val dayStr = DateUtils.formatTime(day)
        val hourStr = DateUtils.formatTime(hour)
        val minuteStr = DateUtils.formatTime(minute)
        val secondStr = DateUtils.formatTime(second)
        val content = mOnCountdownTickListener?.onCountdownTick(dayStr, hourStr, minuteStr, secondStr)
            ?: (dayStr + hourStr + minuteStr + secondStr)
        text = content
        if (elapsedSeconds != 0L) {
            postDelayed(mTickRunnable, 1000)
        } else {
            removeCallbacks(mTickRunnable)
        }
    }

    private inner class TickRunnable(downView: CountdownView) : Runnable {
        private val downRef = WeakReference(downView)
        override fun run() {
            downRef.get()?.updateText()
        }
    }

    override fun getAccessibilityClassName(): CharSequence {
        return CountdownView::class.java.name
    }
}