package com.sharker.video;

import android.content.Context;

import xyz.doikki.videoplayer.player.PlayerFactory;

/**
 * @description:
 * @author: 79120
 * @date :   2022/11/28 13:52
 */
public class ExoMediaPlayerFactory extends PlayerFactory<ExoMediaPlayer> {

    public static ExoMediaPlayerFactory create() {
        return new ExoMediaPlayerFactory();
    }

    @Override
    public ExoMediaPlayer createPlayer(Context context) {
        return new ExoMediaPlayer(context);
    }
}
