package com.sharker.bean

import android.os.Parcelable
import android.support.v4.media.MediaMetadataCompat
import kotlinx.parcelize.Parcelize

@Parcelize
class AudioData(
    var id: String,
    var title: String,
    var subtitle: String,
    var albumId: String,
    var artist: String,
    var genre: String,
    var source: List<MediaMetadataCompat>,
    var image: String,
    var mediaType: String,
    var duration: Long = -1
) : Parcelable