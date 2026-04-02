package com.sharker.voice

import androidx.annotation.IntDef

/**
 * 不开启
 */
const val Timing_Close = 0x001

/**
 * 播完本节
 */
const val Timing_Complete = 0x002

/**
 * 30分钟
 */
const val Timing_Thirty = 0x003

/**
 * 60分钟
 */
const val Timing_Sixty = 0x004

/**
 * 倍速值
 */
@Retention(AnnotationRetention.SOURCE)
@IntDef(Timing_Close, Timing_Complete, Timing_Thirty, Timing_Sixty)
annotation class Timing