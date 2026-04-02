package com.sharker.image.picker;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Space;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sharker.R;
import com.sharker.base.BaseActivity;
import com.sharker.bean.other.Album;
import com.sharker.ui.main.ScanActivity;
import com.sharker.util.PermissionManager;
import com.sharker.util.StatusBarUtil;
import com.sharker.util.TopPopup;
import com.sharker.view.ImagePickerPopup;
import com.sharker.widget.AttachPopupView;

import org.jetbrains.annotations.NotNull;

import java.io.File;

import butterknife.BindView;
import butterknife.OnClick;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

public class AlbumSelectActivity extends BaseActivity implements CursorCallbacks {
    private static final int REQUEST_TAKE_PHOTO_CODE = 1000;
    @BindView(R.id.tv_spinner)
    TextView tvSpinner;
    @BindView(R.id.space)
    Space space;
    @BindView(R.id.rv_album)
    RecyclerView rvAlbum;

    private PermissionManager permissionManager = new PermissionManager(this);
    private TopPopup topPopup;
    private final AlbumMediaCollection albumMediaCollection = new AlbumMediaCollection();
    private final AlbumCollection mAlbumCollection = new AlbumCollection();
    private AlbumsAdapter albumAdapter;
    private AlbumMediaAdapter albumMediaAdapter;
    private Uri uri;
    private ImagePickerPopup popup;

    @Override
    public int layout() {
        return R.layout.activity_album_select;
    }

    private Bundle savedInstanceState1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        savedInstanceState1 = savedInstanceState;

        mAlbumCollection.onCreate(AlbumSelectActivity.this, AlbumSelectActivity.this);
        mAlbumCollection.onRestoreInstanceState(savedInstanceState1);

