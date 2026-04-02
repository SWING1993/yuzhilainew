package com.sharker.ui.live.action

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.TextUtils
import android.view.MotionEvent
import android.view.View
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.common.anko.dp
import com.common.anko.gone
import com.common.anko.visible
import com.sharker.R
import com.sharker.adapter.ViewPager2TabAdapter
import com.sharker.app.PersistentStorage
import com.sharker.bean.AVAILABLE_PLAYBACK
import com.sharker.bean.LIVING
import com.sharker.bean.LiveItem
import com.sharker.bean.other.ShareItem
import com.sharker.databinding.ActivityLiveAudientBinding
import com.sharker.dialog.MessageTipDialog
import com.sharker.ui.common.dialog.ShareDialogFragment
import com.sharker.ui.lesson.activity.AudioBrowseActivity
import com.sharker.ui.live.adapter.FloatingButtonAdapter
import com.sharker.util.*
import com.sharker.util.ViewPager2Helper.bind
import com.sharker.video.controller.LiveController
import com.sharker.video.controller.LiveController.OnLiveCallback
import com.sharker.video.view.GestureView
import com.sharker.view.WebViewLoader
import com.sharker.viewmodel.LiveBrowseViewModel
import com.sharker.viewmodel.MediaItemViewModel
import com.sharker.voice.notInPlayState
import com.sharker.widget.RecyclerLinearDivider
import net.lucode.hackware.magicindicator.buildins.commonnavigator.CommonNavigator
import org.koin.android.ext.android.get
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf
import xyz.doikki.videoplayer.player.BaseVideoView
import java.util.*
import kotlin.math.abs

class LiveBrowseActivity : AppCompatActivity() {
    private val binding by lazy { ActivityLiveAudientBinding.inflate(layoutInflater) }
    private val viewModel by viewModel<LiveBrowseViewModel>()
    private val mediaViewModel by viewModel<MediaItemViewModel> { parametersOf(false) }
    private lateinit var controller: LiveController
    private lateinit var liveId: String
    private var current = 0
    private var softInputDialogFragment: SoftInputDialogFragment? = null
    private var mShareDialogFragment: ShareDialogFragment? = null
    private var isDataInit = true
    private var popup: View? = null
    private var mWebLoader: WebViewLoader? = null
    private lateinit var mFloatAdapter: FloatingButtonAdapter
    private var onlineCount: Int = 0
    private var lastUrl: String? = null

    private val onRefreshCount = { count: Int ->
        onlineCount = count + (viewModel.liveData.value?.liveOnlineNum ?: 0)
        controller.setNum(onlineCount)
    }

