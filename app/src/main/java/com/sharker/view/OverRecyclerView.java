package com.sharker.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.sharker.util.DensityUtils;

/**
 * @description:
 * @author: 79120
 * @date :   2020/9/30 16:08
 */
public class OverRecyclerView extends RecyclerView {

    private float downY;
    private final int max = DensityUtils.dp2px(getContext(), 60f);
    private int space = max;

    public void setSpace(int space) {
        this.space = space;
    }

    public OverRecyclerView(@NonNull Context context) {
        super(context);
    }

    public OverRecyclerView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public OverRecyclerView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        ConstraintLayout.LayoutParams params = (ConstraintLayout.LayoutParams) getLayoutParams();
        switch (ev.getAction()) {
            case MotionEvent.ACTION_DOWN:
                downY = ev.getY();
                break;
            case MotionEvent.ACTION_MOVE:
                final int thisDownY = (int) (ev.getY() - downY);//获得手指移动的偏移量
                if (thisDownY > 0) {
                    if (space < max) {
                        space = Math.min(space + thisDownY, max);
                        params.topMargin = space;
                        setLayoutParams(params);
                        return true;
                    }
                } else if (thisDownY < 0) {
                    if (space > 0) {
                        space = Math.max(space + thisDownY, 0);
                        params.topMargin = space;
                        setLayoutParams(params);
                        return true;
                    }
                }
                break;
        }
        return super.dispatchTouchEvent(ev);
    }

}
