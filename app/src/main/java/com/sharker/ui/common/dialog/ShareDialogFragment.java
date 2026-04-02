package com.sharker.ui.common.dialog;


import static com.sharker.util.AppUtil.copyUrl;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;

import com.sharker.R;
import com.sharker.bean.other.ShareItem;
import com.sharker.util.CheckClickUtils;
import com.sharker.util.FileUtil;
import com.sharker.util.PermissionUtils;
import com.sharker.util.RxLifecycleUtils;
import com.sharker.util.ShareUtil;
import com.sharker.util.ToastUtils;
import com.tbruyelle.rxpermissions2.RxPermissions;
import com.umeng.socialize.UMShareAPI;
import com.umeng.socialize.bean.SHARE_MEDIA;


/**
 * A simple {@link Fragment} subclass.
 */
public class ShareDialogFragment extends DialogFragment implements View.OnClickListener {
    private static final int REQUEST_SAVE = 0x001;
    private static final int REQUEST_SHARE = 0x002;
    private ShareItem item;
    private FragmentActivity activity;
    private RxPermissions rxPermissions;

    public ShareDialogFragment() {
        // Required empty public constructor
    }

    public static ShareDialogFragment getInstance() {
        return new ShareDialogFragment();
    }

    public void setShareItem(ShareItem item) {
        this.item = item;
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        Window window = getDialog() == null ? null : getDialog().getWindow();
        if (window != null) {
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.gravity = Gravity.BOTTOM;
            lp.width = WindowManager.LayoutParams.MATCH_PARENT;
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
            window.setAttributes(lp);
        }
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        this.activity = (FragmentActivity) context;
    }

    @Override
    public void onDetach() {
        super.onDetach();
        this.activity = null;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, R.style.BottomDialog);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_share_dialog, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        rxPermissions = new RxPermissions(this);
        TextView tvSave = view.findViewById(R.id.tv_save);
        tvSave.setVisibility((item != null && item.getBitmap() != null) ?
                View.VISIBLE : View.GONE);
        view.findViewById(R.id.tv_wx).setOnClickListener(this);
        view.findViewById(R.id.tv_wx_circle).setOnClickListener(this);
        tvSave.setOnClickListener(this);
        view.findViewById(R.id.tv_cancel).setOnClickListener(this);
        view.findViewById(R.id.tv_copy).setOnClickListener(this);

    }

    private void share(SHARE_MEDIA media) {
        if (item != null) {
            if (!UMShareAPI.get(activity).isInstall(activity, media)) {
                if (SHARE_MEDIA.WEIXIN == media || SHARE_MEDIA.WEIXIN_CIRCLE == media) {
                    ToastUtils.show(activity, "您还未安装微信");
                }
            } else {
                if (item.getBitmap() != null) {
                    ShareUtil.openImage(activity, item.getBitmap(), media);
                } else {
                    ShareUtil.openShare(activity, item.getLink(), item.getTitle(),
                            item.getDesc(), item.getImgUrl(), media);
                }
            }
        }
    }
    // 这里是示意代码，具体请替换为应用统一的权限说明样式
    private void showDialog(Context context, String permission) {
        final AlertDialog.Builder normalDialog = new AlertDialog.Builder(context);
        normalDialog.setTitle("即将进行敏感权限授权");
        normalDialog.setMessage(permission + "权限作用：为了帮您实现分享照片、访问照片、保存照片等功能" );
        normalDialog.setPositiveButton("确定",
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // 用户同意申请权限，执行权限申请操作
                        rxPermissions.request(Manifest.permission.READ_EXTERNAL_STORAGE)
                                .as(RxLifecycleUtils.bindLifecycle(ShareDialogFragment.this)).subscribe(aBoolean -> {
                                    if (aBoolean) {
                                        FileUtil.saveBitmapToLocal(activity,
                                                "yuzhilai_share" + System.currentTimeMillis() + ".jpg",
                                                item.getBitmap(), activity);
                                        dismiss();
                                    } else {
                                        if (ActivityCompat.shouldShowRequestPermissionRationale(
                                                (Activity) getContext(), Manifest.permission.READ_EXTERNAL_STORAGE
                                        )
                                        ) {
                                            System.out.println("1111111111111111");
                                            //只要有一个权限被拒绝，就会执行
                                            Toast.makeText(requireContext(), "您未授权储存权限无法保存图片，请允许权限", Toast.LENGTH_SHORT).show();
                                            // 用户之前拒绝了权限，但未选择不再询问
                                            // 可以在这里显示解释为什么需要这个权限

                                        } else {
                                            // 用户选择了不再询问或者这是第一次请求
                                            // 可以在这里引导用户去设置页面手动开启权限
                                            final AlertDialog.Builder normalDialog = new AlertDialog.Builder(context);
                                            normalDialog.setMessage(permission + "需要您授权相册权限,请在系统设置中开启" );
                                            normalDialog.setPositiveButton("去设置",
                                                    new DialogInterface.OnClickListener() {
                                                        @Override
                                                        public void onClick(DialogInterface dialog, int which) {
                                                            Intent intent = new Intent();
                                                            intent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                                                            Uri uri = Uri.fromParts("package", context.getPackageName(), null);
                                                            intent.setData(uri);
                                                            startActivity(intent);
                                                        }
                                                    });
                                            normalDialog.setNegativeButton("取消",
                                                    new DialogInterface.OnClickListener() {
                                                        @Override
                                                        public void onClick(DialogInterface dialog, int which) {
                                                            // 用户不同意申请权限，停止权限申请操作
                                                        }
                                                    });
                                            // 显示
                                            normalDialog.show();
                                            System.out.println("1111111111111111222");


                                        }

                                    }
                                });
                    }
                });
        normalDialog.setNegativeButton("取消",
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // 用户不同意申请权限，停止权限申请操作

                    }
                });
        // 显示
        normalDialog.show();
    }
    private void saveImage() {
        if (item != null) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {

                if (ContextCompat.checkSelfPermission(
                        getContext(), Manifest.permission.READ_EXTERNAL_STORAGE
                ) != PackageManager.PERMISSION_GRANTED
                ) {
                    showDialog(getContext(),"存储权限");
                } else {
                    // 权限已授予，直接调用回调
                    FileUtil.saveBitmapToLocal(activity,
                            "yuzhilai_share" + System.currentTimeMillis() + ".jpg",
                            item.getBitmap(), activity);
                    dismiss();
                }
            } else {
                FileUtil.saveBitmapToLocalByQ(activity,
                        "yuzhilai_share" + System.currentTimeMillis() + ".jpg",
                        item.getBitmap(), activity);
                dismiss();
            }
        }
    }

    public void show(@NonNull FragmentManager manager) {
        if (item != null) {
            try {
                //在每个add事务前增加一个remove事务，防止连续的add
                manager.beginTransaction().remove(this).commit();
                super.show(manager, "share");
            } catch (Exception e) {
                //同一实例使用不同的tag会异常,这里捕获一下
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onClick(View view) {
        if (CheckClickUtils.isInvalidClick(view)) {
            return;
        }
        switch (view.getId()) {
            case R.id.tv_wx:
                share(SHARE_MEDIA.WEIXIN);
                dismiss();
                break;
            case R.id.tv_wx_circle:
                share(SHARE_MEDIA.WEIXIN_CIRCLE);
                dismiss();
                break;
            case R.id.tv_save:
                saveImage();
                break;
            case R.id.tv_cancel:
                dismiss();
                break;
            case R.id.tv_copy:
                copyUrl(activity,item.getLink());
                break;
        }
    }


}