    private val onGroupRefresh = object : IMUtil.OnGroupListener() {
        override fun onRefreshInformation() {
            viewModel.refreshLiveData(liveId)
        }

        override fun onOnlineCountChanged(value: Int) {
            onlineCount += value
            controller.setNum(onlineCount)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        immersive(darkMode = true)
        //停止音频的播放
        if (mediaViewModel.mediaPlayState.value?.notInPlayState == false) {
            mediaViewModel.stop()
        }
        liveId = intent.getStringExtra("liveId") ?: return
        setContentView(binding.root)
        initPlayer()
        binding.rv.layoutManager = LinearLayoutManager(this)
        binding.rv.addItemDecoration(
            RecyclerLinearDivider(20.dp, Color.TRANSPARENT)
        )
        mFloatAdapter = FloatingButtonAdapter {
            showPopup(it.redirectUrl)
        }
        binding.rv.adapter = mFloatAdapter
        KeyboardCallback.setListener(this, object : KeyboardCallback.OnSoftKeyBoardChangeListener {
            override fun keyBoardShow(height: Int) {
                binding.rv.visibility = gone
            }

            override fun keyBoardHide(height: Int) {
                binding.rv.visibility = visible
            }
        })
        mShareDialogFragment = ShareDialogFragment.getInstance()
        viewModel.liveData.observe(this) { reflectData(it) }
        viewModel.mDanmuLivaData.observe(this) { controller.add(it.first, it.second) }
        viewModel.refreshLiveData(liveId)
    }

    private fun reflectData(data: LiveItem) {
        if (isDataInit) {
            lastUrl = data.livePlayUrl
            setPlayData(data)
            setTabAndFragment(data.liveStatus == 4)
            if (data.liveStatus == LIVING) {
                initIM()
            } else if (data.liveStatus != AVAILABLE_PLAYBACK) {
                setResult(RESULT_OK, intent)
                finish()
                return
            }
            mFloatAdapter.submitList(data.liveFloatingButtonList)
            isDataInit = false
        } else {
            if (data.liveStatus != 4) {
                end()
            } else {
                IMUtil.refreshOnlineCount(onRefreshCount)
                mFloatAdapter.submitList(data.liveFloatingButtonList)
                if (lastUrl != data.livePlayUrl) {
                    lastUrl = data.livePlayUrl
                    binding.videoView.release()
                    binding.videoView.setUrl(data.livePlayUrl)
                    binding.videoView.start()
                }
            }
        }
    }

    private fun showPopup(url: String) {
        if (popup == null) {
            popup = binding.stub.inflate()
            if (mWebLoader == null) {
                mWebLoader = popup!!.findViewById(R.id.loader)
                mWebLoader!!.create()
            }
            popup!!.findViewById<View>(R.id.close).setOnClickListener {
                mWebLoader?.onPause()
                popup!!.visibility = View.GONE
                popup!!.startAnimation(
                    AnimationUtils.loadAnimation(
                        this, R.anim.dialog_push_out_bottom
                    )
                )
            }
        }
        popup!!.visibility = View.VISIBLE
        mWebLoader?.onResume()
        mWebLoader?.loadUrl(url)
        popup!!.startAnimation(AnimationUtils.loadAnimation(this, R.anim.dialog_push_in_bottom))
    }

    /**
     * 当直播状态下开启IM初始化
     */
    private fun initIM() {
        viewModel.loginIMAccount()
        IMUtil.refreshOnlineCount(onRefreshCount)
        IMUtil.addSystemMessageCallback(onGroupRefresh)
    }

    private var time: String? = null
    override fun onResume() {
        super.onResume()
        if (!binding.videoView.isPlaying) {
            binding.videoView.resume()
        }
        time = DateUtils.toString1(Date())
    }

    private fun initPlayer() {
        controller = LiveController(this)
        controller.setEnableOrientation(true)
        controller.addControlComponent(GestureView(this))
        controller.setOnLiveCallback(object : OnLiveCallback {
            override fun toShare() {
                mShareDialogFragment?.show(supportFragmentManager)
            }

            override fun onShowInput() {
                softInputDialogFragment?.show(supportFragmentManager)
            }

            override fun toAudio() {

                viewModel.liveData.observe(this@LiveBrowseActivity) {
                    val courseId = viewModel.liveData.value?.liveId
                    it.replayList?.forEachIndexed { index, replayList ->
                        replayList.audioId = it.liveId + index
                        if (index<9){
                            replayList.audioTitle = "0"+(index+1).toString()+" "+it.liveTitle
                        }else{
                            replayList.audioTitle = (index+1).toString()+" "+it.liveTitle
                        }
                    }
                    mediaViewModel.assignPlayData(it)
                    mediaViewModel.togglePlay( it.replayList?.get(0)?.audioId , binding.videoView.currentPosition)
                    AudioBrowseActivity.launch(this@LiveBrowseActivity)
                    finish()
                }
            }

            override fun onCompleted() {
//                current++
//                binding.videoView.release()
//                val vodUrls = viewModel.liveData.value?.liveReplayUrl
//                if (vodUrls != null && vodUrls.size > current && !TextUtils.isEmpty(vodUrls[current])) {
//                    binding.videoView.setUrl(vodUrls[current])
//                    binding.videoView.start()
//                } else {
//                    current = 0
//                }

                current++
                binding.videoView.release()
                val vodUrls = viewModel.liveData.value?.replayList
                if (vodUrls != null && vodUrls.size > current && !TextUtils.isEmpty(vodUrls[current].sdPlayUrl)) {
                    binding.videoView.setUrl(vodUrls[current].sdPlayUrl)
                    binding.videoView.start()
                } else {
                    current = 0
                }
            }
        })
        binding.videoView.setScreenScaleType(BaseVideoView.SCREEN_SCALE_16_9)
        binding.videoView.setVideoController(controller)
    }

    private fun setTabAndFragment(isLive: Boolean) {
        val titles = if (isLive) {
            listOf(
                getString(R.string.course), getString(R.string.interaction), getString(R.string.ppt)
            )
        } else {
            listOf(getString(R.string.course),getString(R.string.interaction), getString(R.string.ppt))
        }
        binding.tab.navigator = CommonNavigator(this).also {
            it.isAdjustMode = true
            it.adapter = ViewPager2TabAdapter(titles) { position ->
                binding.viewPager.currentItem = position
            }
        }
        binding.viewPager.adapter = LiveFragmentAdapter(titles.size)
        binding.tab.bind(binding.viewPager)
    }

    private fun setPlayData(roomInfo: LiveItem) {
        mShareDialogFragment?.setShareItem(
            ShareItem(
                roomInfo.liveTitle,
                roomInfo.liveSubtitle,
                roomInfo.liveShareUrl,
                AppUtil.unitUrl(roomInfo.liveBgImg)
            )
        )
        controller.setPlayType(roomInfo.liveStatus == 4)
        controller.setTitle(roomInfo.liveTitle)
        controller.setThumb(AppUtil.unitUrl(roomInfo.liveBgImg))
        controller.setNum(roomInfo.liveOnlineNum + 1)
        if (roomInfo.liveStatus == 4) {
            if (!TextUtils.isEmpty(roomInfo.livePlayUrl)) {
                binding.videoView.setUrl(roomInfo.livePlayUrl)
                binding.videoView.start()
            } else {
                ToastUtils.show(this, "播放地址出错")
            }
            softInputDialogFragment = SoftInputDialogFragment.newInstance()
            softInputDialogFragment!!.setOnTextSendListener { msg: String ->
                viewModel.sendMessage(msg)
            }
        } else {
            // val url = roomInfo.liveReplayUrl?.getOrNull(current)
            val url = roomInfo.replayList?.getOrNull(current)?.sdPlayUrl
            if (url.isNullOrEmpty()) {
                ToastUtils.show(this, "播放地址出错")
            } else {
                binding.videoView.setUrl(url)
                binding.videoView.start()
            }
        }
    }

    private fun end() {
//        val endUrl = viewModel.liveData.value?.columnEndUrl ?: return
//        H5Activity.launch(this, endUrl)
        val dialog = get<MessageTipDialog>()
        dialog.setTitleText(getString(R.string.tip))
        dialog.setContentText("直播已结束")
        dialog.setBtnText("确定")
        dialog.setShowCancel(false)
        dialog.setOnDialogButtonClickListener {
            setResult(RESULT_OK, intent)
            finish()
        }
        dialog.show(this.supportFragmentManager, "liveBrowse")

    }

    @Deprecated("Deprecated in Java")
    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (!binding.videoView.onBackPressed()) {
            super.onBackPressed()
        }
        viewModel.saveChatData()
    }

