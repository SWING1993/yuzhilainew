package com.sharker.ui.lesson.activity

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.TextUtils
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.common.anko.gone
import com.common.anko.onClick
import com.common.anko.visible
import com.sharker.R
import com.sharker.adapter.ViewPager2TabAdapter
import com.sharker.app.PersistentStorage
import com.sharker.bean.AlbumData
import com.sharker.bean.CourseData
import com.sharker.bean.other.ShareItem
import com.sharker.databinding.ActivityVideoCourseBinding
import com.sharker.http.HttpApi
import com.sharker.ui.NoteCourseFragment
import com.sharker.ui.common.dialog.ShareDialogFragment
import com.sharker.ui.lesson.fragment.IntroduceFragment
import com.sharker.ui.lesson.fragment.SelectionFragment
import com.sharker.ui.lesson.fragment.TestFragment
import com.sharker.ui.main.H5Activity
import com.sharker.util.AppUtil
import com.sharker.util.ToastUtils
import com.sharker.util.ViewPager2Helper.bind
import com.sharker.util.immersive
import com.sharker.video.controller.VodController
import com.sharker.video.controller.VodController.OnVodCallback
import com.sharker.video.view.GestureView
import com.sharker.view.StatusView
import com.sharker.viewmodel.AlbumDetailViewModel
import com.sharker.viewmodel.MediaItemViewModel
import com.sharker.voice.notInPlayState
import com.umeng.socialize.UMShareAPI
import net.lucode.hackware.magicindicator.buildins.commonnavigator.CommonNavigator
import org.koin.android.ext.android.get
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf
import xyz.doikki.videoplayer.player.BaseVideoView
import xyz.doikki.videoplayer.player.ProgressManager
import java.math.BigDecimal

class VideoCourseActivity : AppCompatActivity() {
    private val binding by lazy { ActivityVideoCourseBinding.inflate(layoutInflater) }
    private val viewModel by viewModel<AlbumDetailViewModel>()
    private val mediaViewModel by viewModel<MediaItemViewModel> { parametersOf(false) }

    private var navigatorAdapter: ViewPager2TabAdapter? = null
    private var controller: VodController? = null

    //    private var mScreenCostFragment: ScreenCostFragment? = null
    private var mShareDialogFragment: ShareDialogFragment? = null
    private val mStatusView by lazy { StatusView(binding.root) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        immersive(Color.WHITE, true)
        //停止音频的播放
        if (mediaViewModel.mediaPlayState.value?.notInPlayState == false) {
            mediaViewModel.stop()
        }
        val albumId = intent.getStringExtra(AlbumId) ?: return
        initDialog()
        initPlayer()
        binding.ibCollect.onClick = { viewModel.collect() }

        navigatorAdapter = ViewPager2TabAdapter(null) {
            binding.viewPager.currentItem = it
        }
        val commonNavigator = CommonNavigator(this)
        commonNavigator.adapter = navigatorAdapter
        commonNavigator.isAdjustMode = true
        binding.tab.navigator = commonNavigator
        binding.tab.bind(binding.viewPager)
        viewModel.loadObserver.observe(this) { album ->
            album.doOnSuccessWithValue {
                mStatusView.dismiss()
                binding.ibBack.setImageResource(R.mipmap.ic_back_white)
                updateUI(it)
            }
            album.doOnFailure { _, _ ->
                mStatusView.error {
                    onClick = { getData(albumId) }
                }
            }
        }
        viewModel.browseObserver.observe(this) { onCourseItemSelected(it) }
        viewModel.collectButtonRes.observe(this) { binding.ibCollect.setImageResource(it) }
        getData(albumId)
        binding.tvShare.onClick = {
            binding.tvShare.visibility = View.GONE
            mShareDialogFragment!!.show(supportFragmentManager)
        }
        binding.ibShare.onClick = {
            binding.tvShare.visibility = View.GONE
            mShareDialogFragment!!.show(supportFragmentManager)
        }
        binding.ibCollect.onClick = {
            viewModel.collect()
        }
        binding.tvMember.onClick = {
            viewModel.loadObserver.value?.doOnSuccessWithValue {
                if (it.purchaseUrl.isNullOrEmpty()) {
                    H5Activity.launch(this, HttpApi.SUPER_GUIDE)
                } else {
                    H5Activity.launch(this, it.purchaseUrl)
                }
            }
        }
        binding.tvBuy.onClick = {
            viewModel.loadObserver.value?.doOnSuccessWithValue {
                CoursePayActivity.launch(
                    this,
                    it.albumId,
                    AppUtil.unitUrl(it.albumCover),
                    it.albumTitle,
                    it.lecturerName + "   " + it.lecturerIntro,
                    it.albumPrice,
                    it.albumMediaType
                )
            }
        }
        binding.ibBack.onClick = {
            if (controller?.isLocked == true) {
                ToastUtils.show(this, "请先解锁屏幕")
            } else {
                if (binding.videoView.isFullScreen) {
                    binding.videoView.stopFullScreen()
                } else {
                    finish()
                }
            }
        }
    }

