package com.sharker.ui.consult.action

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.common.anko.onClick
import com.sharker.R
import com.sharker.adapter.ImageTextAdapter
import com.sharker.bean.other.ShareItem
import com.sharker.databinding.ActivityConsultDetailBinding
import com.sharker.ui.common.dialog.ShareDialogFragment
import com.sharker.ui.lesson.activity.AudioBrowseActivity
import com.sharker.util.AppUtil
import com.sharker.util.ToastUtils
import com.sharker.util.immersive
import com.sharker.video.controller.VodController
import com.sharker.video.controller.VodController.OnVodCallback
import com.sharker.video.view.GestureView
import com.sharker.view.StatusView
import com.sharker.viewmodel.ConsultDetailViewModel
import com.sharker.viewmodel.MediaItemViewModel
import com.sharker.voice.notInPlayState
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf
import xyz.doikki.videoplayer.player.BaseVideoView

class ConsultDetailActivity : AppCompatActivity() {
    private val binding by lazy { ActivityConsultDetailBinding.inflate(layoutInflater) }
    private val viewModel by viewModel<ConsultDetailViewModel>()
    private val mediaViewModel by viewModel<MediaItemViewModel> { parametersOf(false) }
    private val mAdapter by lazy { ImageTextAdapter() }
    private val controller by lazy { VodController(this@ConsultDetailActivity) }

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
        val consultId = intent.getStringExtra("caseId") ?: return
        viewModel.consultData.observe(this) { result ->
            result.doOnSuccessWithValue { data ->
                mStatusView.dismiss()
                binding.ibBack.setImageResource(R.mipmap.ic_back_white)
                mAdapter.submitList(data.caseDesc)
                controller.setThumb(AppUtil.unitUrl(data.caseCover))
                controller.setTitle(data.caseTitle)
                binding.ibCollect.isSelected = data.collectStatus
                mShareDialogFragment!!.setShareItem(
                    ShareItem(
                        data.caseTitle,
                        data.caseSubtitle,
                        data.shareUrl,
                        AppUtil.unitUrl(data.caseCover)
                    )
                )
                if (!data.vodPlayInfo.sdPlayUrl.isNullOrEmpty()) {
                    binding.videoView.setUrl(data.vodPlayInfo.sdPlayUrl)
                    binding.videoView.start()
                }
            }
            result.doOnFailure { _, _ ->
                mStatusView.error {
                    onClick = { viewModel.getConsultData(consultId) }
                }
            }
        }
        mShareDialogFragment = ShareDialogFragment.getInstance()
        initPlayer()
        binding.rv.layoutManager = LinearLayoutManager(this)
        binding.rv.adapter = mAdapter
        binding.ibBack.onClick = { finish() }
        binding.ibCollect.onClick = { collect() }
        binding.ibShare.onClick = {
            mShareDialogFragment?.show(supportFragmentManager)
        }
//        mScreenCostFragment = ScreenCostFragment.getInstance()
//        mScreenCostFragment?.setOnPlaySuccessListener {
//            binding.videoView.pause()
//            controller.showScreenCost()
//        }
        //require data --start-------
        mStatusView.loading()
        binding.ibBack.setImageResource(R.mipmap.ic_back_grey)
        binding.root.bringChildToFront(binding.ibBack)
        viewModel.getConsultData(consultId)
        // -----end-------
        viewModel.collectState.observe(this) {
            it.doOnSuccessWithMsg {
                binding.ibCollect.isEnabled = true
                val state = viewModel.consultData.value?.result?.collectStatus ?: false
                binding.ibCollect.isSelected = !state
            }
            it.doOnFailure { _, s ->
                ToastUtils.show(this, s)
                binding.ibCollect.isEnabled = true
            }
        }
    }

    private fun initPlayer() {
        controller.setEnableOrientation(true)
        controller.addControlComponent(GestureView(this))
        controller.setOnVodCallback(object : OnVodCallback {
            override fun startLastRecord() {
                //自动播放
            }

//            override fun screenCost() {
//                val temp = viewModel.consultData.value?.result?.vodPlayInfo?.sdPlayUrl ?: return
//                mScreenCostFragment!!.show(
//                    supportFragmentManager,
//                    arrayListOf(temp), 0
//                )
//            }

            override fun toAudio() {
                viewModel.consultData.value?.doOnSuccessWithValue {
                    mediaViewModel.assignPlayData(it)
                    mediaViewModel.togglePlay(it.caseId, binding.videoView.currentPosition)
                    AudioBrowseActivity.launch(this@ConsultDetailActivity)
                    finish()
                }
            }

            override fun toShare() {
                controller.hide()
                mShareDialogFragment!!.show(supportFragmentManager)
            }

            override fun onCompleted() {
                //只有单集
            }

            override fun onProgressChanged(duration: Int, position: Int) {
                //没有回调
            }
        })
        binding.videoView.setScreenScaleType(BaseVideoView.SCREEN_SCALE_16_9)
        binding.videoView.setVideoController(controller)
    }

    private fun collect() {
        viewModel.collect()
        binding.ibCollect.isEnabled = false
    }

    @Deprecated("Deprecated in Java")
    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (!binding.videoView.onBackPressed()) {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        binding.videoView.release()
        super.onDestroy()
    }

    companion object {

        @JvmStatic
        fun launch(context: Context, caseId: String?) {
            val intent = Intent(context, ConsultDetailActivity::class.java)
            intent.putExtra("caseId", caseId)
            context.startActivity(intent)
        }
    }
}