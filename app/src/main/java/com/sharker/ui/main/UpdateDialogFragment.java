package com.sharker.ui.main;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.text.method.ScrollingMovementMethod;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.annotation.IntDef;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.sharker.R;
import com.sharker.bean.other.AppUpdate;
import com.sharker.util.AppUtil;
import com.sharker.util.FileUtil;
import com.sharker.util.ToastUtils;
import com.sharker.view.NumberProgressBar;

import java.io.File;
import java.io.IOException;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.Objects;

import timber.log.Timber;

/**
 * A simple {@link Fragment} subclass.
 */
public class UpdateDialogFragment extends DialogFragment implements
        View.OnClickListener, UpdateDownloadContract.View {
    public static final int BEFORE_DOWNLOAD = 0x001;
    public static final int DOWNLOADING = 0x002;
    public static final int DOWNLOADED = 0x003;

    private TextView bnCancel;
    private TextView bnSure;
    private NumberProgressBar mNumberProgressBar;

    private UpdateDownloadPresenter presenter;
    private Activity supportActivity;
    private AppUpdate appUpdate;
    private File downloadFile;
    @UpdateState
    private int updateState = BEFORE_DOWNLOAD;

    public UpdateDialogFragment() {
        // Required empty public constructor
    }

    public static UpdateDialogFragment getInstance(AppUpdate appUpdate) {
        UpdateDialogFragment fragment = new UpdateDialogFragment();
        Bundle bundle = new Bundle();
        bundle.putParcelable("update", appUpdate);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        supportActivity = (Activity) context;
    }

    @Override
    public void onDetach() {
        super.onDetach();
        supportActivity = null;
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        try {
            requireDialog().setCanceledOnTouchOutside(false);
            requireDialog().setOnKeyListener((dialog, keyCode, event) -> {
                if (keyCode == KeyEvent.KEYCODE_BACK
                        && appUpdate != null
                        && appUpdate.getUpdateStrategy() == 2) {
                    //返回桌面
                    startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME));
                    return true;
                }
                return false;
            });
            Window window = requireDialog().getWindow();
            Objects.requireNonNull(window).setBackgroundDrawableResource(R.drawable.bg_dialog_radius_5);
            WindowManager.LayoutParams lp = Objects.requireNonNull(window).getAttributes();
            lp.width = WindowManager.LayoutParams.MATCH_PARENT;
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
            lp.gravity = Gravity.CENTER;
        } catch (NullPointerException | IllegalStateException e) {
            Timber.e(e);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_update_dialog, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TextView version = view.findViewById(R.id.version);
        TextView content = view.findViewById(R.id.content);
        bnCancel = view.findViewById(R.id.bn_cancel);
        bnSure = view.findViewById(R.id.bn_sure);
        mNumberProgressBar = view.findViewById(R.id.npb);
        mNumberProgressBar.setMax(100);
        mNumberProgressBar.setReachedBarColor(ContextCompat.getColor(supportActivity, R.color.main_color));
        mNumberProgressBar.setUnreachedBarColor(Color.parseColor("#DDDDDD"));
        bnCancel.setOnClickListener(this);
        bnSure.setOnClickListener(this);
        if (getArguments() == null) {
            return;
        }
        appUpdate = getArguments().getParcelable("update");
        if (appUpdate == null) {
            return;
        }
        version.setText(appUpdate.getLatestVersionId());
        content.setMovementMethod(ScrollingMovementMethod.getInstance());
        content.setText(appUpdate.getLatestVersionDesc());
        mNumberProgressBar.setVisibility(View.GONE);
        bnSure.setVisibility(View.VISIBLE);
        if (appUpdate != null && appUpdate.getUpdateStrategy() == 1) {
            bnCancel.setVisibility(View.VISIBLE);
        } else if (appUpdate != null && appUpdate.getUpdateStrategy() == 2) {
            bnCancel.setVisibility(View.GONE);
        }
        presenter = new UpdateDownloadPresenter(this);
    }

    @Override
    public void onResume() {
        super.onResume();
        checkDownloadState();
        if (updateState == DOWNLOADED) {
            bnSure.setText(getString(R.string.install));
        } else {
            bnSure.setText(getString(R.string.right_update));
        }
    }

    /**
     * 遍历下载目录下所有文件并判断是否已下载
     */
    @SuppressWarnings("ResultOfMethodCallIgnored")
    private void checkDownloadState() {
        String apkPath = FileUtil.getFilePath(supportActivity, Environment.DIRECTORY_DOWNLOADS);
        File file = new File(apkPath);
        if (!file.exists()) {
            file.mkdirs();
        }
        File[] fs = file.listFiles();
        if (fs == null) {
            updateState = BEFORE_DOWNLOAD;
            return;
        }
        for (File f : fs) {
            if (!f.isDirectory() &&
                    compare(supportActivity, FileUtil.getApkInfo(supportActivity, f.getAbsolutePath()))) {
                updateState = DOWNLOADED;
                downloadFile = f;
                return;
            }
        }
        updateState = BEFORE_DOWNLOAD;
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.bn_cancel:
                dismiss();
                break;
            case R.id.bn_sure:
                if (updateState == DOWNLOADED) {
                    install();
                } else {
                    download();
                }
                break;
        }
    }

    @SuppressWarnings("ResultOfMethodCallIgnored")
    private void download() {
        File appDir = new File(FileUtil.getFilePath(supportActivity, Environment.DIRECTORY_DOWNLOADS));
        if (!appDir.exists()) {
            appDir.mkdirs();
        }
        downloadFile = new File(appDir + File.separator + "yuzhilai.apk");
        try {
            if (!appDir.exists()) {
                appDir.createNewFile();
            }
            bnSure.setVisibility(View.GONE);
            bnCancel.setVisibility(View.GONE);
            mNumberProgressBar.setVisibility(View.VISIBLE);
            presenter.download(this, AppUtil.unitUrl(appUpdate.getAndroidDownloadUrl()), downloadFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void install() {
        Intent install = new Intent(Intent.ACTION_VIEW);
        Uri uri = FileProvider.getUriForFile(supportActivity,
                supportActivity.getPackageName() + ".fileProvider", downloadFile);
        install.setDataAndType(uri, "application/vnd.android.package-archive");
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            install.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        } else {
            install.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        }
        startActivity(install);
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !supportActivity.getPackageManager().canRequestPackageInstalls()) {//8.0
//            new AlertDialog.MessageBuilder(getContext())
//                    .setTitle(getString(R.string.tip))
//                    .setContent("应用更新需要打开未知来源权限，请去设置中开启权限")
//                    .setOnConfirmClickListener(v1 -> {
//                        Uri packageURI = Uri.parse("package:" + supportActivity.getPackageName());
//                        Intent intent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, packageURI);
//                        startActivityForResult(intent, 1);
//                    })
//                    .setOnCancelClickListener(null)
//                    .show();
//        } else {
//            Intent intent = new Intent(Intent.ACTION_VIEW);
//            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
//                //区别于 FLAG_GRANT_READ_URI_PERMISSION 跟 FLAG_GRANT_WRITE_URI_PERMISSION， URI权限会持久存在即使重启，直到明确的用 revokeUriPermission(Uri, int) 撤销。 这个flag只提供可能持久授权。但是接收的应用必须调用ContentResolver的takePersistableUriPermission(Uri, int)方法实现
//                intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
//                Uri fileUri = FileProvider.getUriForFile(supportActivity, supportActivity.getApplicationContext().getPackageName() + ".fileProvider", file);
//                intent.setDataAndType(fileUri, "application/vnd.android.package-archive");
//            } else {
//                intent.setDataAndType(Uri.fromFile(file), "application/vnd.android.package-archive");
//            }
//            if (supportActivity.getPackageManager().queryIntentActivities(intent, 0).size() > 0) {
//                startActivity(intent);
//            }
//        }
    }

    /**
     * 创建通知
     */
//    private void setUpNotification() {
//        mBuilder = new NotificationCompat.Builder(this, Constant.NOTIFICATION_CHANNEL_ID);
//        mBuilder.setContentTitle("开始下载")
//                .setContentText("正在连接服务器")
//                .setSmallIcon(R.mipmap.icon_yuzhilai_normal)
//                .setLargeIcon(BitmapFactory.decodeResource(getResources(), R.mipmap.icon_yuzhilai_normal))
//                .setOngoing(true)
//                .setAutoCancel(true)
//                .setWhen(System.currentTimeMillis());
//        mNotificationManager.notify(Constant.NOTIFY_ID, mBuilder.build());
//        startForeground(Constant.NOTIFY_ID, mBuilder.build());
//    }

//    private void stop(String contentText) {
//        if (mBuilder != null) {
//            mBuilder.setContentTitle(getString(R.string.app_name))
//                    .setContentText(contentText);
//            Notification notification = mBuilder.build();
//            notification.flags = Notification.FLAG_AUTO_CANCEL;
//            mNotificationManager.notify(Constant.NOTIFY_ID, notification);
//        }
//        stopSelf();
//    }

//      if (mBuilder != null) {
//        mBuilder.setContentTitle("正在下载：" + getString(R.string.app_name))
//                .setContentText(progress + "%")
//                .setProgress(100, progress, false)
//                .setWhen(System.currentTimeMillis());
//        Notification notification = mBuilder.build();
//        notification.flags = Notification.FLAG_AUTO_CANCEL | Notification.FLAG_ONLY_ALERT_ONCE;
//        mNotificationManager.notify(Constant.NOTIFY_ID, notification);
//    }
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        presenter.detach();
    }

    public void show(FragmentManager manager) {
        super.show(manager, "update");
    }

    /**
     * 比较APK的信息
     */
    private boolean compare(Context context, PackageInfo apkInfo) {
        String localPackageName = context.getPackageName();
        if (apkInfo != null && localPackageName.equals(apkInfo.packageName)) {
            //如果下载的APK版本名与要更新的版本名一致，返回true
            return apkInfo.versionName.equals(appUpdate.getLatestVersionId());
        }
        return false;
    }

    @Override
    public void onProgress(long read, long count, boolean done) {
        mNumberProgressBar.setProgress(Math.round((float) read / count * 100));

    }

    @Override
    public void onError(String error) {
        ToastUtils.show(supportActivity, "下载失败");
        dismiss();
    }

    @Override
    public void onSuccess() {
        mNumberProgressBar.setVisibility(View.GONE);
        bnSure.setVisibility(View.VISIBLE);
        bnCancel.setVisibility(View.VISIBLE);
        bnSure.setText(getString(R.string.install));
        install();
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({BEFORE_DOWNLOAD, DOWNLOADING, DOWNLOADED})
    public @interface UpdateState {
        int value() default BEFORE_DOWNLOAD;
    }
}


