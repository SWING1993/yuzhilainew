package com.sharker.ui.interperBook.viewmodel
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

import com.sharker.bean.interpretBook.InterperBookDetails
import com.sharker.viewmodel.MediaItemViewModel

import com.sharker.voice.*
import timber.log.Timber
import java.util.concurrent.TimeUnit

/**
 * [ViewModel] for List and Introduce
 */
class MediaItemTeachViewModel(
    connection: MusicServiceConnection,
    private val observable: Boolean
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
                    "Playable item clicked but neither play nor pause are enabled!" +
                            " (mediaId=$nowPlaying?.id)"
                )
            }
        } else {
            val extras = Bundle().also { it.putLong(PLAYBACK_POSITION_MS, progress) }
            transportControls.playFromMediaId(mediaItemId, extras)
        }
    }






    fun assignPlayData(data: InterperBookDetails) {
        val map = if (data.hasPurchased) {
            data.videoList?.map { item ->
                MediaMetadataCompat.Builder()
                    .from(data, item).build()
            } as ArrayList
        } else {
            arrayListOf<MediaMetadataCompat>(
                MediaMetadataCompat.Builder()
                    .from(data, data.videoList?.get(0)!!).build()
            )
        }
        val transportControls = musicServiceConnection.transportControls
        transportControls.sendCustomAction(DataAssign, Bundle().apply {
            putParcelableArrayList(Key_Data, map)
        })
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
//        const val Genre_ConsultCase = "genre_consult_case"
//        const val Genre_Album = "genre_Album"
        const val Genre_Teach = "genre_Album"

        fun MediaMetadataCompat.Builder.from(
            catalog: InterperBookDetails,
            item: InterperBookDetails.TeachVideo
        ): MediaMetadataCompat.Builder {
            id = item.videoId
            title = item.title
            artist = catalog.lecturer
            album = catalog.interpretId
            duration = TimeUnit.SECONDS.toMillis(item.vodPlayInfo.duration.toLong())
            mediaUri = item.vodPlayInfo.hqPlayUrl ?: ""
            genre = Genre_Teach
            flag =
                if (catalog.hasPurchased || catalog.videoList?.getOrNull(0)?.videoId == item.videoId)
                    MediaBrowser.MediaItem.FLAG_PLAYABLE
                else
                    MediaBrowser.MediaItem.FLAG_BROWSABLE
      //      share = catalog.shareUrl

            // To make things easier for *displaying* these, set the display properties as well.
            val originImageUri = Uri.parse(Constant.DOMAIN_URL.plus(catalog.thumb))
           val imageUri = AlbumArtContentProvider.mapUri(originImageUri)
            displayTitle = item.title
            displaySubtitle = catalog.title
            displayDescription = if (item.vodPlayInfo.mediaType=="video") TYPE_MIXED else TYPE_AUDIO
            displayIconUri = originImageUri.toString()
            albumArtUri = imageUri.toString()
            // Add downloadStatus to force the creation of an "extras" bundle in the resulting
            // MediaMetadataCompat object. This is needed to send accurate metadata to the
            // media session during updates.
            downloadStatus = MediaDescriptionCompat.STATUS_NOT_DOWNLOADED

            // Allow it to be used in the typical builder style.
            return this
        }
        /**
         * Extension method for [MediaMetadataCompat.Builder] to set the fields from [AlbumData]
         */


        fun MediaMetadataCompat.Builder.from(
            catalog: InterperBookDetails.TeachVideo,
        ): MediaMetadataCompat.Builder {
            id = catalog.videoId
            title = catalog.title
//            artist = catalog.caseSubtitle
//            album = catalog.caseId
            duration = TimeUnit.SECONDS.toMillis(catalog.vodPlayInfo.duration.toLong())
            mediaUri = catalog.vodPlayInfo.hqPlayUrl ?: ""
            flag = MediaBrowser.MediaItem.FLAG_PLAYABLE

            genre = Genre_Teach
            //  share = catalog.shareUrl ?: ""
            // To make things easier for *displaying* these, set the display properties as well.
//                 val originImageUri = Uri.parse(Constant.DOMAIN_URL.plus(catalog.)) //封面图
//              val imageUri = AlbumArtContentProvider.mapUri(originImageUri)
            displayTitle = catalog.title
//            displaySubtitle = catalog.caseTitle
//            displayIconUri = originImageUri.toString()
            displayDescription = Genre_Teach
//                 albumArtUri = imageUri.toString()

            // Add downloadStatus to force the creation of an "extras" bundle in the resulting
            // MediaMetadataCompat object. This is needed to send accurate metadata to the
            // media session during updates.
            downloadStatus = MediaDescriptionCompat.STATUS_NOT_DOWNLOADED

            // Allow it to be used in the typical builder style.
            return this
        }
    }
}