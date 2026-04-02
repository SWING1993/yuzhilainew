package com.sharker.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.PointF;
import android.graphics.Rect;
import android.graphics.RectF;
import android.net.Uri;
import android.provider.MediaStore;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.constraintlayout.widget.ConstraintLayout;

import com.davemorrissey.labs.subscaleview.ImageSource;
import com.davemorrissey.labs.subscaleview.SubsamplingScaleImageView;
import com.sharker.R;
import com.sharker.util.DensityUtils;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.Timer;
import java.util.TimerTask;

public final class CutterView extends ConstraintLayout {
    private SubsamplingScaleImageView originIV;
    private View frameV;
    private Bitmap resultBitmap;
    private final RectF limitRect = new RectF();
    private boolean inDrag;
    private TimerTask lazyCheck;
    private boolean inCheck;
    private String src;
    private String ratio;
    private float minScale;
    private float maxScale;
    private static final float defaultMinScale = 0.05f;
    private static final float defaultMaxScale = 2.95f;
    private static final int rotation180 = 180;
    private static final int rotation0 = 0;

    public CutterView(Context context) {
        this(context, null);
    }

    public CutterView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public CutterView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs, defStyleAttr);
    }

    public final void setSrc(@NotNull String value) {
        this.src = value;
        this.resolveOrigin();
    }

    public final void setRatio(@NotNull String value) {
        if (value.matches("[0-9]+:[0-9]+")) {
            this.ratio = value;
        } else {
            this.ratio = "1:1";
        }
        if (frameV != null) {
            ConstraintLayout.LayoutParams params = (LayoutParams) frameV.getLayoutParams();
            params.dimensionRatio = ratio;
        }
    }

    public final void setMaxScale(float value) {
        this.maxScale = value > 0 ? value : defaultMaxScale;
        if (this.originIV != null) {
            this.originIV.setMaxScale(this.maxScale);
        }
    }

    public final void setMinScale(float value) {
        this.minScale = value > 0 ? value : defaultMinScale;
        if (this.originIV != null) {
            this.originIV.setMinScale(this.minScale);
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private void init(Context context, AttributeSet attrs, int defStyle) {
        View.inflate(this.getContext(), R.layout.view_cutter, this);
        this.frameV = this.findViewById(R.id.cutter_frame);
        this.originIV = this.findViewById(R.id.cutter_origin);
        this.originIV.setMinimumScaleType(SubsamplingScaleImageView.SCALE_TYPE_CUSTOM);
        TypedArray a = this.getContext().obtainStyledAttributes(attrs, R.styleable.CutterView, defStyle, 0);
        this.ratio = a.getString(R.styleable.CutterView_ratio);
        if (this.ratio == null) {
            this.ratio = "1:1";
        }
        this.maxScale = a.getDimension(R.styleable.CutterView_maxScale, defaultMaxScale);
        this.minScale = a.getDimension(R.styleable.CutterView_minScale, defaultMinScale);
        a.recycle();

        ConstraintLayout.LayoutParams params = (LayoutParams) this.frameV.getLayoutParams();
        params.dimensionRatio = this.ratio;
        this.originIV.setOnImageEventListener(new SubsamplingScaleImageView.OnImageEventListener() {


            @Override
            public void onImageLoaded() {
                if (originIV.getOrientation() == rotation0 || originIV.getOrientation() == rotation180) {
                    originIV.setScaleAndCenter((float) DensityUtils.getDisplayWidth(context) / originIV.getSWidth(),
                            new PointF(originIV.getSWidth() / 2f, originIV.getSHeight() / 2f));
                    setMinScale(Math.max(
                            Math.max((float) frameV.getWidth() / originIV.getSWidth(),
                                    (float) frameV.getHeight() / originIV.getSHeight()),
                            defaultMinScale));
                } else {
                    originIV.setScaleAndCenter((float) DensityUtils.getDisplayWidth(context) / originIV.getSHeight(),
                            new PointF(originIV.getSHeight() / 2f, originIV.getSWidth() / 2f));
                    setMinScale(Math.max(
                            Math.max((float) frameV.getWidth() / originIV.getSHeight(),
                                    (float) frameV.getHeight() / originIV.getSWidth()),
                            defaultMinScale));
                }
                setMaxScale(Math.max(minScale, maxScale));
            }

            @Override
            public void onReady() {

            }

            @Override
            public void onPreviewLoadError(Exception e) {

            }

            @Override
            public void onImageLoadError(Exception e) {

            }

            @Override
            public void onTileLoadError(Exception e) {

            }

            @Override
            public void onPreviewReleased() {

            }
        });
        this.originIV.setOnStateChangedListener(new SubsamplingScaleImageView.OnStateChangedListener() {
            @Override
            public void onScaleChanged(float newScale, int origin) {

            }

            @Override
            public void onCenterChanged(PointF newCenter, int origin) {
                if (!inDrag && !inCheck) {
                    if (lazyCheck != null) {
                        lazyCheck.cancel();
                        lazyCheck = null;
                    }
                    lazyCheck = new TimerTask() {
                        @Override
                        public void run() {
                            if (!inDrag && !inCheck) {
                                inCheck = true;
                                resolvePositionCheck();
                            }
                        }
                    };
                    new Timer().schedule(lazyCheck, 100);
                }
            }
        });
        this.originIV.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    inDrag = true;
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    inDrag = false;
                    inCheck = false;
                    if (lazyCheck != null) {
                        lazyCheck.cancel();
                        lazyCheck = null;
                    }
                    lazyCheck = new TimerTask() {
                        @Override
                        public void run() {
                            if (!inDrag && !inCheck) {
                                inCheck = true;
                                resolvePositionCheck();
                            }
                        }
                    };
                    new Timer().schedule(lazyCheck, 100);
            }
            return false;
        });
    }

    private void resolveOrigin() {
        if (src.length() != 0 && originIV != null) {
            originIV.setImage(ImageSource.uri(src));
            originIV.setPanLimit(SubsamplingScaleImageView.PAN_LIMIT_OUTSIDE);
        }
    }

    public final Bitmap shutter() {
        if (resultBitmap != null && !resultBitmap.isRecycled()) {
            this.resultBitmap.recycle();
        }
        if (originIV != null) {
            PointF center = originIV.getCenter();
            if (center != null && frameV != null) {
                Rect cut = new Rect(
                        (int) (center.x - frameV.getWidth() / 2 / originIV.getScale()),
                        (int) (center.y - frameV.getHeight() / 2 / originIV.getScale()),
                        (int) (center.x + frameV.getWidth() / 2 / originIV.getScale()),
                        (int) (center.y + frameV.getHeight() / 2 / originIV.getScale())
                );
                Bitmap bitmap;
                try {
                    bitmap = MediaStore.Images.Media.getBitmap(getContext().getContentResolver(), Uri.parse(src));
                } catch (IOException e) {
                    return null;
                }
                Matrix matrix = new Matrix();
                matrix.postRotate(originIV.getOrientation());
                Bitmap rotatedBitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
                resultBitmap = Bitmap.createBitmap(rotatedBitmap,
                        Math.max(cut.left, 0), Math.max(cut.top, 0),
                        Math.min(cut.right - cut.left, rotatedBitmap.getWidth()),
                        Math.min(cut.bottom - cut.top, rotatedBitmap.getHeight()), null, true);
                if (bitmap != resultBitmap && !bitmap.isRecycled()) {
                    bitmap.recycle();
                }
                if (rotatedBitmap != resultBitmap && !rotatedBitmap.isRecycled()) {
                    rotatedBitmap.recycle();
                }
                return resultBitmap;
            }
        }
        return null;
    }

    public final void reset() {
        if (originIV != null) {
            originIV.setOrientation(rotation0);
            originIV.setScaleAndCenter(
                    (float) DensityUtils.getDisplayWidth(getContext()) / originIV.getSWidth(),
                    new PointF(originIV.getSWidth() / 2f, originIV.getSHeight() / 2f));
        }
    }

    public final void rotate(int rotate) {
        if (originIV != null) {
            originIV.setOrientation(rotate);
            if (rotate == rotation0 || rotate == rotation180) {
                originIV.setScaleAndCenter(
                        (float) DensityUtils.getDisplayWidth(getContext()) / originIV.getSWidth(),
                        new PointF(originIV.getSWidth() / 2f, originIV.getSHeight() / 2f));
                setMinScale(Math.max(Math.max((float) frameV.getWidth() / originIV.getSWidth(),
                        (float) frameV.getHeight() / originIV.getSHeight()), defaultMinScale));
            } else {
                originIV.setScaleAndCenter((float) DensityUtils.getDisplayWidth(getContext()) / originIV.getSWidth(),
                        new PointF(originIV.getSHeight() / 2f, originIV.getSWidth() / 2f));
                setMinScale(Math.max(Math.max((float) frameV.getWidth() / originIV.getSHeight(),
                        (float) frameV.getHeight() / originIV.getSWidth()), defaultMinScale));
            }
            setMaxScale(Math.max(minScale, maxScale));
        }
    }

    private void resolvePositionCheck() {
        if (originIV == null) {
            return;
        }
        PointF center = originIV.getCenter();
        if (center == null) {
            return;
        }
        float x, y;
        if (originIV.getOrientation() == rotation0 || originIV.getOrientation() == rotation180) {
            float left = (float) frameV.getWidth() / 2 / originIV.getScale();
            float top = (float) frameV.getHeight() / 2 / originIV.getScale();
            float right = left + (originIV.getSWidth() * originIV.getScale() - frameV.getWidth()) / originIV.getScale();
            float bottom = top + (originIV.getSHeight() * originIV.getScale() - frameV.getHeight()) / originIV.getScale();
            limitRect.set(left, top, right, bottom);
            if (center.x < limitRect.left) {
                if (originIV.getSWidth() * originIV.getScale() < frameV.getWidth()) {
                    x = Math.max(center.x, limitRect.right);
                } else {
                    x = limitRect.left;
                }
            } else if (center.x > limitRect.right) {
                if (originIV.getSWidth() * originIV.getScale() < frameV.getWidth()) {
                    x = limitRect.left;
                } else {
                    x = limitRect.right;
                }
            } else {
                x = center.x;
            }
            if (center.y < limitRect.top) {
                if (originIV.getSHeight() * originIV.getScale() < frameV.getHeight()) {
                    y = Math.max(center.y, limitRect.bottom);
                } else {
                    y = limitRect.top;
                }
            } else if (center.y > limitRect.bottom) {
                if (originIV.getSHeight() * originIV.getScale() < frameV.getHeight()) {
                    y = limitRect.top;
                } else {
                    y = limitRect.bottom;
                }
            } else {
                y = center.y;
            }
        } else {
            float left = (float) frameV.getWidth() / 2 / originIV.getScale();
            float top = (float) frameV.getHeight() / 2 / originIV.getScale();
            float right = left + (originIV.getSHeight() * originIV.getScale() - frameV.getWidth()) / originIV.getScale();
            float bottom = top + (originIV.getSWidth() * originIV.getScale() - frameV.getHeight()) / originIV.getScale();
            limitRect.set(left, top, right, bottom);
            if (center.x < limitRect.left) {
                if (originIV.getSHeight() * originIV.getScale() < frameV.getWidth()) {
                    x = Math.max(center.x, limitRect.right);
                } else {
                    x = limitRect.left;
                }
            } else if (center.x > limitRect.right) {
                if (originIV.getSHeight() * originIV.getScale() < frameV.getWidth()) {
                    x = limitRect.left;
                } else {
                    x = limitRect.right;
                }
            } else {
                x = center.x;
            }
            if (center.y < limitRect.top) {
                if (originIV.getSWidth() * originIV.getScale() < frameV.getHeight()) {
                    y = Math.max(center.y, limitRect.bottom);
                } else {
                    y = limitRect.top;
                }
            } else if (center.y > limitRect.bottom) {
                if (originIV.getSWidth() * originIV.getScale() < frameV.getHeight()) {
                    y = limitRect.top;
                } else {
                    y = limitRect.bottom;
                }
            } else {
                y = center.y;
            }
        }
        if (x != center.x || y != center.y) {
            post(() -> {
                if (originIV != null) {
                    SubsamplingScaleImageView.AnimationBuilder builder = originIV.animateCenter(new PointF(x, y));
                    if (builder != null) {
                        builder.withDuration(100)
                                .withEasing(SubsamplingScaleImageView.EASE_OUT_QUAD)
                                .withInterruptible(false)
                                .start();
                    }
                }
            });
        }
    }

    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (resultBitmap != null && !resultBitmap.isRecycled()) {
            resultBitmap.recycle();
        }
        if (lazyCheck != null) {
            lazyCheck.cancel();
            lazyCheck = null;
        }
    }
}