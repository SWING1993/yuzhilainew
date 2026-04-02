package com.sharker.image.browse;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.collection.ArrayMap;
import androidx.viewpager.widget.PagerAdapter;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.load.resource.gif.GifDrawable;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.target.Target;
import com.bumptech.glide.request.transition.Transition;
import com.sharker.R;
import com.sharker.util.DensityUtils;
import com.sharker.util.ToastUtils;
import com.common.view.LoadingView;

import java.io.File;
import java.util.List;

public class ImagePreviewAdapter extends PagerAdapter {
    private final Context context;
    private View.OnClickListener onDragFinishListener;
    private OnDragAlphaChangedListener onDragAlphaChangedListener;
    private final float minScale = 1.0f;// 最小缩放倍数
    private final float mediumScale = 3.0f;// 中等缩放倍数
    private final float maxScale = 5.0f;// 最大缩放倍数
    private final List<String> mData;
    private final ArrayMap<String, SubsamplingScaleImageViewDragClose> imageHashMap = new ArrayMap<>();
    private final ArrayMap<String, PhotoView> imageGifHashMap = new ArrayMap<>();

    public ImagePreviewAdapter(Context context, @NonNull List<String> mData) {
        super();
        this.mData = mData;
        this.context = context;
    }

    @Override
    public int getCount() {
        return mData.size();
    }

    @NonNull
    @Override
    public Object instantiateItem(@NonNull ViewGroup container, final int position) {
        View convertView = View.inflate(context, R.layout.item_image_preview, null);
        final LoadingView progressBar = convertView.findViewById(R.id.progress_view);
        final FingerDragHelper fingerDragHelper = convertView.findViewById(R.id.fingerDragHelper);
        final SubsamplingScaleImageViewDragClose imageView = convertView.findViewById(R.id.photo_view);
        final PhotoView imageGif = convertView.findViewById(R.id.gif_view);

        String currentUrl = mData.get(position);

        imageView.setMinimumScaleType(SubsamplingScaleImageViewDragClose.SCALE_TYPE_CENTER_INSIDE);
        imageView.setDoubleTapZoomStyle(SubsamplingScaleImageViewDragClose.ZOOM_FOCUS_CENTER);
        int zoomTransitionDuration = 200;
        imageView.setDoubleTapZoomDuration(zoomTransitionDuration);
        imageView.setMinScale(minScale);
        imageView.setMaxScale(maxScale);
        imageView.setDoubleTapZoomScale(mediumScale);

        imageGif.setZoomTransitionDuration(zoomTransitionDuration);
        imageGif.setMinimumScale(minScale);
        imageGif.setMaximumScale(maxScale);
        imageGif.setScaleType(ImageView.ScaleType.FIT_CENTER);

        imageView.setOnClickListener(v -> {
            if (onDragFinishListener != null) {
                onDragFinishListener.onClick(v);
            }
        });
        imageGif.setOnClickListener(v -> {
            if (onDragFinishListener != null) {
                onDragFinishListener.onClick(v);
            }
        });

        fingerDragHelper.setOnAlphaChangeListener((event, translationY) -> {
            float yAbs = Math.abs(translationY);
            float percent = yAbs / DensityUtils.getDisplayHeight(context);
            float number = 1.0F - percent;

            if (onDragAlphaChangedListener != null) {
                onDragAlphaChangedListener.onDargAlphaChanged(number);
            }

            if (imageGif.getVisibility() == View.VISIBLE) {
                imageGif.setScaleY(number);
                imageGif.setScaleX(number);
            }
            if (imageView.getVisibility() == View.VISIBLE) {
                imageView.setScaleY(number);
                imageView.setScaleX(number);
            }
        });

        imageGifHashMap.remove(currentUrl);
        imageGifHashMap.put(currentUrl, imageGif);

        imageHashMap.remove(currentUrl);
        imageHashMap.put(currentUrl, imageView);

        // 显示加载圈圈
        progressBar.setVisibility(View.VISIBLE);

        // 判断原图缓存是否存在，存在的话，直接显示原图缓存，优先保证清晰。
        boolean isCacheIsGif = ImageUtil.isGifImageWithMime(currentUrl);
        if (isCacheIsGif) {
            loadGifImageSpec(currentUrl, imageView, imageGif, progressBar);
        } else {
            loadImageSpec(currentUrl, imageView, imageGif, progressBar);
        }

        container.addView(convertView);
        return convertView;
    }

