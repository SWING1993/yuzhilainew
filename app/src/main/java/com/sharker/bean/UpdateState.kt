package com.sharker.bean

import androidx.annotation.IntDef

/**
 * @description:
 * @author:  79120
 * @date :   2021/12/3 16:31
 */
class UpdateState(@State var state: Int = None) {
    var progress: Long = 0L
    var max: Long = 100L

    constructor(value1: Long, value2: Long) : this(Flushing) {
        this.progress = value1
        this.max = value2
    }

    companion object {
        const val Started = -2
        const val Flushing = -1
        const val None = 0
        const val Finished = 1
        const val Failed = 2
    }

    @IntDef(Started, Flushing, None, Finished, Failed)
    @Retention(AnnotationRetention.SOURCE)
    annotation class State
}