    override fun onPause() {
        val endTime = DateUtils.toString1(Date())
        if (time != null && endTime != null) {
            viewModel.reportStay(time!!, endTime)
            time = null
        }
        super.onPause()
    }

    override fun onDestroy() {
        binding.videoView.release()
        mWebLoader?.release()
        IMUtil.removeSystemMessageCallback(onGroupRefresh)
        super.onDestroy()
    }

    private var startX: Float = 0F
    private var startY: Float = 0F
    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        when (ev?.action) {
            MotionEvent.ACTION_DOWN -> {
                startX = ev.x
                startY = ev.y
            }

            MotionEvent.ACTION_MOVE -> {
                val disX = abs(ev.x - startX)
                val disY = abs(ev.y - startY)
                if (disY > disX) {
                    binding.viewPager.isUserInputEnabled = false
                }
            }

            MotionEvent.ACTION_UP -> {
                startX = 0F
                startY = 0F
                binding.viewPager.isUserInputEnabled = true
            }
        }
        return super.dispatchTouchEvent(ev)
    }

    companion object {
        @JvmStatic
        fun launch(ctx: Context, liveId: String?) {
            if (PersistentStorage.userToken.isEmpty()) return
            val intent = Intent(ctx, LiveBrowseActivity::class.java)
            intent.putExtra("liveId", liveId)
            ctx.startActivity(intent)
        }
    }

    private inner class LiveFragmentAdapter(private val size: Int) : FragmentStateAdapter(this) {
        override fun getItemCount() = size

        override fun createFragment(position: Int): Fragment {
            return when (position) {
                1 -> if (size == 3) get<InteractItemFragment>() else get<PptItemFragment>()
                2 -> get<PptItemFragment>()
                else -> get<CourseItemFragment>()
            }
        }
    }
}