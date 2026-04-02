package com.sharker.video.view;

import android.content.Context;
import android.graphics.Color;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.common.danmu.controller.DrawHandler;
import com.common.danmu.danmaku.model.BaseDanmaku;
import com.common.danmu.danmaku.model.DanmakuTimer;
import com.common.danmu.danmaku.model.IDisplayer;
import com.common.danmu.danmaku.model.android.DanmakuContext;
import com.common.danmu.danmaku.model.android.Danmakus;
import com.common.danmu.danmaku.parser.BaseDanmakuParser;
import com.common.danmu.widget.DanmakuView;
import com.sharker.util.DensityUtils;

import java.util.HashMap;

public class MyDanmakuView extends DanmakuView {
    private DanmakuContext mDanmakuContext;
    private BaseDanmakuParser mParser;

    public MyDanmakuView(@NonNull Context context) {
        this(context, null);
    }

    public MyDanmakuView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public MyDanmakuView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        // 设置最大显示行数
        HashMap<Integer, Integer> maxLinesPair = new HashMap<>();
        maxLinesPair.put(BaseDanmaku.TYPE_SCROLL_RL, 5); // 滚动弹幕最大显示5行
        // 设置是否禁止重叠
        HashMap<Integer, Boolean> overlappingEnablePair = new HashMap<>();
        overlappingEnablePair.put(BaseDanmaku.TYPE_SCROLL_RL, true);
        overlappingEnablePair.put(BaseDanmaku.TYPE_FIX_TOP, true);

        mDanmakuContext = DanmakuContext.create();
        mDanmakuContext.setDanmakuStyle(IDisplayer.DANMAKU_STYLE_STROKEN, 3)
                .setDuplicateMergingEnabled(false)
                .setScrollSpeedFactor(1.2f)
                .setScaleTextSize(1.2f)
                .setMaximumLines(maxLinesPair)
                .preventOverlapping(overlappingEnablePair)
                .setDanmakuMargin(40);
        mParser = new BaseDanmakuParser() {
            @Override
            protected Danmakus parse() {
                return new Danmakus();
            }
        };
        setCallback(new DrawHandler.Callback() {
            @Override
            public void updateTimer(DanmakuTimer timer) {
            }

            @Override
            public void drawingFinished() {

            }

            @Override
            public void danmakuShown(BaseDanmaku danmaku) {
            }

            @Override
            public void prepared() {
                start();
            }
        });
        enableDanmakuDrawingCache(true);
    }

    public void startPrepare() {
        prepare(mParser, mDanmakuContext);
    }

    /**
     * 发送文字弹幕
     *
     * @param text 弹幕文字
     */
    public void addDanmaku(String text, int role) {
        BaseDanmaku danmaku = mDanmakuContext.mDanmakuFactory.createDanmaku(BaseDanmaku.TYPE_SCROLL_RL);
        if (danmaku == null) {
            return;
        }
        danmaku.text = text;
        danmaku.isLive = true;
        danmaku.priority = 8;
        danmaku.setTime(getCurrentTime());
        danmaku.textSize = DensityUtils.sp2px(getContext(), 14);
        if (role == 1) {//是自己
            danmaku.textColor = Color.WHITE;
            danmaku.borderColor = Color.parseColor("#ff654f");
        } else if (role == 2) {//是助理
            danmaku.textColor = Color.parseColor("#ff654f");
            danmaku.borderColor = Color.TRANSPARENT;
        } else {
            danmaku.textColor = Color.WHITE;
            danmaku.borderColor = Color.TRANSPARENT;
        }
        danmaku.textShadowColor = Color.GRAY;
        addDanmaku(danmaku);
    }

}
