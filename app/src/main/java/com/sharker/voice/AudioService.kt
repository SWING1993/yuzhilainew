package com.sharker.voice

import android.app.Notification
import android.app.PendingIntent
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.ResultReceiver
import android.support.v4.media.MediaBrowserCompat
import android.support.v4.media.MediaDescriptionCompat
import android.support.v4.media.MediaMetadataCompat
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.media.MediaBrowserServiceCompat
import com.google.android.exoplayer2.C
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.PlaybackException
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.Player.*
import com.google.android.exoplayer2.audio.AudioAttributes
import com.google.android.exoplayer2.ext.mediasession.MediaSessionConnector
import com.google.android.exoplayer2.ext.mediasession.MediaSessionConnector.ALL_PLAYBACK_ACTIONS
import com.google.android.exoplayer2.ext.mediasession.TimelineQueueNavigator
import com.google.android.exoplayer2.ui.PlayerNotificationManager
import com.google.android.exoplayer2.util.Util.constrainValue
import com.sharker.R
import com.sharker.util.ToastUtils
import kotlinx.coroutines.*


/**
 * @description:
 * @author:  79120
 * @date :   2021/3/1 9:33
 */
const val PLAYBACK_POSITION_MS = "media_description_extras_playback_start_position_ms"
private const val YZL_BROWSABLE_ROOT = "/"
const val DataAssign = "com.sharker.android.assign_data"
const val Key_Data = "com.sharker.android.assign_data_key"
const val TimingSet = "com.sharker.android.timing"
const val Key_Timing = "com.sharker.android.timing_key"

class AudioService : MediaBrowserServiceCompat() {
    private lateinit var customNotificationManager: CustomNotificationManager
    private lateinit var mediaSession: MediaSessionCompat
    private lateinit var mediaSessionConnector: MediaSessionConnector

    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.Main + serviceJob)
    private var currentPlaylistItems: List<MediaMetadataCompat> = emptyList()
    private var currentMediaItemIndex: Int = 0

    @Timing
    private var currentMediaTiming: Int = Timing_Close
    private var job: Job? = null

    private val uAmpAudioAttributes = AudioAttributes.Builder()
        .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
        .setUsage(C.USAGE_MEDIA)
        .build()
    private var isForegroundService = false
    private val playerListener = PlayerEventListener()
    private val exoPlayer: ExoPlayer by lazy {
        ExoPlayer.Builder(this).build().apply {
            setAudioAttributes(uAmpAudioAttributes, true)
            setHandleAudioBecomingNoisy(true)
            addListener(playerListener)
        }
    }

    override fun onCreate() {
        super.onCreate()
        val sessionActivityPendingIntent =
            packageManager?.getLaunchIntentForPackage(packageName)?.let {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    PendingIntent.getActivity(this, 0, it, PendingIntent.FLAG_IMMUTABLE)
                } else {
                    PendingIntent.getActivity(this, 0, it, PendingIntent.FLAG_ONE_SHOT)
                }
            }
        mediaSession = MediaSessionCompat(this, "AudioService").apply {
            setSessionActivity(sessionActivityPendingIntent)
            isActive = true
        }
        sessionToken = mediaSession.sessionToken
        customNotificationManager = CustomNotificationManager(
            this,
            mediaSession.sessionToken,
            PlayerNotificationListener()
        )
        mediaSessionConnector = MediaSessionConnector(mediaSession)
        mediaSessionConnector.setEnabledPlaybackActions(ALL_PLAYBACK_ACTIONS)
        mediaSessionConnector.setPlaybackPreparer(PlaybackPreparer())
        mediaSessionConnector.setQueueNavigator(QueueNavigator(mediaSession))
        mediaSessionConnector.setCustomActionProviders(PlayerDataAssign(), PlayerTimingSet())

        exoPlayer.stop()
        mediaSessionConnector.setPlayer(exoPlayer)
        customNotificationManager.showNotificationForPlayer(exoPlayer)
    }

    private fun startTimingTask() {
        val delay = when (currentMediaTiming) {
            Timing_Thirty -> 30 * 60 * 1000L
            Timing_Sixty -> 60 * 60 * 1000L
            Timing_Complete -> {
                exoPlayer.contentDuration - exoPlayer.currentPosition
            }
            else -> -1L
        }
        job = serviceScope.launch {
            withContext(Dispatchers.IO) {
                delay(delay)
            }
            exoPlayer.stop()
        }
    }

    override fun onTaskRemoved(rootIntent: Intent) {
        saveRecentSongToStorage()
        super.onTaskRemoved(rootIntent)
        exoPlayer.stop()
    }

    override fun onDestroy() {
        mediaSession.run {
            isActive = false
            release()
        }
        job?.cancel()
        serviceJob.cancel()
        exoPlayer.removeListener(playerListener)
        exoPlayer.release()
    }

    override fun onGetRoot(
        clientPackageName: String,
        clientUid: Int,
        rootHints: Bundle?,
    ): BrowserRoot? {
        val isKnownCaller = allowBrowsing(clientPackageName)
        return if (isKnownCaller) {
            return BrowserRoot(YZL_BROWSABLE_ROOT, null)
        } else {
            null
        }
    }

    private fun allowBrowsing(clientPackageName: String): Boolean {
        return clientPackageName == packageName
    }

    override fun onLoadChildren(
        parentId: String,
        result: Result<MutableList<MediaBrowserCompat.MediaItem>>,
    ) {
//        result.detach()
//        mediaSession.setExtras(Bundle().apply {
//            putString(REQUIRE_ALBUM, parentId)
//        })
//        if (!mediaSource.hasMedia(REQUIRE_ALBUM, parentId)) {
//            serviceScope.launch(CoroutineExceptionHandler { _, e ->
//                result.sendResult(null)
//            }) {
//                mediaSource.load(REQUIRE_ALBUM, parentId) {
//                    result.sendResult(mapResult(it))
//                }
//            }
//        } else {
//            result.sendResult(mapResult(mediaSource))
//        }
    }

