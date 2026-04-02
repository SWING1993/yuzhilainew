package com.sharker.video.view;

import android.content.Context;
import android.content.res.Configuration;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.RadioButton;

import androidx.annotation.NonNull;

import com.sharker.R;
import com.sharker.voice.SpeedValue;
import com.sharker.voice.TimerValue;

import java.lang.ref.WeakReference;

public class MoreChoiceView extends FrameLayout {
    private final int orientation;
    private OnButtonClickListener mOnButtonClickListener;
    private RadioButton speed1;
    private RadioButton speed2;
    private RadioButton speed3;
    private RadioButton speed4;
    private RadioButton speed5;
    private RadioButton time1;
    private RadioButton time2;
    private RadioButton time3;
    private RadioButton time4;

    public MoreChoiceView(@NonNull Context context) {
        this(context, Configuration.ORIENTATION_PORTRAIT,
                SpeedValue.Normal, TimerValue.CLOSE);
    }

    public MoreChoiceView(@NonNull Context context, int orientation,
                          @SpeedValue int value1, @TimerValue int value2) {
        super(context);
        this.orientation = orientation;
        init(value1, value2);
    }

    private void init(@SpeedValue int value1, @TimerValue int value2) {
        LayoutInflater inflater = (LayoutInflater) getContext()
                .getApplicationContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        if (orientation == Configuration.ORIENTATION_PORTRAIT) {
            inflater.inflate(R.layout.view_portrait_player_more_choice, this);
            findViewById(R.id.ib_close).setOnClickListener(v -> {
                if (mOnButtonClickListener != null) {
                    mOnButtonClickListener.onDismiss();
                }
            });
        } else if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
            inflater.inflate(R.layout.view_landscape_player_more_choice, this);
            findViewById(R.id.space).setOnClickListener(v -> {
                if (mOnButtonClickListener != null) {
                    mOnButtonClickListener.onDismiss();
                }
            });
        }
        findAndSetEvent();
        update(value1, value2);
    }

    private void findAndSetEvent() {
        speed1 = findViewById(R.id.speed1);
        speed2 = findViewById(R.id.speed2);
        speed3 = findViewById(R.id.speed3);
        speed4 = findViewById(R.id.speed4);
        speed5 = findViewById(R.id.speed5);
        time1 = findViewById(R.id.time1);
        time2 = findViewById(R.id.time2);
        time3 = findViewById(R.id.time3);
        time4 = findViewById(R.id.time4);
        speed1.setOnClickListener(new OnSpeedSelectedListener(this, SpeedValue.Half));
        speed2.setOnClickListener(new OnSpeedSelectedListener(this, SpeedValue.Normal));
        speed3.setOnClickListener(new OnSpeedSelectedListener(this, SpeedValue.OneQuartern));
        speed4.setOnClickListener(new OnSpeedSelectedListener(this, SpeedValue.OneHalf));
        speed5.setOnClickListener(new OnSpeedSelectedListener(this, SpeedValue.Twice));
        time1.setOnClickListener(new OnTimingSelectedListener(this, TimerValue.CLOSE));
        time2.setOnClickListener(new OnTimingSelectedListener(this, TimerValue.COMPLETE));
        time3.setOnClickListener(new OnTimingSelectedListener(this, TimerValue.THIRTY));
        time4.setOnClickListener(new OnTimingSelectedListener(this, TimerValue.SIXTY));
    }

    public void update(@SpeedValue int value1, @TimerValue int value2) {
        switch (value1) {
            case SpeedValue.Half:
                speed1.setChecked(true);
                break;
            case SpeedValue.Normal:
            default:
                speed2.setChecked(true);
                break;
            case SpeedValue.OneQuartern:
                speed3.setChecked(true);
                break;
            case SpeedValue.OneHalf:
                speed4.setChecked(true);
                break;
            case SpeedValue.Twice:
                speed5.setChecked(true);
                break;
        }
        switch (value2) {
            case TimerValue.CLOSE:
                time1.setChecked(true);
                break;
            case TimerValue.COMPLETE:
                time2.setChecked(true);
                break;
            case TimerValue.THIRTY:
                time3.setChecked(true);
                break;
            case TimerValue.SIXTY:
                time4.setChecked(true);
                break;
        }
    }

    public int getOrientation() {
        return orientation;
    }

    public static class OnSpeedSelectedListener implements View.OnClickListener {
        private final WeakReference<MoreChoiceView> viewReference;
        @SpeedValue
        private final int value;

        public OnSpeedSelectedListener(MoreChoiceView view, @SpeedValue int value) {
            this.viewReference = new WeakReference<>(view);
            this.value = value;
        }

        @Override
        public void onClick(View v) {
            MoreChoiceView view = viewReference.get();
            if (view != null && view.mOnButtonClickListener != null) {
                view.mOnButtonClickListener.onSpeedSelected(value);
            }
        }
    }

    public static class OnTimingSelectedListener implements View.OnClickListener {
        private final WeakReference<MoreChoiceView> viewReference;
        @TimerValue
        private final int value;

        public OnTimingSelectedListener(MoreChoiceView view, @TimerValue int value) {
            this.viewReference = new WeakReference<>(view);
            this.value = value;
        }

        @Override
        public void onClick(View v) {
            MoreChoiceView view = viewReference.get();
            if (view != null && view.mOnButtonClickListener != null) {
                view.mOnButtonClickListener.onTimingSelected(value);
            }
        }
    }


    /**
     * 重试的点击事件
     */
    public interface OnButtonClickListener {
        /**
         * 取消显示
         */
        void onDismiss();

        void onSpeedSelected(@SpeedValue int value);

        void onTimingSelected(@TimerValue int value);
    }

    /**
     * 设置重试点击事件
     *
     * @param l 重试的点击事件
     */
    public void setOnButtonClickListener(OnButtonClickListener l) {
        mOnButtonClickListener = l;
    }
}
