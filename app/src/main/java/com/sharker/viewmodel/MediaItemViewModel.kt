package com.sharker.viewmodel

import android.media.browse.MediaBrowser
import android.net.Uri
import android.os.Bundle
import android.support.v4.media.MediaDescriptionCompat
import android.support.v4.media.MediaMetadataCompat
import android.support.v4.media.session.PlaybackStateCompat
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModel
import com.sharker.app.Constant
import com.sharker.bean.AlbumData
import com.sharker.bean.ConsultCaseData
import com.sharker.bean.CourseData
import com.sharker.bean.LiveItem
import com.sharker.bean.ReplayList
import com.sharker.bean.user.TeachInfo
import com.sharker.voice.*
import timber.log.Timber
import java.util.concurrent.TimeUnit

/**
 * [ViewModel] for List and Introduce
 */
class MediaItemViewModel(
    connection: MusicServiceConnection, private val observable: Boolean
) : ViewModel() {
    class MediaPlayItem(
        val mediaId: String?,
        val playTitle: String?,
        val playLecturer: String?,
        val albumCover: Uri?,
    )

    private val _mediaItem = MutableLiveData<MediaPlayItem>()
    val mediaItem: LiveData<MediaPlayItem> = _mediaItem

    private val _mediaPlayState = MutableLiveData<PlaybackStateCompat>()
    val mediaPlayState: LiveData<PlaybackStateCompat> = _mediaPlayState

    private val mediaMetadataObserver = Observer<MediaMetadataCompat> { mediaMetadata ->
        if (mediaMetadata.duration != 0L && mediaMetadata.id != null) {
            val nowPlayingMetadata = MediaPlayItem(
                mediaMetadata.id,
                mediaMetadata.title,
                mediaMetadata.artist,
                mediaMetadata.displayIconUri
            )
            _mediaItem.postValue(nowPlayingMetadata)
        }
    }

    private val mediaPlayStateObserver = Observer<PlaybackStateCompat> { state ->
        _mediaPlayState.postValue(state)
    }

    private val musicServiceConnection = connection.also {
        it.nowPlaying.observeForever(mediaMetadataObserver)
        it.playbackState.observeForever(mediaPlayStateObserver)
    }

    fun togglePlay(mediaItemId: String?, progress: Long = 0) {
        val nowPlaying = musicServiceConnection.nowPlaying.value
        val transportControls = musicServiceConnection.transportControls
        val isPrepared = musicServiceConnection.playbackState.value?.isPrepared ?: false
        if (isPrepared && mediaItemId == nowPlaying?.id) {
            val playbackState = mediaPlayState.value ?: EMPTY_PLAYBACK_STATE
            when {
                playbackState.isPlaying -> transportControls.pause()
                playbackState.isPlayEnabled -> transportControls.play()
                else -> Timber.w(
                    "Playable item clicked but neither play nor pause are enabled!" + " (mediaId=$nowPlaying?.id)"
                )
            }
        } else {
            val extras = Bundle().also { it.putLong(PLAYBACK_POSITION_MS, progress) }
            transportControls.playFromMediaId(mediaItemId, extras)
        }
    }

    fun assignPlayData(data: AlbumData) {
        val map = if (data.accessPermission) {
            data.courseList.map { item ->
                MediaMetadataCompat.Builder().from(data, item).build()
            } as ArrayList
        } else {
            arrayListOf<MediaMetadataCompat>(
                MediaMetadataCompat.Builder().from(data, data.courseList[0]).build()
            )
        }
        val transportControls = musicServiceConnection.transportControls
        transportControls.sendCustomAction(DataAssign, Bundle().apply {
            putParcelableArrayList(Key_Data, map)
        })
    }

    fun assignPlayData(data: ConsultCaseData) {
        val map = arrayListOf<MediaMetadataCompat>(
            MediaMetadataCompat.Builder().from(data).build()
        )
        map.forEach { it.description.extras?.putAll(it.bundle) }
        val transportControls = musicServiceConnection.transportControls
        transportControls.sendCustomAction(DataAssign, Bundle().apply {
            putParcelableArrayList(Key_Data, map)
        })
    }
    fun assignPlayData(data: TeachInfo) {
        val map = arrayListOf<MediaMetadataCompat>(
            MediaMetadataCompat.Builder().from(data).build()
        )
        map.forEach { it.description.extras?.putAll(it.bundle) }
        val transportControls = musicServiceConnection.transportControls
        transportControls.sendCustomAction(DataAssign, Bundle().apply {
            putParcelableArrayList(Key_Data, map)
        })
    }
    fun assignPlayData(data: LiveItem) {
        for (i in data.replayList?.indices!!) {
            val map = data.replayList?.map { item ->
                MediaMetadataCompat.Builder().from(data, item).build()
            } as ArrayList
            //    map.forEach { it.description.extras?.putAll(it.bundle) }
            val transportControls = musicServiceConnection.transportControls
            transportControls.sendCustomAction(DataAssign, Bundle().apply {
                putParcelableArrayList(Key_Data, map)
            })
        }
    }


    fun stop() {
        try {
            musicServiceConnection.transportControls.stop()
        } catch (e: Exception) {
            Timber.e(e)
        }
    }

    override fun onCleared() {
        super.onCleared()
        // Remove the permanent observers from the MusicServiceConnection.
        musicServiceConnection.nowPlaying.removeObserver(mediaMetadataObserver)
        musicServiceConnection.playbackState.removeObserver(mediaPlayStateObserver)
    }

    companion object {
        /**音频课程 ,课程音频，咨询案例音频*/
        const val TYPE_AUDIO = "audio_only"
        const val TYPE_MIXED = "audio_video_both"
        const val Genre_ConsultCase = "genre_consult_case"
        const val Genre_Album = "genre_Album"
        const val Genre_Week = "genre_Week"

        /**
         * Extension method for [MediaMetadataCompat.Builder] to set the fields from [AlbumData]
         */
        fun MediaMetadataCompat.Builder.from(
            catalog: AlbumData, item: CourseData
        ): MediaMetadataCompat.Builder {
            id = item.courseId
            title = item.courseTitle
            artist = catalog.lecturerName
            album = catalog.albumId
            duration = TimeUnit.SECONDS.toMillis(item.vodPlayInfo.duration.toLong())
            mediaUri = item.vodPlayInfo.hqPlayUrl ?: ""
            genre = Genre_Album
            flag =
                if (catalog.accessPermission || catalog.courseList.getOrNull(0)?.courseId == item.courseId) MediaBrowser.MediaItem.FLAG_PLAYABLE
                else MediaBrowser.MediaItem.FLAG_BROWSABLE
            share = catalog.shareUrl

            // To make things easier for *displaying* these, set the display properties as well.
            val originImageUri = Uri.parse(Constant.DOMAIN_URL.plus(catalog.albumMediaCover))
            val imageUri = AlbumArtContentProvider.mapUri(originImageUri)
            displayTitle = item.courseTitle
            displaySubtitle = catalog.albumTitle
            displayDescription = if (catalog.isMixed()) TYPE_MIXED else TYPE_AUDIO
            displayIconUri = originImageUri.toString()
            albumArtUri = imageUri.toString()

            // Add downloadStatus to force the creation of an "extras" bundle in the resulting
            // MediaMetadataCompat object. This is needed to send accurate metadata to the
            // media session during updates.
            downloadStatus = MediaDescriptionCompat.STATUS_NOT_DOWNLOADED

            // Allow it to be used in the typical builder style.
            return this
        }

        fun MediaMetadataCompat.Builder.from(
            catalog: ConsultCaseData,
        ): MediaMetadataCompat.Builder {
            println("gggggggggggggggggggggghhhh"+catalog)
            println("ggggggggggggggggggggggbbbbbb"+catalog.caseId)
            println("ggggggggggggggggggggggbbbbbbaa"+catalog.vodPlayInfo.hqPlayUrl ?: "")
            id = catalog.caseId
            title = catalog.caseTitle
            artist = catalog.caseSubtitle
            album = catalog.caseId
            duration = TimeUnit.SECONDS.toMillis(catalog.vodPlayInfo.duration.toLong())
            mediaUri = catalog.vodPlayInfo.hqPlayUrl ?: ""
            flag = MediaBrowser.MediaItem.FLAG_PLAYABLE

            genre = Genre_ConsultCase
            share = catalog.shareUrl ?: ""
            // To make things easier for *displaying* these, set the display properties as well.
            val originImageUri = Uri.parse(Constant.DOMAIN_URL.plus(catalog.caseCover))
            val imageUri = AlbumArtContentProvider.mapUri(originImageUri)
            displayTitle = catalog.caseSubtitle
            displaySubtitle = catalog.caseTitle
            displayIconUri = originImageUri.toString()
            displayDescription = TYPE_MIXED
            albumArtUri = imageUri.toString()

            // Add downloadStatus to force the creation of an "extras" bundle in the resulting
            // MediaMetadataCompat object. This is needed to send accurate metadata to the
            // media session during updates.
            downloadStatus = MediaDescriptionCompat.STATUS_NOT_DOWNLOADED

            // Allow it to be used in the typical builder style.
            return this
        }
        fun MediaMetadataCompat.Builder.from(
            catalog: TeachInfo,
        ): MediaMetadataCompat.Builder {
            id = catalog.id.toString()
            title = catalog.title
            artist = catalog.title
            album = catalog.id.toString()
            duration = TimeUnit.SECONDS.toMillis(catalog.vodPlayInfo.duration.toLong())
            mediaUri = catalog.vodPlayInfo.hqPlayUrl ?: ""
            flag = MediaBrowser.MediaItem.FLAG_PLAYABLE

            genre = Genre_ConsultCase
            share =  ""
            // To make things easier for *displaying* these, set the display properties as well.
                val originImageUri = Uri.parse(Constant.DOMAIN_URL.plus("public/case/cover/f96457751ecd40d7b5d019f9ffe19af8.png?updateTime=20230515151739"))
            val imageUri = AlbumArtContentProvider.mapUri(originImageUri)
            displayTitle = catalog.title
            displaySubtitle = catalog.title
            displayIconUri = originImageUri.toString()
            displayDescription = TYPE_MIXED
            albumArtUri = imageUri.toString()

            // Add downloadStatus to force the creation of an "extras" bundle in the resulting
            // MediaMetadataCompat object. This is needed to send accurate metadata to the
            // media session during updates.
            downloadStatus = MediaDescriptionCompat.STATUS_NOT_DOWNLOADED

            // Allow it to be used in the typical builder style.
            return this
        }
        //直播课转音频
        fun MediaMetadataCompat.Builder.from(
            catalog: LiveItem, item: ReplayList
        ): MediaMetadataCompat.Builder {

            id = item.audioId
            title = item.audioTitle
            album = catalog.liveId
            duration = TimeUnit.SECONDS.toMillis(item?.duration?.toLong() ?: 0)
            mediaUri = item?.hqPlayUrl ?: ""
            genre = Genre_Week
            flag = MediaBrowser.MediaItem.FLAG_PLAYABLE


            share = catalog.liveShareUrl ?: ""
            // To make things easier for *displaying* these, set the display properties as well.
            val originImageUri = Uri.parse(Constant.DOMAIN_URL.plus(catalog.liveCoverImg))
            val imageUri = AlbumArtContentProvider.mapUri(originImageUri)
            displayTitle = item.audioTitle
            displaySubtitle = catalog.liveTitle
            displayIconUri = originImageUri.toString()
            displayDescription = TYPE_MIXED
            albumArtUri = imageUri.toString()

            // Add downloadStatus to force the creation of an "extras" bundle in the resulting
            // MediaMetadataCompat object. This is needed to send accurate metadata to the
            // media session during updates.
            downloadStatus = MediaDescriptionCompat.STATUS_NOT_DOWNLOADED

            // Allow it to be used in the typical builder style.
            return this
        }

    }
}