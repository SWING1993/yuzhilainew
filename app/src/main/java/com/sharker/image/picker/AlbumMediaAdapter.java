/*
 * Copyright 2017 Zhihu Inc.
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
package com.sharker.image.picker;

import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.recyclerview.widget.RecyclerView;

import com.sharker.R;
import com.sharker.bean.other.Item;
import com.sharker.image.loader.ImageLoaderImpl;
import com.sharker.image.loader.ImageLoaderOptions;

import org.jetbrains.annotations.NotNull;


public class AlbumMediaAdapter extends
        RecyclerViewCursorAdapter<RecyclerView.ViewHolder> {
    private OnMediaItemClickListener onMediaClickListener;
    private OnPhotoCapture onPhotoCapture;
    private static final int VIEW_TYPE_CAPTURE = 0x01;
    private static final int VIEW_TYPE_MEDIA = 0x02;
    private Context context;

    AlbumMediaAdapter() {
        super(null);
    }

    public void setOnMediaItemClickListener(OnMediaItemClickListener onMediaClickListener) {
        this.onMediaClickListener = onMediaClickListener;
    }

    public void setOnPhotoCapture(OnPhotoCapture onPhotoCapture) {
        this.onPhotoCapture = onPhotoCapture;
    }

    @NotNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NotNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        if (viewType == VIEW_TYPE_CAPTURE) {
            View v = LayoutInflater.from(context).inflate(R.layout.item_photo_capture, parent, false);
            CaptureViewHolder holder = new CaptureViewHolder(v);
            holder.itemView.setOnClickListener(v1 -> {
                if (onPhotoCapture != null) {
                    onPhotoCapture.capture();
                }
            });
            return holder;
        } else if (viewType == VIEW_TYPE_MEDIA) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_media_grid, parent, false);
            return new MediaViewHolder(v);
        }
        return null;
    }

    @Override
    protected void onBindViewHolder(final RecyclerView.ViewHolder holder, Cursor cursor) {
        if (holder instanceof MediaViewHolder) {
            MediaViewHolder mediaViewHolder = (MediaViewHolder) holder;
            final Item item = Item.valueOf(cursor);
            new ImageLoaderImpl()
                    .loadImage(context, item.getContentUri(),
                            new ImageLoaderOptions.Builder()
                                    .placeholder(R.color.color909090)
                                    .error(R.color.color909090)
                                    .build())
                    .into(mediaViewHolder.mMediaGrid);
            mediaViewHolder.itemView.setOnClickListener(v -> {
                if (onMediaClickListener != null) {
                    onMediaClickListener.onItemClick(item, holder.getAdapterPosition());
                }
            });
        }
    }

    @Override
    public int getItemViewType(int position, Cursor cursor) {
        return Item.valueOf(cursor).isCapture() ? VIEW_TYPE_CAPTURE : VIEW_TYPE_MEDIA;
    }

    public interface OnMediaItemClickListener {
        void onItemClick(Item item, int adapterPosition);
    }

    public interface OnPhotoCapture {
        void capture();
    }

    private static class MediaViewHolder extends RecyclerView.ViewHolder {

        private final ImageView mMediaGrid;

        MediaViewHolder(View itemView) {
            super(itemView);
            mMediaGrid = itemView.findViewById(R.id.cover);
        }
    }

    private static class CaptureViewHolder extends RecyclerView.ViewHolder {

        CaptureViewHolder(View itemView) {
            super(itemView);
        }
    }

}