        checkCameraPermission(Manifest.permission.READ_EXTERNAL_STORAGE);
//        mAlbumCollection.loadAlbums();
    }

    @Override
    protected void setStatusBar() {
        StatusBarUtil.setColor(this, Color.parseColor("#343434"), 0);
        StatusBarUtil.setDarkMode(this);
    }

    private ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), it -> {
        (new Handler()).postDelayed((Runnable) (new Runnable() {
            public final void run() {
                synchronized (this) {
                    checkCameraPermission(Manifest.permission.READ_EXTERNAL_STORAGE);
                }
            }
        }), 100L);
    });

    private void checkCameraPermission(String permission) {

        topPopup = new TopPopup();
        this.permissionManager.setPermissionCallback(new PermissionManager.PermissionCallback() {
            public void onPermissionGranted(@NotNull String permission) {
                switch (permission) {
                    case Manifest.permission.READ_EXTERNAL_STORAGE:

                        topPopup.dismissPopup();
                       mAlbumCollection.loadAlbums();
                      //  mAlbumCollection.restartLoader();
                        break;
                    case Manifest.permission.CAMERA:
                        takePhoto();
                        topPopup.dismissPopup();
                        break;
                }
            }

            public void onPermissionDenied(@NotNull String permission) {

                topPopup.dismissPopup();
                switch (permission) {
                    case Manifest.permission.READ_EXTERNAL_STORAGE:
                          finish();
                        break;
                    case Manifest.permission.CAMERA:

                        break;
                }
            }

            public void onPermissionDeniedPermanently(@NotNull String permission) {
                topPopup.dismissPopup();
                switch (permission) {
                    case Manifest.permission.READ_EXTERNAL_STORAGE:

                        permissionManager.navigateToAppSettings(activityResultLauncher, permission, "0");
                        break;
                    case Manifest.permission.CAMERA:
                        permissionManager.navigateToAppSettings(activityResultLauncher, permission, "1");
                        break;
                }


            }
        });
        if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
            space.post(new Runnable() {
                @Override
                public void run() {
                    topPopup.showPopup(space, AlbumSelectActivity.this, TopPopup.getTextHead(permission), TopPopup.getTextContent(permission));
                }
            });
            // topPopup.showPopup(space, AlbumSelectActivity.this, TopPopup.getTextHead(permission), TopPopup.getTextContent(permission));
            permissionManager.requestPermission(permission);
        } else {
            switch (permission) {
                case Manifest.permission.READ_EXTERNAL_STORAGE:
                    topPopup.dismissPopup();
                   // mAlbumCollection.restartLoader();
                    mAlbumCollection.loadAlbums();
                    break;
                case Manifest.permission.CAMERA:
                    takePhoto();
                    topPopup.dismissPopup();
            }
        }

    }

    @Override
    protected void init() {
        albumAdapter = new AlbumsAdapter();
        albumMediaAdapter = new AlbumMediaAdapter();

        rvAlbum.setLayoutManager(new GridLayoutManager(this, 4));
        rvAlbum.setAdapter(albumMediaAdapter);

        albumAdapter.setOnAlbumItemClickListener((album, adapterPosition) -> {
            tvSpinner.setText(album.getDisplayName(this));
            albumMediaCollection.reload(album, true);
            if (popup != null) {
                popup.dismiss();
            }
        });
        albumMediaAdapter.setOnMediaItemClickListener((item, adapterPosition) -> {
            uri = item.getContentUri();
            choose();
        });
        albumMediaAdapter.setOnPhotoCapture(this::check);

    }

    private void check() {
        checkCameraPermission(Manifest.permission.CAMERA);
    }

    @OnClick(R.id.ib_navigation)
    public void back() {
        onBackPressed();
    }

    private void choose() {
        Intent intent = getIntent();
        intent.putExtra("uri", uri.toString());
        setResult(RESULT_OK, intent);
        onBackPressed();
    }

    @OnClick({R.id.tv_spinner})
    public void select() {
        if (popup == null) {
            popup = new ImagePickerPopup(this, albumAdapter);
            popup.setAnchor(space);
            popup.setCallback(new AttachPopupView.SimpleCallback() {
                @Override
                public void onShow() {
                    tvSpinner.setSelected(true);
                }

                @Override
                public void onDismiss() {
                    tvSpinner.setSelected(false);
                }
            });
        }
        if (tvSpinner.isSelected()) {
            popup.dismiss();
        } else {
            popup.show();
        }
    }

    @Override
    public void onCursorLoad(int type, Cursor cursor) {
        if (type == 0) {
//            checkCameraPermission(Manifest.permission.READ_EXTERNAL_STORAGE);
            albumAdapter.swapCursor(cursor);
            // select default album.
            Handler handler = new Handler(Looper.getMainLooper());
            handler.post(() -> {
                cursor.moveToPosition(mAlbumCollection.getCurrentSelection());
                Album album = Album.valueOf(cursor);
                if (album.isAll()) {
                    album.addCaptureCount();
                }
                tvSpinner.setText(album.getDisplayName(this));
                albumMediaCollection.onCreate(this, this);
                albumMediaCollection.load(album, true);
                albumMediaCollection.reload(album, true);
            });
        } else if (type == 1) {
            albumMediaAdapter.swapCursor(cursor);


        }
    }

    @Override
    public void onCursorReset(int type) {
        System.out.println("hhhhhhhhonCursorReset");
        if (type == 0) {
            albumAdapter.swapCursor(null);
        } else {
            albumMediaAdapter.swapCursor(null);
        }
    }

    private void takePhoto() {
        // 步骤一：创建存储照片的文件
        File file = new File(getExternalCacheDir(), "/icon_consult_bg/" + System.currentTimeMillis() + ".jpg");
        if (!file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            //步骤二：Android 7.0及以上获取文件 Uri
            uri = FileProvider.getUriForFile(this, "com.sharker.fileProvider", file);
        } else {
            //步骤三：获取文件Uri
            uri = Uri.fromFile(file);
        }
        //步骤四：调取系统拍照
        Intent intent = new Intent("android.media.action.IMAGE_CAPTURE");
        intent.putExtra(MediaStore.EXTRA_OUTPUT, uri);
        startActivityForResult(intent, REQUEST_TAKE_PHOTO_CODE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_TAKE_PHOTO_CODE && resultCode == RESULT_OK) {
            choose();
        } else if (requestCode == 1 && resultCode == RESULT_OK) {
            setResult(RESULT_OK, data);
        }
    }

    @Override
    protected void onDestroy() {
//        if (mAlbumCollection != null) {
//            mAlbumCollection.onDestroy();
//        }
//        if (albumMediaCollection != null) {
//            albumMediaCollection.onDestroy();
//        }

        super.onDestroy();
    }

}
