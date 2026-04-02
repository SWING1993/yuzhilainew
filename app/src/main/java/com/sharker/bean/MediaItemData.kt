package com.sharker.bean

import androidx.recyclerview.widget.DiffUtil

data class MediaItemData(
    val courseId: String,
    val title: String,
    val playable: Int,
) {

    companion object {
        /**
         * Indicates [playbackRes] has changed.
         */
        const val PLAYBACK_RES_CHANGED = 1

        val diffCallback = object : DiffUtil.ItemCallback<MediaItemData>() {
            override fun areItemsTheSame(
                oldItem: MediaItemData,
                newItem: MediaItemData
            ): Boolean = oldItem.courseId == newItem.courseId

            override fun areContentsTheSame(oldItem: MediaItemData, newItem: MediaItemData) =
                oldItem.courseId == newItem.courseId

            override fun getChangePayload(oldItem: MediaItemData, newItem: MediaItemData) =
                if (oldItem.playable != newItem.playable) {
                    PLAYBACK_RES_CHANGED
                } else null
        }
    }
}