package com.sharker.ui.user.activity

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.common.anko.onClick
import com.huawei.hms.hmsscankit.ScanUtil
import com.huawei.hms.hmsscankit.WriterException
import com.huawei.hms.ml.scan.HmsBuildBitmapOption
import com.huawei.hms.ml.scan.HmsScan
import com.sharker.R
import com.sharker.app.PersistentStorage.userInfo
import com.sharker.bean.other.ShareItem
import com.sharker.bean.user.InviteSite
import com.sharker.databinding.ActivityInviteBinding
import com.sharker.ui.common.dialog.ShareDialogFragment
import com.sharker.ui.user.adapter.InviteAdapter
import com.sharker.util.DensityUtils
import com.sharker.util.immersive
import com.sharker.view.LooperManager
import com.umeng.socialize.UMShareAPI
import timber.log.Timber
import kotlin.math.abs
import kotlin.math.min

class InviteActivity : AppCompatActivity(), InviteContract.View {
    private val binding by lazy { ActivityInviteBinding.inflate(layoutInflater) }
    private var presenter: InvitePresenter? = null
    private var mShareDialogFragment: ShareDialogFragment? = null
    private var helper: LinearSnapHelper? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        immersive(darkMode = true)
        presenter = InvitePresenter(this)
        binding.topBar.setNavigationOnClickListener { finish() }
        binding.tvRight.onClick = {
            val intent = Intent(this, InviteRecordActivity::class.java)
            startActivity(intent)
        }
        presenter!!.getData(this)
        helper = LinearSnapHelper()
        helper!!.attachToRecyclerView(binding.rv)
        binding.rv.layoutManager = LooperManager(true)
        binding.rv.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                val childCount = recyclerView.childCount
                for (i in 0 until childCount) {
                    val child = recyclerView.getChildAt(i)
                    val left = child.left
                    val paddingStart = recyclerView.paddingStart
                    // 遍历recyclerView子项，以中间项左侧偏移量为基准进行缩放
                    val bl = min(1f, abs(left - paddingStart) * 1f / child.width)
                    val scale = 1 - bl * (1 - 0.8f)
                    child.scaleY = scale
                }
            }

            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    val manager = recyclerView.layoutManager
                    if (manager == null || helper == null) {
                        return
                    }
                    val currentView = helper!!.findSnapView(manager) ?: return
                    val currentPosition = manager.getPosition(currentView)
                    for (i in 0 until binding.ll.childCount) {
                        binding.ll.getChildAt(i).isEnabled = i == currentPosition
                    }
                }
            }
        })
        mShareDialogFragment = ShareDialogFragment.getInstance()
        binding.bnShare.onClick = {
            invite()
        }
    }


    private fun invite() {
        binding.rv.post {
            val manager = binding.rv.layoutManager ?: return@post
            val card = helper?.findSnapView(manager)?.findViewById<View>(R.id.card) ?: return@post
//            val bitmap = viewToBitmap(card) ?: return@post
            val bitmap = Bitmap.createBitmap(card.width, card.height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            canvas.drawColor(Color.WHITE)
            card.draw(canvas)
            mShareDialogFragment?.setShareItem(ShareItem(bitmap))
            mShareDialogFragment?.show(supportFragmentManager)
        }
    }

    /**
     * 导航条
     */
    private fun initDot(size: Int) {
        for (i in 0 until size) {
            val dotView = View(this)
            dotView.setBackgroundResource(R.drawable.selector_ff654f_white_size_9_3)
            dotView.isEnabled = false
            val layoutParams = LinearLayout.LayoutParams(32, 8)
            layoutParams.marginEnd = 30
            binding.ll.setPadding(30, 0, 0, 0)
            binding.ll.addView(dotView, layoutParams)
        }
    }

    private fun createQRCode(str: String): Bitmap? {
        var bitmap: Bitmap? = null
        try {
            //Generate the barcode.
            val options = HmsBuildBitmapOption.Creator()
                .setBitmapMargin(0)
                .setBitmapColor(Color.BLACK)
                .setBitmapBackgroundColor(Color.TRANSPARENT)
                .create()
            bitmap = ScanUtil.buildBitmap(
                str, HmsScan.QRCODE_SCAN_TYPE,
                DensityUtils.dp2px(this, 64f),
                DensityUtils.dp2px(this, 64f), options
            )
        } catch (e: WriterException) {
            Timber.e(e)
        }
        return bitmap
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        UMShareAPI.get(this).onSaveInstanceState(outState)
    }

    @Deprecated("Deprecated in Java")
    @Suppress("DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        UMShareAPI.get(this).onActivityResult(requestCode, resultCode, data)
    }

    override fun onDestroy() {
        presenter!!.detach()
        UMShareAPI.get(this).release()
        super.onDestroy()
    }

    override fun getSuccess(obj: InviteSite) {
        val bitmap = createQRCode(obj.inviteUrl)
        val info = userInfo
        if (info == null || bitmap == null) {
            return
        }
        binding.rv.adapter = InviteAdapter(obj.inviteImageList, bitmap, info.userNickname)
        //        rv.post(() -> helper.attachToRecyclerView(rv));
        initDot(obj.inviteImageList.size)
        binding.ll.getChildAt(0).isEnabled = true
    }

}