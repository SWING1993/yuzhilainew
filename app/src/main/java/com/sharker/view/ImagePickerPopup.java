package com.sharker.view;

import android.annotation.SuppressLint;
import android.content.Context;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sharker.R;
import com.sharker.image.picker.AlbumsAdapter;
import com.sharker.widget.AttachPopupView;

@SuppressLint("ViewConstructor")
public class ImagePickerPopup extends AttachPopupView {
    private final AlbumsAdapter albumAdapter;

    public ImagePickerPopup(@NonNull Context context, AlbumsAdapter albumAdapter) {
        super(context);
        this.albumAdapter = albumAdapter;
    }

    @Override
    protected int getImplLayoutId() {
        return R.layout.popup_album_file;
    }

    @Override
    protected void onCreate() {
        RecyclerView rv = findViewById(R.id.rv);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        rv.setAdapter(albumAdapter);
    }

}
