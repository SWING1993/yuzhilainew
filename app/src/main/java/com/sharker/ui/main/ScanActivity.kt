package com.sharker.ui.main

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.provider.MediaStore
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.common.anko.match_parent
import com.common.anko.onClick
import com.huawei.hms.hmsscankit.RemoteView
import com.huawei.hms.hmsscankit.ScanUtil
import com.huawei.hms.ml.scan.HmsScan
import com.huawei.hms.ml.scan.HmsScanAnalyzerOptions
import com.sharker.R
import com.sharker.util.PermissionManager
import com.sharker.util.TopPopup
import com.sharker.util.TopPopup.getTextContent
import com.sharker.util.TopPopup.getTextHead
import com.sharker.util.immersive
import java.io.IOException


class ScanActivity : AppCompatActivity() {
    private lateinit var remoteView: RemoteView
    private lateinit var flushBtn: ImageView
    private var scanResult: ActivityResultLauncher<Intent>? = null
    private val img = intArrayOf(R.mipmap.flashlight_on, R.mipmap.flashlight_off)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_scan)
        println("aaaaaaaaaaaaaasavedInstanceState"+savedInstanceState)
        if (savedInstanceState != null) {
//            val intent = Intent(this@ScanActivity, ScanActivity::class.java)
//            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
//            startActivity(intent)
            finish()
        }

        immersive()