    private fun getData(albumId: String) {
        mStatusView.loading()
        binding.ibBack.setImageResource(R.mipmap.ic_back_grey)
        binding.root.bringChildToFront(binding.ibBack)
        viewModel.getData(albumId)
    }

    private fun initDialog() {
//        mScreenCostFragment = ScreenCostFragment.getInstance()
        mShareDialogFragment = ShareDialogFragment.getInstance()
//        mScreenCostFragment?.setOnPlaySuccessListener {
//            binding.videoView.pause()
//            controller!!.showScreenCost()
//        }
    }

    private fun initPlayer() {
        controller = VodController(this)
        controller!!.setEnableOrientation(true)
        controller!!.addControlComponent(GestureView(this))
        controller!!.setOnVodCallback(object : OnVodCallback {
            override fun startLastRecord() {
                viewModel.getLastPlayPosition()
            }

//            override fun screenCost() {
//                viewModel.loadObserver.value?.doOnSuccessWithValue { album ->
//                    if (!album.accessPermission) {
//                        ToastUtils.show(this@VideoCourseActivity, "投屏功能需要会员权限")
//                        return@doOnSuccessWithValue
//                    }
//                    val data = album.courseList.mapNotNull { it.vodPlayInfo.sdPlayUrl } as ArrayList
//                    val index = album.courseList.indexOfFirst {
//                        it.courseId == viewModel.browseObserver.value?.courseId
//                    }
//                    mScreenCostFragment?.show(supportFragmentManager, data, index)
//                }
//            }

            override fun toAudio() {
                viewModel.loadObserver.value?.doOnSuccessWithValue {
                    val courseId = viewModel.browseObserver.value?.courseId
                    mediaViewModel.assignPlayData(it)
                    mediaViewModel.togglePlay(courseId, binding.videoView.currentPosition)
                    AudioBrowseActivity.launch(this@VideoCourseActivity)
                    finish()
                }
            }

            override fun toShare() {
                controller!!.hide()
                mShareDialogFragment!!.show(supportFragmentManager)
            }

            override fun onCompleted() {
                viewModel.setBroadcast(REQUEST_NEXT)
            }

            override fun onProgressChanged(duration: Int, position: Int) {
                if (duration != 0) {
                    viewModel.setBroadcast(REQUEST_PROGRESS, position.toFloat() / duration)
                }
            }
        })
        binding.videoView.setScreenScaleType(BaseVideoView.SCREEN_SCALE_16_9)
        binding.videoView.setVideoController(controller)
        binding.videoView.setProgressManager(object : ProgressManager() {
            override fun saveProgress(url: String?, progress: Long) {
                viewModel.loadObserver.value?.doOnSuccessWithValue { album ->
                    val saveObj = album.courseList.find { it.vodPlayInfo.sdPlayUrl == url }
                    if (saveObj != null) {
                        val duration = saveObj.vodPlayInfo.duration * 1000
                        if (duration == 0F) return@doOnSuccessWithValue
                        val percent: Float = BigDecimal(progress.toDouble() / duration)
                            .setScale(2, BigDecimal.ROUND_HALF_UP)
                            .toFloat()
                        if (percent - saveObj.coursePlayProgress < 0.05) return@doOnSuccessWithValue
                        viewModel.reportProgress(if (percent > 0.95) 1F else percent)
                    }
                }
            }

            override fun getSavedProgress(url: String?): Long {
                val current = viewModel.browseObserver.value
                val progress = current?.coursePlayProgress ?: 0F
                return if (progress > 0.95) {
                    0L
                } else {
                    val duration = (current?.vodPlayInfo?.duration ?: 0F) * 1000
                    (progress * duration).toLong()
                }
            }
        })
    }

