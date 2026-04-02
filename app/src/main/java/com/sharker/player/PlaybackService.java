package com.sharker.player;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

import androidx.annotation.Nullable;

public class PlaybackService extends Service {
    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
//    public static final String ACTION_PLAY_TOGGLE = "com.sharker.ACTION.PLAY_TOGGLE";
//    public static final String ACTION_PLAY_LAST = "com.sharker.ACTION.PLAY_LAST";
//    public static final String ACTION_PLAY_NEXT = "com.sharker.ACTION.PLAY_NEXT";
//    public static final String ACTION_STOP_SERVICE = "com.sharker.ACTION.STOP_SERVICE";
//
//    private RemoteViews mContentViewBig, mContentViewSmall;
//
//    private Parcelable music;
//
//    private int playPosition = -1;
//
//    private Playback playback;
//
//    private boolean isAccess;
//
//    private final Binder mBinder = new LocalBinder(this);
//
//    private InReceiver inReceiver;
//
//    public void setPlayCallback(IPlayback.Callback callback) {
//        playback.registerCallback(callback);
//    }
//
//    public void unsetPlayCallback(IPlayback.Callback callback) {
//        playback.unregisterCallback(callback);
//    }
//
//    @Override
//    public void onCreate() {
//        super.onCreate();
//        //注册广播接收，控制音频切换、停止
//        inReceiver = new InReceiver();
//        IntentFilter filter = new IntentFilter();
//        filter.addAction(ACTION_PLAY_TOGGLE);
//        filter.addAction(ACTION_PLAY_LAST);
//        filter.addAction(ACTION_PLAY_NEXT);
//        filter.addAction(ACTION_STOP_SERVICE);
//        registerReceiver(inReceiver, filter);
//        //初始化播放器，并设置播放事件回调
//        playback = new Playback();
//    }
//
//    @Nullable
//    @Override
//    public IBinder onBind(Intent intent) {
//        return mBinder;
//    }
//
//    @Override
//    public boolean stopService(Intent name) {
//        stopForeground(true);
//        return super.stopService(name);
//    }
//
//    @Override
//    public void onDestroy() {
//        music = null;
//        unregisterReceiver(inReceiver);
//        stopForeground(true);
//        playback.release();
//        super.onDestroy();
//    }
//
//    /**
//     * 设置播放队列
//     *
//     * @param albumDetail 队列
//     */
//    public void setPlayQueue(Album albumDetail) {
//        this.music = albumDetail;
//        //设置播放队列的音频下标
//        playPosition = SpUtils.getPlayPosition(this, albumDetail.getAlbumId());
//        isAccess = albumDetail.isAccessPermission();
//        play();
//    }
//
//    public void setPlayQueue(ConsultCase cases) {
//        //如果播放设置的队列还是当前队列，则什么都不做
//        if (this.music != null && this.music instanceof ConsultCase && ((ConsultCase) this.music).getCaseId().equals(cases.getCaseId())) {
//            return;
//        }
//        this.music = cases;
//        //调整播放倍速为正常
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//            setSpeed(1f);
//        }
//        //设置播放队列的音频下标
//        playPosition = -1;
//        isAccess = true;
//        play();
//    }
//
//    /**
//     * 当前的播放队列
//     */
//    public Parcelable getAlbum() {
//        return music;
//    }
//
//    /**
//     * 播放
//     */
//    public void play() {
//        if (!isAccess && playPosition != 0 && playPosition != -1) {
//            ToastUtils.show(this, getString(R.string.please_pay_learn));
//            stop();
//            return;
//        }
//        if (playPosition < 0) {
//            playPosition = 0;
//        }
//        if (this.music != null && this.music instanceof Album) {
//            List<Course> courses = ((Album) music).getCourseList();
//            if (playPosition < courses.size() && courses.get(playPosition) != null) {
//                playback.play(courses.get(playPosition));
//            }
//        } else if (this.music != null && this.music instanceof ConsultCase) {
//            playback.play(music);
//        }
//    }
//
//    /**
//     * 播放队列里start位置的课程
//     */
//    public void play(int start) {
//        playPosition = start;
//        play();
//    }
//
//    /**
//     * 快进15s
//     */
//    public void forward() {
//        if (playback != null && playback.isPlaying()) {
//            int position = playback.getProgress();
//            playback.seekTo(position + 15000);
//        }
//    }
//
//    /**
//     * 快退15s
//     */
//    public void backward() {
//        if (playback != null && playback.isPlaying()) {
//            int position = playback.getProgress();
//            if (position > 15000) {
//                position -= 15000;
//            } else {
//                position = 0;
//            }
//            playback.seekTo(position);
//        }
//    }
//
//    /**
//     * 上一首
//     */
//    public void playPreview() {
//        if (playPosition > 0) {
//            playPosition--;
//            play();
//        } else if (playPosition == 0) {
//            ToastUtils.show(this, "当前播放是第一节课");
//        }
//    }
//
//    /**
//     * 下一首
//     */
//    public void playNext() {
//        if (!(music instanceof Album)) {
//            return;
//        }
//        if (playPosition < ((Album) music).getCourseList().size() - 1) {
//            playPosition++;
//            play();
//        } else if (playPosition >= ((Album) music).getCourseList().size() - 1) {
//            ToastUtils.show(this, "当前播放是最后一节课");
//        }
//    }
//
//    public void pause() {
//        playback.pause();
//    }
//
//    public void stop() {
//        playPosition = -1;
//        playback.stop();
//        stopForeground(true);
//    }
//
//    public void setSpeed(float speed) {
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//            playback.setSpeed(speed);
//        }
//    }
//
//    public int getProgress() {
//        return playback.getProgress();
//    }
//
//    public int getDuration() {
//        return playback.getDuration();
//    }
//
//    public int getPlayState() {
//        return playback.getPlayState();
//    }
//
//    public float getSpeed() {
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//            return playback.getSpeed();
//        }
//        return 1f;
//    }
//
//    public Parcelable getCurrentCourse() {
//        return playback.getCurrentCourse();
//    }
//
//    public int getPlayPosition() {
//        return playPosition;
//    }
//
//    public void seekTo(int progress) {
//        playback.seekTo(progress);
//    }
//
//    /**
//     * 定时
//     */
//    public void setTimer(long time) {
//        playback.setTimer(time);
//    }
//
//    // Notification
//
//    /**
//     * Show a notification while this service is running.
//     */
//    public void showNotification() {
//        NotificationChannel notificationChannel;
//        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
//            notificationChannel = new NotificationChannel(Constant.NOTIFICATION_CHANNEL_ID,
//                    Constant.NOTIFICATION_CHANNEL_NAME, NotificationManager.IMPORTANCE_LOW);
//            notificationChannel.setShowBadge(true);
//            notificationChannel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
//            NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
//            manager.createNotificationChannel(notificationChannel);
//        }
//        // The PendingIntent to launch our activity if the user selects this notification
//        PendingIntent contentIntent = PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class), 0);
//
//        // Set the info for the views that show in the notification panel.
//        Notification notification = new NotificationCompat.Builder(this, Constant.NOTIFICATION_CHANNEL_ID)
//                .setSmallIcon(R.mipmap.icon_yuzhilai_normal)  // the status icon
//                .setWhen(System.currentTimeMillis())  // the time stamp
//                .setContentIntent(contentIntent)  // The intent to send when the entry is clicked
//                .setCustomContentView(getSmallContentView())
//                .setCustomBigContentView(getBigContentView())
//                .setPriority(NotificationCompat.PRIORITY_MAX)
//                .setVibrate(new long[]{0L})
//                .setOngoing(true)
//                .build();
//
//        // Send the notification.
//        startForeground(Constant.NOTIFY_ID, notification);
//    }
//
//    private RemoteViews getSmallContentView() {
//        if (mContentViewSmall == null) {
//            mContentViewSmall = new RemoteViews(getPackageName(), R.layout.remote_view_music_player_small);
//            setUpRemoteView(mContentViewSmall);
//        }
//        updateRemoteViews(mContentViewSmall);
//        return mContentViewSmall;
//    }
//
//    private RemoteViews getBigContentView() {
//        if (mContentViewBig == null) {
//            mContentViewBig = new RemoteViews(getPackageName(), R.layout.remote_view_music_player);
//            setUpRemoteView(mContentViewBig);
//        }
//        updateRemoteViews(mContentViewBig);
//        return mContentViewBig;
//    }
//
//    private void setUpRemoteView(RemoteViews remoteView) {
//        remoteView.setImageViewResource(R.id.image_view_close, R.drawable.ic_remote_view_close);
//        remoteView.setImageViewResource(R.id.image_view_play_last, R.drawable.ic_remote_view_play_last);
//        remoteView.setImageViewResource(R.id.image_view_play_next, R.drawable.ic_remote_view_play_next);
//
//        remoteView.setOnClickPendingIntent(R.id.button_close, getPendingIntent(ACTION_STOP_SERVICE));
//        remoteView.setOnClickPendingIntent(R.id.button_play_last, getPendingIntent(ACTION_PLAY_LAST));
//        remoteView.setOnClickPendingIntent(R.id.button_play_next, getPendingIntent(ACTION_PLAY_NEXT));
//        remoteView.setOnClickPendingIntent(R.id.button_play_toggle, getPendingIntent(ACTION_PLAY_TOGGLE));
//    }
//
//    private void updateRemoteViews(RemoteViews remoteView) {
//        String title = null, subtitle = null, cover = null;
//        Parcelable currentSong = playback.getCurrentCourse();
//        if (currentSong == null) {
//            return;
//        }
//        if (currentSong instanceof Course) {
//            title = ((Course) currentSong).getCourseTitle();
//            if (music instanceof Album) {
//                subtitle = ((Album) music).getLecturerName();
//                cover = ((Album) music).getAlbumMediaCover();
//            }
//        } else if (currentSong instanceof ConsultCase) {
//            title = ((ConsultCase) currentSong).getCaseTitle();
//            subtitle = ((ConsultCase) currentSong).getCaseSubtitle();
//            cover = ((ConsultCase) currentSong).getCaseVideo();
//        }
//        remoteView.setTextViewText(R.id.text_view_name, title);
//        remoteView.setTextViewText(R.id.text_view_artist, subtitle);
//        new ImageLoaderImpl().loadImage(this,
//                AppUtil.unitUrl(cover))
//                .listener(new ImageLoaderRequestListener<Bitmap>() {
//                    @Override
//                    public boolean onLoadFailed(String exception, boolean isFirstResource) {
//                        return false;
//                    }
//
//                    @Override
//                    public boolean onResourceReady(Bitmap resource, boolean isFirstResource) {
//                        remoteView.setImageViewBitmap(R.id.image_view_album, resource);
//                        return true;
//                    }
//                });
//        remoteView.setImageViewResource(R.id.image_view_play_toggle, playback.isPlaying()
//                ? R.drawable.ic_remote_view_pause : R.drawable.ic_remote_view_play);
//    }
//
//    // PendingIntent
//    private PendingIntent getPendingIntent(String action) {
//        return PendingIntent.getBroadcast(this, 0, new Intent(action), 0);
//    }
//
//    public class InReceiver extends BroadcastReceiver {
//        @Override
//        public void onReceive(Context context, Intent intent) {
//            if (intent != null) {
//                String action = intent.getAction();
//                if (ACTION_PLAY_TOGGLE.equals(action)) {
//                    if (playback.isPlaying()) {
//                        pause();
//                    } else {
//                        play();
//                    }
//                } else if (ACTION_PLAY_NEXT.equals(action)) {
//                    playNext();
//                } else if (ACTION_PLAY_LAST.equals(action)) {
//                    playPreview();
//                } else if (ACTION_STOP_SERVICE.equals(action)) {
//                    stop();
//                }
//            }
//        }
//    }
//
//   public static class LocalBinder extends Binder {
//        private final WeakReference<PlaybackService> service;
//
//        LocalBinder(PlaybackService service){
//            this.service=new WeakReference<>(service);
//        }
//
//        PlaybackService getService() {
//            return service.get();
//        }
//    }

}