    @Override
    public void destroyItem(@NonNull ViewGroup container, int position, @NonNull Object object) {
        String current = mData.get(position);
        try {
            if (imageHashMap != null) {
                SubsamplingScaleImageViewDragClose imageViewDragClose = imageHashMap.get(current);
                if (imageViewDragClose != null) {
                    imageViewDragClose.resetScaleAndCenter();
                    imageViewDragClose.destroyDrawingCache();
                    imageViewDragClose.recycle();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            if (imageGifHashMap != null) {
                PhotoView photoView = imageGifHashMap.get(current);
                if (photoView != null) {
                    photoView.destroyDrawingCache();
                    photoView.setImageBitmap(null);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void setPrimaryItem(@NonNull ViewGroup container, int position, @NonNull final Object object) {
        super.setPrimaryItem(container, position, object);
    }

    @Override
    public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
        return view == object;
    }

    @Override
    public int getItemPosition(@NonNull Object object) {
        return POSITION_NONE;
    }

    public void setOnDragFinishListener(View.OnClickListener onDragFinishListener) {
        this.onDragFinishListener = onDragFinishListener;
    }

    public void setOnDragAlphaChangedListener(OnDragAlphaChangedListener onDragAlphaChangedListener) {
        this.onDragAlphaChangedListener = onDragAlphaChangedListener;
    }

    private void setImageSpec(final String imagePath, final SubsamplingScaleImageViewDragClose imageView) {
        boolean isLongImage = ImageUtil.isLongImage(context, imagePath);
        if (isLongImage) {
            imageView.setMinimumScaleType(SubsamplingScaleImageViewDragClose.SCALE_TYPE_START);
            imageView.setMinScale(ImageUtil.getLongImageMinScale(context, imagePath));
            imageView.setMaxScale(ImageUtil.getLongImageMaxScale(context, imagePath));
            imageView.setDoubleTapZoomScale(ImageUtil.getLongImageMaxScale(context, imagePath));
        } else {
            boolean isWideImage = ImageUtil.isWideImage(imagePath);
            boolean isSmallImage = ImageUtil.isSmallImage(context, imagePath);
            if (isWideImage) {
                imageView.setMinimumScaleType(SubsamplingScaleImageViewDragClose.SCALE_TYPE_CENTER_INSIDE);
                imageView.setMinScale(minScale);
                imageView.setMaxScale(maxScale);
                imageView.setDoubleTapZoomScale(ImageUtil.getWideImageDoubleScale(context, imagePath));
            } else if (isSmallImage) {
                imageView.setMinimumScaleType(SubsamplingScaleImageViewDragClose.SCALE_TYPE_CUSTOM);
                imageView.setMinScale(ImageUtil.getSmallImageMinScale(context, imagePath));
                imageView.setMaxScale(ImageUtil.getSmallImageMaxScale(context, imagePath));
                imageView.setDoubleTapZoomScale(ImageUtil.getSmallImageMaxScale(context, imagePath));
            } else {
                imageView.setMinimumScaleType(SubsamplingScaleImageViewDragClose.SCALE_TYPE_CENTER_INSIDE);
                imageView.setMinScale(minScale);
                imageView.setMaxScale(maxScale);
                imageView.setDoubleTapZoomScale(mediumScale);
            }
        }
    }

    private void loadImageSpec(final String imagePath, final SubsamplingScaleImageViewDragClose imageView,
                               final ImageView imageGif, final LoadingView progressBar) {

        imageGif.setVisibility(View.GONE);
        imageView.setVisibility(View.VISIBLE);

        imageView.setOrientation(SubsamplingScaleImageViewDragClose.ORIENTATION_USE_EXIF);

        Glide.with(context)
                .asFile()
                .load(imagePath)
                .into(new CustomTarget<File>() {
                    @Override
                    public void onResourceReady(@NonNull File resource, @Nullable Transition<? super File> transition) {
                        setImageSpec(resource.getAbsolutePath(), imageView);

                        ImageSource imageSource = ImageSource.uri(Uri.fromFile(resource));
                        if (ImageUtil.isBmpImageWithMime(imagePath)) {
                            imageSource.tilingDisabled();
                        }
                        imageView.setImage(imageSource);
                    }

                    @Override
                    public void onLoadCleared(@Nullable Drawable placeholder) {
                    }

                    @Override
                    public void onLoadFailed(@Nullable Drawable errorDrawable) {
                        progressBar.setVisibility(View.GONE);
                        imageGif.setVisibility(View.GONE);
                        imageView.setVisibility(View.VISIBLE);

                        imageView.setZoomEnabled(false);
                        imageView.setImage(ImageSource.resource(R.mipmap.icon_default_banner));
                        ToastUtils.show(context, "图片加载失败");
                    }
                });
        imageView.setOnImageEventListener(new SubsamplingScaleImageViewDragClose.OnImageEventListener() {
            @Override
            public void onReady() {
                progressBar.setVisibility(View.GONE);
            }

            @Override
            public void onImageLoaded() {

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
    }

    private void loadGifImageSpec(final String imagePath, final SubsamplingScaleImageViewDragClose imageView,
                                  final ImageView imageGif, final LoadingView progressBar) {

        imageGif.setVisibility(View.VISIBLE);
        imageView.setVisibility(View.GONE);

        Glide.with(context)
                .asGif()
                .load(imagePath)
                .apply(new RequestOptions().diskCacheStrategy(DiskCacheStrategy.RESOURCE)
                        .error(R.mipmap.icon_default_banner))
                .listener(new RequestListener<GifDrawable>() {
                    @Override
                    public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<GifDrawable> target,
                                                boolean isFirstResource) {
                        imageGif.setVisibility(View.GONE);
                        imageView.setVisibility(View.VISIBLE);
                        imageView.setImage(ImageSource.resource(R.mipmap.icon_default_banner));
                        return false;
                    }

                    @Override
                    public boolean onResourceReady(GifDrawable resource, Object model, Target<GifDrawable> target,
                                                   DataSource dataSource, boolean isFirstResource) {
                        progressBar.setVisibility(View.GONE);
                        return false;
                    }
                })
                .into(imageGif);
    }

    public interface OnDragAlphaChangedListener {
        void onDargAlphaChanged(float dimen);
    }

}