    private fun updateUI(album: AlbumData) {
        val showExerciseModule = album.exerciseList.isNotEmpty() && album.accessPermission
        navigatorAdapter?.tabs = if (showExerciseModule) {
            mutableListOf("学习资料", "课程选集", "笔记", "课后测试")
        } else {
            mutableListOf("学习资料", "课程选集", "笔记")
        }
        navigatorAdapter?.notifyDataSetChanged()
        binding.viewPager.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount(): Int {
                return if (showExerciseModule) 4 else 3
            }

            override fun createFragment(position: Int): Fragment {
                return when (position) {
                    1 -> get<SelectionFragment>()
                    2 -> get<NoteCourseFragment>()
                    3 -> get<TestFragment>()
                    else -> get<IntroduceFragment>()
                }
            }

        }
        controller!!.setThumb(AppUtil.unitUrl(album.albumMediaCover))
        binding.tvShare.visibility =
            if (TextUtils.isEmpty(album.purchaseUrl)) View.VISIBLE else View.GONE
        mShareDialogFragment!!.setShareItem(
            ShareItem(
                album.albumTitle,
                album.albumSubtitle,
                album.shareUrl,
                AppUtil.unitUrl(album.albumCover)
            )
        )
        val userInfo = PersistentStorage.userInfo
        val vipTip = album.createOpenEntry(resources, userInfo)
        if (vipTip.isNullOrEmpty()) {
            binding.tvMember.visibility = gone
        } else {
            binding.tvMember.visibility = visible
            binding.tvMember.text = vipTip
        }
        val buyTip = album.createBuyEntry(resources, userInfo)
        if (buyTip.isNullOrEmpty()) {
            binding.tvBuy.visibility = gone
        } else {
            binding.tvBuy.visibility = visible
            binding.tvBuy.text = buyTip
        }
    }

    private fun onCourseItemSelected(data: CourseData?) {
        data ?: return
        binding.videoView.release()
        controller!!.setTitle(data.courseTitle)
        if (!data.vodPlayInfo.sdPlayUrl.isNullOrEmpty()) {
            binding.videoView.setUrl(data.vodPlayInfo.sdPlayUrl)
            binding.videoView.start()
        }
    }

    private var time: Long = 0L
    override fun onResume() {
        super.onResume()
        time = System.currentTimeMillis()
    }

    override fun onPause() {
        super.onPause()
        viewModel.reportStay((System.currentTimeMillis() - time) / 1000)
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        val albumId = intent?.getStringExtra("albumId") ?: return
        viewModel.getData(albumId)
    }

    override fun onBackPressed() {
        if (!binding.videoView.onBackPressed()) {
            binding.videoView.release()
            viewModel.saveCurrentPlayPosition()
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        binding.videoView.release()
        UMShareAPI.get(this).release()
        super.onDestroy()
    }

    companion object {
        const val REQUEST_NEXT = "com.sharker.album.next"
        const val REQUEST_PROGRESS = "com.sharker.album.progress"
        const val AlbumId = "com.sharker.albumId"

        @JvmStatic
        fun launch(context: Context?, albumId: String?) {
            val intent = Intent(context, VideoCourseActivity::class.java)
            intent.putExtra(AlbumId, albumId)
            context?.startActivity(intent)
        }
    }
}