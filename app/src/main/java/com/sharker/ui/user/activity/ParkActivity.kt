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
import byc.imagewatcher.ImageWatcher.OnPictureLongPressListener
import byc.imagewatcher.ImageWatcherHelper
import com.sharker.R
import com.sharker.base.BaseKActivity
import com.sharker.bean.other.ShareItem
import com.sharker.databinding.ActivityParkBinding
import com.sharker.ui.common.dialog.ShareParkDialogFragment
import com.sharker.ui.user.utils.GlideSimpleLoader
import com.sharker.ui.user.utils.Utils
import com.sharker.ui.user.adapter.ParkAdapter
import com.sharker.util.AppUtil
import com.sharker.util.immersive
import com.sharker.viewmodel.SelfModel
import org.koin.androidx.viewmodel.ext.android.viewModel


class ParkActivity : BaseKActivity(), OnPictureLongPressListener {
    private val binding by lazy { ActivityParkBinding.inflate(layoutInflater) }
    private val viewModel by viewModel<SelfModel>()
    private var mAdapter: ParkAdapter? = null
    private var noDataView: View? = null
    private var iwHelper //方式二
            : ImageWatcherHelper? = null
    override fun getLayoutId(): View {
        return binding.root
    }
    val mVisiblePictureList = SparseArray<ImageView>()
    private var mShareDialogFragment: ShareParkDialogFragment? = null

    override fun initView() {
        immersive(darkMode = true)
        mShareDialogFragment = ShareParkDialogFragment.getInstance()
        binding.topBar.setNavigationOnClickListener { onBackPressed() }
        viewModel.getParkCodeList()
        binding.rvPark?.let { recyclerView ->
            val adapter = ParkAdapter()
            mAdapter = adapter
            recyclerView.layoutManager = LinearLayoutManager(this)
            recyclerView.adapter = adapter
        }
        mAdapter?.setOnItemSingleClickListener { parkInfo, img ->

            val mDataList = ArrayList<Uri>()
            val uri =
                Uri.parse(AppUtil.unitUrl(parkInfo?.qrcodeImage))
            mDataList.add(uri)
            mVisiblePictureList.put(0,img)
        //    openMiNi("",this@ParkActivity)
            //方式二
            iwHelper!!.show(img, mVisiblePictureList, mDataList)
     //       img.isDrawingCacheEnabled = true
//            val myImageDialog = MyImageDialog(
//               this@ParkActivity,
//                R.style.Animation,
//                0,
//                -300,
//                img.drawingCache
//            )
//            myImageDialog.show()

        }
        noDataView = layoutInflater.inflate(
            com.sharker.R.layout.layout_no_data1, binding.rvPark?.getParent() as ViewGroup, false
        )
        viewModel.parkResult.observe(this) {
            println("ggggggggggg"+it.result)
            if (it.result != null&& it.result.isNotEmpty()) {
                mAdapter?.setNewData(it.result)
            } else {
                mAdapter?.emptyView = noDataView
            }
        }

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