//    private fun mapResult(map: Iterable<MediaMetadataCompat>): MutableList<MediaBrowserCompat.MediaItem> {
//        return map.map { item ->
//            MediaBrowserCompat.MediaItem(item.description, FLAG_BROWSABLE)
//        }.toMutableList()
//    }

    /**
     * Load the supplied list of songs and the song to play into the current player.
     */
    private fun preparePlaylist(
        itemToPlay: MediaMetadataCompat?,
        playWhenReady: Boolean,
        playbackStartPositionMs: Long,
    ) {
        val initialWindowIndex = if (itemToPlay == null) 0
        else currentPlaylistItems.indexOf(itemToPlay)

        exoPlayer.playWhenReady = playWhenReady
        exoPlayer.stop()
        // Set playlist and prepare.

        val mediaItems = currentPlaylistItems.map { it.toMediaItem() }
        exoPlayer.setMediaItems(mediaItems, initialWindowIndex, playbackStartPositionMs)
        exoPlayer.prepare()
    }

    private inner class QueueNavigator(
        mediaSession: MediaSessionCompat,
    ) : TimelineQueueNavigator(mediaSession) {
        override fun getMediaDescription(player: Player, windowIndex: Int): MediaDescriptionCompat {
            return if (windowIndex < currentPlaylistItems.count()) {
                currentPlaylistItems.elementAt(windowIndex).description
            } else MediaDescriptionCompat.Builder().build()
        }
    }

    private inner class PlaybackPreparer : MediaSessionConnector.PlaybackPreparer {
        override fun onCommand(
            player: Player,
            command: String,
            extras: Bundle?,
            cb: ResultReceiver?
        ): Boolean = false

        override fun getSupportedPrepareActions(): Long =
            PlaybackStateCompat.ACTION_PREPARE_FROM_MEDIA_ID or
                    PlaybackStateCompat.ACTION_PLAY_FROM_MEDIA_ID or
                    PlaybackStateCompat.ACTION_SET_PLAYBACK_SPEED

        override fun onPrepare(playWhenReady: Boolean) {
//            PersistentStorage.loadRecentSong()?.takeIf { !it.id.isNullOrEmpty() }?.let {
//                onPrepareFromMediaId(it.id!!, playWhenReady, it.description.extras)
//            }
        }

        override fun onPrepareFromMediaId(
            mediaId: String,
            playWhenReady: Boolean,
            extras: Bundle?,
        ) {
            if (currentPlaylistItems.isNotEmpty()) {
                val itemToPlay: MediaMetadataCompat? =
                    currentPlaylistItems.find { item -> item.id == mediaId }
                if (itemToPlay == null) {
                    ToastUtils.show(this@AudioService, "未发现目标媒体")
                } else {
                    val playbackStartPositionMs =
                        extras?.getLong(PLAYBACK_POSITION_MS, C.TIME_UNSET) ?: C.TIME_UNSET
                    preparePlaylist(
                        itemToPlay,
                        playWhenReady,
                        playbackStartPositionMs
                    )
                }
            }
        }

        override fun onPrepareFromSearch(
            query: String,
            playWhenReady: Boolean,
            extras: Bundle?
        ) = Unit

        override fun onPrepareFromUri(uri: Uri, playWhenReady: Boolean, extras: Bundle?) = Unit
    }

    /**
     * Listen for notification events.
     */
    private inner class PlayerNotificationListener :
        PlayerNotificationManager.NotificationListener {
        override fun onNotificationPosted(
            notificationId: Int,
            notification: Notification,
            ongoing: Boolean,
        ) {
            if (ongoing && !isForegroundService) {
                ContextCompat.startForegroundService(
                    applicationContext,
                    Intent(applicationContext, this@AudioService.javaClass)
                )
                startForeground(notificationId, notification)
                isForegroundService = true
            }
        }

        override fun onNotificationCancelled(notificationId: Int, dismissedByUser: Boolean) {
            stopForeground(true)
            isForegroundService = false
            stopSelf()
        }
    }

    /**
     * Listen for events from ExoPlayer.
     */
    private inner class PlayerEventListener : Listener {
        @Deprecated("Deprecated in Java")
        override fun onPlayerStateChanged(playWhenReady: Boolean, playbackState: Int) {
            if (playbackState == STATE_BUFFERING || playbackState == STATE_READY) {
                customNotificationManager.showNotificationForPlayer(exoPlayer)
                if (playbackState == STATE_READY) {
                    saveRecentSongToStorage()
                    if (!playWhenReady) {
                        stopForeground(false)
                    }
                }
            } else {
                customNotificationManager.hideNotification()
            }
        }

        override fun onEvents(player: Player, events: Events) {
            if (events.contains(EVENT_POSITION_DISCONTINUITY)
                || events.contains(EVENT_MEDIA_ITEM_TRANSITION)
                || events.contains(EVENT_PLAY_WHEN_READY_CHANGED)
            ) {
                currentMediaItemIndex = if (currentPlaylistItems.isNotEmpty()) {
                    constrainValue(
                        player.currentMediaItemIndex,
                        /* min= */ 0,
                        /* max= */ currentPlaylistItems.count() - 1
                    )
                } else 0
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            val message = if (error.errorCode == PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS
                || error.errorCode == PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND
            ) {
                R.string.error_media_not_found
            } else R.string.generic_error
            Toast.makeText(this@AudioService, message, Toast.LENGTH_SHORT).show()
        }
    }

    private inner class PlayerDataAssign : MediaSessionConnector.CustomActionProvider {
        override fun onCustomAction(player: Player, action: String, extras: Bundle?) {
            if (action == DataAssign) {
                val map = extras?.getParcelableArrayList<MediaMetadataCompat>(Key_Data)
                if (map.isNullOrEmpty() ||
                    (currentPlaylistItems.count() == map.count() &&
                            (currentPlaylistItems.getOrNull(0)?.id == map.getOrNull(0)?.id))
                ) return
                map.forEach { it.description.extras?.putAll(it.bundle) }
                currentPlaylistItems = map
            }
        }

        override fun getCustomAction(player: Player): PlaybackStateCompat.CustomAction? {
            return PlaybackStateCompat.CustomAction.Builder(
                DataAssign, DataAssign, R.mipmap.icon_yuzhilai_normal
            ).setExtras(Bundle().also {
                it.putParcelableArrayList(Key_Data, ArrayList(currentPlaylistItems))
            }).build()
        }
    }

    private inner class PlayerTimingSet : MediaSessionConnector.CustomActionProvider {
        override fun onCustomAction(player: Player, action: String, extras: Bundle?) {
            if (action == TimingSet) {
                currentMediaTiming = extras?.getInt(Key_Timing, Timing_Close) ?: Timing_Close
                startTimingTask()
            }
        }

        override fun getCustomAction(player: Player): PlaybackStateCompat.CustomAction? {
            return PlaybackStateCompat.CustomAction.Builder(
                TimingSet, TimingSet, R.mipmap.icon_yuzhilai_normal
            ).setExtras(Bundle().also {
                it.putInt(Key_Timing, currentMediaTiming)
            }).build()
        }
    }

    private fun saveRecentSongToStorage() {
//        if (currentPlaylistItems.isEmpty()) return
//        val description = currentPlaylistItems.elementAt(currentMediaItemIndex)
//        val position = exoPlayer.currentPosition
//        PersistentStorage.saveRecentMedia(description, position)
    }
}