//        val topBar = findViewById<TopBar>(R.id.top_bar)
//        topBar.keepScreenOn = true
//        topBar.setTitle("二维码扫描")
//            .setRightTitle("相册")
//            .setEndButtonOnClickListener { setPictureScanOperation() }
//            .setNavigationOnClickListener { finish() }
        findViewById<ImageView>(R.id.ib_back).onClick = { finish() }
        findViewById<ImageView>(R.id.tv_album).onClick = {
            checkCameraPermission(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        // Bind the camera preview screen.
        val frameLayout = findViewById<FrameLayout>(R.id.rim)
//        val scanBoxView = findViewById<ScanBoxView>(R.id.scan_view)
        //1. Obtain the screen density to calculate the viewfinder's rectangle.
//        DisplayMetrics dm = getResources().getDisplayMetrics();
//        float density = dm.density;
//        //2. Obtain the screen size.
//        mScreenWidth = getResources().getDisplayMetrics().widthPixels;
//        mScreenHeight = getResources().getDisplayMetrics().heightPixels;
//
//        int scanFrameSize = (int) (SCAN_FRAME_SIZE * density);

        //3. Calculate the viewfinder's rectangle, which in the middle of the layout.
        //Set the scanning area. (Optional. Rect can be null. If no settings are specified, it will be located in the middle of the layout.)
//        Rect rect = new Rect();
//        rect.left = mScreenWidth / 2 - scanFrameSize / 2;
//        rect.right = mScreenWidth / 2 + scanFrameSize / 2;
//        rect.top = mScreenHeight / 2 - scanFrameSize / 2;
//        rect.bottom = mScreenHeight / 2 + scanFrameSize / 2;
        val builder = RemoteView.Builder().setContext(this).setFormat(HmsScan.ALL_SCAN_TYPE)
//        scanBoxView.setOnScanBoxRectChangedListener { rect: Rect? -> builder.setBoundingBox(rect) }
        //Initialize the RemoteView instance, and set callback for the scanning result.
        remoteView = builder.build()
        // When the light is dim, this API is called back to display the flashlight switch.
        flushBtn = findViewById(R.id.flush_btn)
        remoteView.setOnLightVisibleCallback { visible: Boolean ->
            if (visible) {
                flushBtn.visibility = View.VISIBLE
            }
        }
        // Subscribe to the scanning result callback event.
        remoteView.setOnResultCallback { result: Array<HmsScan?>? ->
            //Check the result.
            if (!result.isNullOrEmpty() && !result[0]?.getOriginalValue().isNullOrEmpty()) {
                val intent = Intent()
                intent.putExtra(SCAN_RESULT, result[0])
                setResult(RESULT_OK, intent)
                finish()
            }
        }
        // Load the customized view to the activity.
        remoteView.onCreate(savedInstanceState)
        val params = FrameLayout.LayoutParams(match_parent, match_parent)
        frameLayout.addView(remoteView, params)
        // Set flashlight operations.
        setFlashOperation()
        scanResult = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result?.resultCode == RESULT_OK && result.data != null) {
                try {
                    @Suppress("DEPRECATION") val bitmap =
                        MediaStore.Images.Media.getBitmap(this.contentResolver, result.data!!.data)
                    val hmsScans = ScanUtil.decodeWithBitmap(
                        this, bitmap, HmsScanAnalyzerOptions.Creator().setPhotoMode(true).create()
                    )
                    if (!hmsScans?.getOrNull(0)?.getOriginalValue().isNullOrEmpty()) {
                        val intent = Intent()
                        intent.putExtra(SCAN_RESULT, hmsScans[0])
                        setResult(RESULT_OK, intent)
                        finish()
                    }
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
        }
//        if (savedInstanceState==null){
//
//        }
        checkCameraPermission(Manifest.permission.CAMERA)
    }
    private val mActivityLauncher = registerForActivityResult<Intent, ActivityResult>(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            // 处理结果
        }
    }
    private val activityResultLauncher = registerForActivityResult<Intent, ActivityResult>(

        ActivityResultContracts.StartActivityForResult()
    ) { result: ActivityResult? ->
        println("gggggggggggg"+result)
        Handler().postDelayed({

                checkCameraPermission(Manifest.permission.CAMERA)

        }, 200L)
    }

    private val permissionManager = PermissionManager(this)
    private val topPopup = TopPopup()
    private fun checkCameraPermission(permission: String) {
        // 设置权限请求的回调
        permissionManager.setPermissionCallback(object : PermissionManager.PermissionCallback {
            override fun onPermissionGranted(permission: String) {
                println("aaaaaaaaaaa")
                // 权限被授予的处理逻辑
                when (permission) {
                    Manifest.permission.CAMERA -> {
                        // 处理相机权限被授予的逻辑
                        topPopup.dismissPopup()
                    }

                    Manifest.permission.READ_EXTERNAL_STORAGE -> {
                        // 处理相机权限被授予的逻辑
                        topPopup.dismissPopup()
                        setPictureScanOperation()
                    }
                    // 其他权限...
                }
            }

            override fun onPermissionDenied(permission: String) {
                // 用户拒绝权限但未选择不再询问的处理逻辑
                // 可以显示一个解释为什么需要这个权限的对话框
                topPopup.dismissPopup()

            }

            override fun onPermissionDeniedPermanently(permission: String) {
                // 用户拒绝权限并选择不再询问的处理逻辑
                // 可以引导用户去设置页面手动开启权限
                topPopup.dismissPopup()
                var type =""
                when (permission) {
                    Manifest.permission.CAMERA -> {
                        type="0"
                    }

                    Manifest.permission.READ_EXTERNAL_STORAGE -> {
                        type="1"
                    }
                    // 其他权限...
                }
                permissionManager.navigateToAppSettings(activityResultLauncher, permission,type)
            }
        })

        // 请求相机权限
        if (ContextCompat.checkSelfPermission(
                this, permission
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            val flTop = findViewById<LinearLayout>(R.id.fl_scan_top)
            flTop.post(Runnable {
                topPopup.showPopup(
                    flTop, this, getTextHead(permission), getTextContent(permission)
                )

            })
            permissionManager.requestPermission(permission)
        }else{
            when (permission) {
                Manifest.permission.CAMERA -> {
                    // 处理相机权限被授予的逻辑
                    topPopup.dismissPopup()
                }

                Manifest.permission.READ_EXTERNAL_STORAGE -> {
                    // 处理相机权限被授予的逻辑
                    topPopup.dismissPopup()
                    setPictureScanOperation()
                }
                // 其他权限...
            }
        }
    }


    /**
     * Call the lifecycle management method of the remoteView activity.
     */
    private fun setPictureScanOperation() {
        val pickIntent = Intent(
            Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        )
        pickIntent.setDataAndType(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, "image/*")
        scanResult?.launch(pickIntent)
    }

    private fun setFlashOperation() {
        flushBtn.setOnClickListener {
            if (remoteView.lightStatus) {
                remoteView.switchLight()
                flushBtn.setImageResource(img[1])
            } else {
                remoteView.switchLight()
                flushBtn.setImageResource(img[0])
            }
        }
    }

    /**
     * Call the lifecycle management method of the remoteView activity.
     */
    override fun onStart() {
        super.onStart()
        remoteView.onStart()
    }

    override fun onResume() {
        super.onResume()
        remoteView.onResume()

    }

    override fun onPause() {
        super.onPause()
        remoteView.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        remoteView.onDestroy()
        scanResult?.unregister()
        scanResult = null
        // 销毁时移除回调，避免内存泄漏
        activityResultLauncher?.unregister()
        permissionManager.removePermissionCallback()
    }

    override fun onStop() {
        super.onStop()
        remoteView.onStop()
    }

    companion object {
        //Declare the key. It is used to obtain the value returned from Scan Kit.
        const val SCAN_RESULT = "scanResult"
        const val REQUEST_CODE_PHOTO = 0X1113
    }
}