package com.sharker.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.widget.Switch;

import com.sharker.R;

public class MySwitch extends Switch {
    private boolean toggleAble = true;

    public MySwitch(Context context) {
        super(context);
    }

    public MySwitch(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public MySwitch(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    public void toggle() {
        if (toggleAble) {
            setTag(R.id.my_switch_tag, true);
            super.toggle();
        }
    }

    @Override
    public void setChecked(boolean checked) {
        super.setChecked(checked);
        setClickable(true);
    }

    /**
     * 是否是手动触发的
     */
    public boolean isClickAndTouch() {
        boolean b = getTag(R.id.my_switch_tag) == Boolean.TRUE;
        setTag(R.id.my_switch_tag, null);
        return b;
    }

    @Override
    public void setOnClickListener(OnClickListener onClickListener) {
        setToggleAble(false);
        super.setOnClickListener(v -> {
            setClickable(false);
            setTag(R.id.my_switch_tag, true);
            if (onClickListener != null) {
                onClickListener.onClick(v);
            }
        });
    }

    @Override
    public boolean onFilterTouchEventForSecurity(MotionEvent event) {
        if (!toggleAble && event.getAction() == MotionEvent.ACTION_MOVE) {
            return false;
        }
        return super.onFilterTouchEventForSecurity(event);
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        int action = ev.getAction();
        switch (action) {
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                boolean b = getTag(R.id.my_switch_tag) == Boolean.TRUE;
                if (!b) {
                    setTag(R.id.my_switch_tag, true);
                }
                break;
        }
        return super.onTouchEvent(ev);
    }

    private MySwitch setToggleAble(boolean toggleAble) {
        this.toggleAble = toggleAble;
        return this;
    }
}
