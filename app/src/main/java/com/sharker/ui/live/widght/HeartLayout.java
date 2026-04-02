/*
 * Copyright (C) 2015 tyrantgit
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.sharker.ui.live.widght;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.AttributeSet;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import com.sharker.R;

import java.util.Random;


/**
 * Module:   TCHeartLayout
 * <p>
 * Function: 飘心动画界面布局类
 * <p>
 * 通过动画控制每个心形界面的显示
 * TCPathAnimator 控制显示路径
 * TCHeartView 单个心形界面
 */
public class HeartLayout extends RelativeLayout {

    private TCAbstractPathAnimator mAnimator;
    private final int defStyleAttr = 0;

    private int textHight;
    private int dHeight;
    private int dWidth;
    private int initX;
    private int pointx;

    public HeartLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
        findViewById(context);
        init(attrs, defStyleAttr);
    }

    private void findViewById(Context context) {
//        LayoutInflater.from(context).inflate(R.layout.layout_periscope, this);
        Bitmap bitmap = BitmapFactory.decodeResource(getResources(), R.mipmap.icon_heart1);
        dHeight = bitmap.getWidth();
        dWidth = bitmap.getHeight();
        final float fontScale = context.getResources().getDisplayMetrics().scaledDensity;
        textHight = (int) (20 * fontScale + 0.5f) + dHeight / 2;

        pointx = dWidth;//随机上浮方向的x坐标
        bitmap.recycle();
    }

    private void init(AttributeSet attrs, int defStyleAttr) {
        final TypedArray a = getContext().obtainStyledAttributes(
                attrs, R.styleable.HeartLayout, defStyleAttr, 0);

        //todo:获取确切值
        initX = 30;
        if (pointx <= initX && pointx >= 0) {
            pointx -= 10;
        } else if (pointx >= -initX && pointx <= 0) {
            pointx += 10;
        } else pointx = initX;

        mAnimator = new TCPathAnimator(
                TCAbstractPathAnimator.Config.fromTypeArray(a, initX, textHight, pointx, dWidth, dHeight));
        a.recycle();
    }

    public void clearAnimation() {
        for (int i = 0; i < getChildCount(); i++) {
            getChildAt(i).clearAnimation();
        }
        removeAllViews();
    }

    private static final int[] drawableIds = new int[]{R.mipmap.icon_heart1, R.mipmap.icon_heart2, R.mipmap.icon_heart3, R.mipmap.icon_heart4, R.mipmap.icon_heart5};

    private final Random mRandom = new Random();

    public void addFavor() {
        ImageView heartView=new ImageView(getContext());
        heartView.setImageResource(drawableIds[mRandom.nextInt(5)]);
        mAnimator.start(heartView, this);
    }

}
