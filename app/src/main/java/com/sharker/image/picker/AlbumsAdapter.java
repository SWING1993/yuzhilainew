package com.sharker.image.picker;

import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.sharker.R;
import com.sharker.bean.other.Album;
import com.sharker.image.loader.ImageLoaderImpl;
import com.sharker.image.loader.ImageLoaderOptions;

import org.jetbrains.annotations.NotNull;

public class AlbumsAdapter extends
        RecyclerViewCursorAdapter<RecyclerView.ViewHolder> {

    private OnAlbumItemClickListener onAlbumItemClickListener;
    private Context context;

    AlbumsAdapter() {
        super(null);
    }

    public void setOnAlbumItemClickListener(OnAlbumItemClickListener onAlbumItemClickListener) {
        this.onAlbumItemClickListener = onAlbumItemClickListener;
    }

    @NotNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NotNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context)
                .inflate(R.layout.wechat_album_list_item, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    protected void onBindViewHolder(final RecyclerView.ViewHolder holder, Cursor cursor) {
        MyViewHolder viewHolder = (MyViewHolder) holder;
        Album album = Album.valueOf(cursor);
        viewHolder.name.setText(album.getDisplayName(context));
        viewHolder.count.setText(String.format("（%d）", album.getCount()));
        new ImageLoaderImpl().loadImage(context,
                album.getCoverUri(),
                new ImageLoaderOptions.Builder()
                        .placeholder(R.color.colorECECEC)
                        .error(R.color.colorECECEC)
                        .build())
                .into(viewHolder.cover);
        viewHolder.itemView.setOnClickListener(v -> {
            if (onAlbumItemClickListener != null) {
                onAlbumItemClickListener.onItemClick(album, viewHolder.getAdapterPosition());
            }
        });
    }

    @Override
    protected int getItemViewType(int position, Cursor cursor) {
        return 0;
    }

    public interface OnAlbumItemClickListener {
        void onItemClick(Album album, int adapterPosition);
    }

    private static class MyViewHolder extends RecyclerView.ViewHolder {

        private final ImageView cover;
        private final TextView name;
        private final TextView count;

        MyViewHolder(View itemView) {
            super(itemView);
            cover = itemView.findViewById(R.id.album_cover);
            name = itemView.findViewById(R.id.album_name);
            count = itemView.findViewById(R.id.album_media_count);
        }
    }
}
