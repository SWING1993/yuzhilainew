package com.sharker.ui.user.activity

import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import android.util.SparseArray
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.LinearLayoutManager
import byc.imagewatcher.ImageWatcher
import byc.imagewatcher.ImageWatcherHelper
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.common.anko.dp
import com.sharker.R
import com.sharker.base.BaseKActivity
import com.sharker.bean.other.ShareItem
import com.sharker.databinding.ActivityPark1Binding

import com.sharker.ui.common.dialog.ShareParkDialogFragment
import com.sharker.ui.user.utils.GlideSimpleLoader
import com.sharker.ui.user.utils.Utils
import com.sharker.util.AppUtil
import com.sharker.util.immersive
import com.sharker.viewmodel.SelfModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class ParkActivity1: BaseKActivity(), ImageWatcher.OnPictureLongPressListener {
    private val binding by lazy { ActivityPark1Binding.inflate(layoutInflater) }
    private val viewModel by viewModel<SelfModel>()


    private var iwHelper //方式二
            : ImageWatcherHelper? = null
    override fun getLayoutId(): View {
        return binding.root
    }
    val mVisiblePictureList = SparseArray<ImageView>()
    private var mShareDialogFragment: ShareParkDialogFragment? = null
    private var noDataView: View? = null

    override fun initView() {
        immersive(darkMode = true)
        mShareDialogFragment = ShareParkDialogFragment.getInstance()
        binding.topBar.setNavigationOnClickListener { onBackPressed() }
        viewModel.getParkCodeList()
        noDataView = layoutInflater.inflate(
            com.sharker.R.layout.layout_no_data1, binding.rvPark?.getParent() as ViewGroup, false
        )
        var img =binding.rvPark
        viewModel.parkResult.observe(this) {
            if (it.result != null&& it.result.isNotEmpty()) {
                binding.rvPark.visibility = View.VISIBLE
                binding.rvPark1.visibility = View.GONE
                Glide.with(this).load(AppUtil.unitUrl(it?.result?.get(0)?.qrcodeImage?:""))
                    .transform(RoundedCorners(3.dp)).placeholder(R.mipmap.icon_default_short)
                    .error(R.mipmap.icon_default_short).into(img)
            } else {
                binding.rvPark.visibility = View.GONE
                binding.rvPark1.visibility = View.VISIBLE
                binding.rvPark1.addView(noDataView)
            }

//            val mDataList = ArrayList<Uri>()
//            val uri =
//                Uri.parse(AppUtil.unitUrl(it?.result?.get(0)?.qrcodeImage))
//            mDataList.add(uri)
//            mVisiblePictureList.put(0,img)
//            //    openMiNi("",this@ParkActivity)
//            //方式二
//            iwHelper!!.show(img, mVisiblePictureList, mDataList)
        }
        img.setOnLongClickListener { view ->
            // 处理长按事件
            // 例如，显示一个弹窗或者做其他事情
            img?.post {
                img.setDrawingCacheEnabled(true)
                val bitmap: Bitmap = img.getDrawingCache()
                mShareDialogFragment?.setShareItem(ShareItem(bitmap))
                mShareDialogFragment?.show(supportFragmentManager)
            }
            true // 返回true表示事件已被处理
        }
//        img.setOnClickListener {
//            img?.post {
//                img.setDrawingCacheEnabled(true)
//                val bitmap: Bitmap = img.getDrawingCache()
//                mShareDialogFragment?.setShareItem(ShareItem(bitmap))
//                mShareDialogFragment?.show(supportFragmentManager)
//            }
//        }
        yulan()
    }
    fun yulan(){
        val isTranslucentStatus = false

        iwHelper =
            ImageWatcherHelper.with(this,
                GlideSimpleLoader()
            ) // 一般来讲， ImageWatcher 需要占据全屏的位置
                .setTranslucentStatus(if (!isTranslucentStatus) Utils.calcStatusBarHeight(this) else 0) // 如果不是透明状态栏，你需要给ImageWatcher标记 一个偏移值，以修正点击ImageView查看的启动动画的Y轴起点的不正确
                .setOnPictureLongPressListener(this)
                .setErrorImageRes(R.mipmap.icon_default_short)
                .setOnStateChangedListener(object : ImageWatcher.OnStateChangedListener {
                    override fun onStateChangeUpdate(
                        imageWatcher: ImageWatcher,
                        clicked: ImageView,
                        position: Int,
                        uri: Uri,
                        animatedValue: Float,
                        actionTag: Int
                    ) {
                        Log.e(
                            "IW",
                            "onStateChangeUpdate [$position][$uri][$animatedValue][$actionTag]"
                        )
                    }

                    override fun onStateChanged(
                        imageWatcher: ImageWatcher,
                        position: Int,
                        uri: Uri,
                        actionTag: Int
                    ) {
                        if (actionTag == ImageWatcher.STATE_ENTER_DISPLAYING) {

                        } else if (actionTag == ImageWatcher.STATE_EXIT_HIDING) {

                        }
                    }
                })



    }
    override fun onPictureLongPress(iv: ImageView?, uri: Uri?, pos: Int) {
        iv?.post {
            iv.setDrawingCacheEnabled(true)
            val bitmap: Bitmap = iv.getDrawingCache()
            mShareDialogFragment?.setShareItem(ShareItem(bitmap))
            mShareDialogFragment?.show(supportFragmentManager)
        }

    }
    //记得重写返回键哦
    override fun onBackPressed() {
        if (!iwHelper!!.handleBackPressed()) {
            super.onBackPressed()
        }
    }


}

