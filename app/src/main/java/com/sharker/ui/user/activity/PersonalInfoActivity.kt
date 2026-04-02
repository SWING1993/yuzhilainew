package com.sharker.ui.user.activity

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.text.TextUtils
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import butterknife.BindView
import butterknife.OnClick
import com.common.FlowBus
import com.sharker.R
import com.sharker.app.Constant
import com.sharker.app.PersistentStorage.userInfo
import com.sharker.base.BaseActivity
import com.sharker.image.loader.ImageLoaderImpl
import com.sharker.image.loader.ImageLoaderOptions
import com.sharker.image.picker.AlbumSelectActivity
import com.sharker.image.picker.ImageCropActivity
import com.sharker.util.AppUtil
import com.sharker.util.FileUtil
import com.sharker.util.RxLifecycleUtils
import com.sharker.util.ToastUtils
import com.sharker.util.TopPopup
import com.sharker.widget.TopBar
import com.tbruyelle.rxpermissions2.RxPermissions

class PersonalInfoActivity : BaseActivity(), UpdateInfoContract.View {
    @JvmField
    @BindView(R.id.top_bar)
    var topBar: TopBar? = null

    @JvmField
    @BindView(R.id.head)
    var head: ImageView? = null

    @JvmField
    @BindView(R.id.et)
    var et: EditText? = null

    @JvmField
    @BindView(R.id.tv_phone)
    var tvPhone: TextView? = null
    private var rxPermissions: RxPermissions? = null
    private var presenter: UpdateInfoPresenter? = null
    private val topPopup = TopPopup()
    //    private Uri uri;
    private var bitmap: Bitmap? = null
    override fun layout(): Int {
        return R.layout.activity_personal_info
    }

    override fun init() {
        rxPermissions = RxPermissions(this)
        presenter = UpdateInfoPresenter(this)
        topBar!!.setTitle(getString(R.string.person_info))
            .setRightTitle(getString(R.string.save))
            .setEndButtonOnClickListener {
                showLoading()
                presenter!!.update(
                    this@PersonalInfoActivity,
                    et!!.text.toString().trim { it <= ' ' },
                    FileUtil.bitmapToBase64(bitmap),
                    null
                )
                if (bitmap != null) {
                    bitmap!!.recycle()
                    bitmap = null
                }
            }
            .setNavigationOnClickListener { onBackPressed() }
        val userInfo = userInfo ?: return
        ImageLoaderImpl().loadImage(
            this,
            AppUtil.unitUrl(userInfo.userAvatar),
            ImageLoaderOptions.Builder()
                .error(R.mipmap.icon_default_avatar)
                .placeholder(R.mipmap.icon_default_avatar)
                .circle().build()
        )
            .into(head!!)
        et!!.setText(userInfo.userNickname)
        tvPhone!!.text = userInfo.userTel
    }

    @Suppress("DEPRECATION")
    @OnClick(R.id.ll_avatar)
    fun requireAvatar() {
//        rxPermissions!!.request(
//            Manifest.permission.READ_EXTERNAL_STORAGE,
//            Manifest.permission.CAMERA
//        )
//            .`as`(RxLifecycleUtils.bindLifecycle(this)).subscribe { aBoolean: Boolean ->
//                if (aBoolean) {
//
//                    //申请的权限全部允许
//                    startActivityForResult(Intent(this, AlbumSelectActivity::class.java), 0)
//                } else {
//                    //只要有一个权限被拒绝，就会执行
//                    Toast.makeText(this@PersonalInfoActivity, "未授权权限，部分功能不能使用", Toast.LENGTH_SHORT)
//                        .show()
//                }
//            }
        startActivityForResult(Intent(this, AlbumSelectActivity::class.java), 0)
//        if ( ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)  != PackageManager.PERMISSION_GRANTED
//            || ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)  != PackageManager.PERMISSION_GRANTED) {
//            // 权限未授予，请求权限
//            rxPermissions!!.request(
//                Manifest.permission.READ_EXTERNAL_STORAGE,
//                Manifest.permission.CAMERA
//            )
//                .`as`(RxLifecycleUtils.bindLifecycle(this)).subscribe { aBoolean: Boolean ->
//                    if (aBoolean) {
//                        topPopup.dismissPopup()
//                        //申请的权限全部允许
//                        startActivityForResult(Intent(this, AlbumSelectActivity::class.java), 0)
//                    } else {
//                        topPopup.dismissPopup()
//                        //只要有一个权限被拒绝，就会执行
//                        Toast.makeText(this@PersonalInfoActivity, "未授权权限，部分功能不能使用", Toast.LENGTH_SHORT)
//                            .show()
//                    }
//                }
//            topPopup.showPopup(topBar,this,"相机和存储权限说明：","请允许打开相机权限，用于拍照、储存、访问照片、扫描二维码等功能，让你更好的体验学习课程~")
//        }else{
//            startActivityForResult(Intent(this, AlbumSelectActivity::class.java), 0)
//            topPopup.dismissPopup()
//        }

    }

    @Suppress("DEPRECATION")
    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK && data != null) {
            if (requestCode == 0) {
                startActivityForResult(
                    Intent(this, ImageCropActivity::class.java)
                        .putExtra("uri", data.getStringExtra("uri")), 1
                )
            } else if (requestCode == 1) {
                val filePath = data.getStringExtra("payload")
                if (TextUtils.isEmpty(filePath)) {
                    return
                }
                bitmap = BitmapFactory.decodeFile(filePath)
                ImageLoaderImpl().loadImage(
                    this,
                    filePath,
                    ImageLoaderOptions.Builder()
                        .error(R.mipmap.icon_default_avatar)
                        .placeholder(R.mipmap.icon_default_avatar)
                        .circle().build()
                )
                    .into(head!!)
            }
        }
    }

    override fun updateSuccess() {
        dismissLoading()
        ToastUtils.show(this, "更新成功")
        FlowBus.with<String>(Constant.KEY_LOG).post(lifecycleScope, Constant.PERSONAL_UPDATE)
        finish()
    }

    override fun updateFail(msg: String) {
        dismissLoading()
        ToastUtils.show(this, msg)
    }

    override fun onDestroy() {
        presenter!!.detach()
        if (bitmap != null) {
            bitmap!!.recycle()
            bitmap = null
        }
        super.onDestroy()
    } //    @Override
    //    public void onPermissionsGranted(int requestCode, @NonNull List<String> perms) {
    //        startActivityForResult(new Intent(this, AlbumSelectActivity.class), 0);
    //    }
}