package com.sharker.viewmodel

import android.icu.text.CaseMap.Title
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.support.v4.media.MediaMetadataCompat
import android.support.v4.media.session.PlaybackStateCompat
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModel
import com.sharker.R
import com.sharker.bean.MediaItemData
import com.sharker.voice.*
import timber.log.Timber

class AudioBrowseViewModel(connection: MusicServiceConnection) : ViewModel() {

    data class NowPlayingMetadata(
        val id: String,
        val albumArtUri: Uri,
        val title: String?,
        val subtitle: String?,
        val duration: Long,
        val type: String?,
        val dataId: String?,
        val dataGenre: String?,
        val shareUrl: String?
    )

    var playbackState: PlaybackStateCompat = EMPTY_PLAYBACK_STATE
    private val _nowPlayingMedia = MutableLiveData<NowPlayingMetadata>()
    val nowPlayingMedia: LiveData<NowPlayingMetadata> get() = _nowPlayingMedia

    private val _nowMediaPosition = MutableLiveData<Long>().also { it.value = 0 }
    val nowMediaPosition: LiveData<Long> get() = _nowMediaPosition

    private val _nowMediaButton = MutableLiveData<Int>().also { it.value = R.drawable.ic_play }
    val nowMediaButton: LiveData<Int> get() = _nowMediaButton

    private var updatePosition = true
    private val handler = Handler(Looper.getMainLooper())

    private val playbackStateObserver = Observer<PlaybackStateCompat> {
        playbackState = it ?: EMPTY_PLAYBACK_STATE
        _nowMediaButton.value = if (playbackState.isPlaying) {
            R.drawable.ic_pause
        } else {
            R.drawable.ic_play
        }
    }

    private val mediaMetadataObserver = Observer<MediaMetadataCompat> { mediaMetadata ->
        if (mediaMetadata.duration != 0L && mediaMetadata.id != null) {
            val nowPlayingMetadata = NowPlayingMetadata(
                mediaMetadata.id!!,
                mediaMetadata.displayIconUri,
                mediaMetadata.displayTitle,
                mediaMetadata.displaySubtitle,
                mediaMetadata.duration,
                mediaMetadata.displayDescription,
                mediaMetadata.album,
                mediaMetadata.genre,
                mediaMetadata.share
            )
            this._nowPlayingMedia.postValue(nowPlayingMetadata)
        }
    }

    private val musicServiceConnection = connection.also {
        it.playbackState.observeForever(playbackStateObserver)
        it.nowPlaying.observeForever(mediaMetadataObserver)
        checkPlaybackPosition()
    }

    fun getMediaItems(): List<MediaItemData>? {
        return playbackState.customActions?.find { it.action == DataAssign }?.extras?.getParcelableArrayList<MediaMetadataCompat>(
                Key_Data
            )?.map { MediaItemData(it.id ?: "", it.title ?: "", it.flag) }
    }

    fun togglePlay(mediaItemId: String? = null, mediaItemTitle: String? = null) {
        val nowPlaying = musicServiceConnection.nowPlaying.value
        val transportControls = musicServiceConnection.transportControls
        val isPrepared = musicServiceConnection.playbackState.value?.isPrepared ?: false
        if (isPrepared && mediaItemId == nowPlaying?.id && mediaItemTitle == nowPlaying?.title) {
            when {
                playbackState.isPlaying -> transportControls.pause()
                playbackState.isPlayEnabled -> transportControls.play()
                else -> Timber.w(
                    "Playable item clicked but neither play nor pause are enabled!" + " (mediaId=$nowPlaying?.id)"
                )
            }
        } else {
            mediaItemId?.let {
                transportControls.playFromMediaId(mediaItemId, null)
            }
        }
    }

    fun skipNext() {
        musicServiceConnection.transportControls.skipToNext()
    }

    fun skipPrevious() {
        musicServiceConnection.transportControls.skipToPrevious()
    }

    fun fastForward() {
        val progress = _nowMediaPosition.value?.plus(15000) ?: return
        seekTo(progress)
    }

    fun fastReward() {
        val progress = _nowMediaPosition.value?.minus(15000) ?: return
        seekTo(progress)
    }

    fun seekTo(progress: Long) {
        if (playbackState.isBuffering) return
        musicServiceConnection.transportControls.seekTo(progress)
    }

    /**
     * @param speedDesc:格式必須----speed+'x'
     */
    fun setSpeed(speedDesc: String) {
        try {
            val speed = speedDesc.dropLast(1).toFloat()
            musicServiceConnection.transportControls.setPlaybackSpeed(speed)
        } catch (e: Exception) {
            Timber.e(e)
        }
    }

    fun getSpeed(): Float {
        return playbackState.playbackSpeed
    }

    fun setTime(@Timing time: Int) {
        try {
            musicServiceConnection.transportControls.sendCustomAction(TimingSet, Bundle().apply {
                    putInt(Key_Timing, time)
                })
        } catch (e: Exception) {
            Timber.e(e)
        }
    }

    /**
     * @return “1x" : speed+"x"
     */
    fun getTiming(): Int? {
        return playbackState.customActions?.find { it.action == TimingSet }?.extras?.getInt(
                Key_Timing
            )
    }

    private fun checkPlaybackPosition(): Boolean = handler.postDelayed({
        val currPosition = playbackState.currentPlayBackPosition
        if (_nowMediaPosition.value != currPosition) _nowMediaPosition.postValue(currPosition)
        if (updatePosition) checkPlaybackPosition()
    }, POSITION_UPDATE_INTERVAL_MILLIS)

    override fun onCleared() {
        super.onCleared()
        // Remove the permanent observers from the MusicServiceConnection.
        musicServiceConnection.playbackState.removeObserver(playbackStateObserver)
        musicServiceConnection.nowPlaying.removeObserver(mediaMetadataObserver)

        // Stop updating the position
        updatePosition = false
    }
}

private const val POSITION_UPDATE_INTERVAL_MILLIS = 100L