package com.sharker.ui.interperBook

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.common.FlowBus
import com.common.anko.bold
import com.common.anko.dp
import com.common.anko.onClick
import com.common.anko.padding_horizontal
import com.common.anko.textStyle
import com.sharker.R
import com.sharker.app.Constant
import com.sharker.base.BaseKActivity
import com.sharker.bean.GroupModifiedState
import com.sharker.bean.interpretBook.InterperBookDetails
import com.sharker.bean.other.ShareItem
import com.sharker.bean.pay.AlipayInfo
import com.sharker.bean.pay.PayParams
import com.sharker.bean.pay.WXpayInfo
import com.sharker.databinding.ActivityInterperBookDetailsBinding
import com.sharker.receiver.AppReceiver
import com.sharker.receiver.OnBroadcastReceiveListener
import com.sharker.ui.common.dialog.ShareDialogFragment
import com.sharker.ui.common.pay.OrderContract
import com.sharker.ui.common.pay.OrderPresenter
import com.sharker.ui.interperBook.fragment.LearnMaterialFragment
import com.sharker.ui.interperBook.fragment.TeachSelectionFragment
import com.sharker.ui.interperBook.viewmodel.InterperBookModel
import com.sharker.ui.interperBook.viewmodel.MediaItemTeachViewModel
import com.sharker.ui.lesson.activity.AudioBrowseActivity
import com.sharker.ui.shop.activity.PaySuccessActivity
import com.sharker.util.AliPayUtils
import com.sharker.util.AliPayUtils.AliPayCallback
import com.sharker.util.AppUtil
import com.sharker.util.ContextExt.color
import com.sharker.util.NumberUtils
import com.sharker.util.ToastUtils
import com.sharker.util.ViewPager2Helper.bind
import com.sharker.util.WxPayUtils
import com.sharker.util.immersive
import com.sharker.video.controller.VodController
import com.sharker.video.view.GestureView
import com.sharker.view.ChoosePayTypeDialog
import com.sharker.view.ScaleTransitionPagerTitleView
import com.sharker.view.StatusView
import com.sharker.voice.notInPlayState
import com.umeng.socialize.UMShareAPI
import net.lucode.hackware.magicindicator.buildins.commonnavigator.CommonNavigator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.CommonNavigatorAdapter
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerIndicator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerTitleView
import net.lucode.hackware.magicindicator.buildins.commonnavigator.indicators.LinePagerIndicator
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf
import xyz.doikki.videoplayer.player.BaseVideoView
import xyz.doikki.videoplayer.player.ProgressManager
import java.math.BigDecimal

class InterperBookDetailsActivity : BaseKActivity(), OrderContract.View {
    private val binding by lazy { ActivityInterperBookDetailsBinding.inflate(layoutInflater) }
    private var frags: ArrayList<Fragment> = arrayListOf()
    private val mediaViewModel by viewModel<MediaItemTeachViewModel> { parametersOf(false) }
    private var interperBookDetails: InterperBookDetails? = null
    private var controller: VodController? = null
    private val viewModel by viewModel<InterperBookModel>()
    private var mInterperId: String? = null
    private val mStatusView by lazy { StatusView(binding.root) }
    private var orderPresenter: OrderPresenter? = null
    private var params: PayParams? = null
    private var receiver: AppReceiver? = null
    private var mShareDialogFragment: ShareDialogFragment? = null
    override fun getLayoutId(): View {
        return binding.root
    }

    override fun initView() {
        immersive(Color.WHITE, true)
        if (mediaViewModel.mediaPlayState.value?.notInPlayState == false) {
            mediaViewModel.stop()
        }
        initDialog()
        receiver = AppReceiver(this, Constant.ACTION_WX_PAY_SUCCESS)
        receiver?.setOnReceiverListener(OnBroadcastReceiveListener { action: String, b: Bundle? ->
            if (Constant.ACTION_WX_PAY_SUCCESS == action) {
                ToastUtils.show(this, "支付成功")
                getData()
            }
        })
        binding.ibBack.onClick = {
            if (controller?.isLocked == true) {
                ToastUtils.show(this, "请先解锁屏幕")
            } else {
                if (binding.videoView.isFullScreen) {
                    binding.videoView.stopFullScreen()
                } else {
                    //   finish()
                    onBackPressed()
                }
            }
        }

        binding.ibShare.onClick = {
            mShareDialogFragment!!.show(supportFragmentManager)
        }
        mInterperId = intent.getStringExtra(interperId)

        mInterperId?.let { viewModel.getInterpretBook(it) }
        mStatusView.loading()
        getData()

        //播放选择的视频
        viewModel.browseObserver.observe(this) { onCourseItemSelected(it) }
        //收藏
        binding.ibCollect.onClick = { viewModel.collectTeach() }
        viewModel.collectButtonRes.observe(this) { binding.ibCollect.setImageResource(it) }
        initViewPager()
        initIndicator()
        initVideo()
    }

    fun getData() {
        mInterperId?.let { viewModel.getInterpretBook(it) }
        mStatusView.loading()
        viewModel.interpretBookObserver.observe(this) { data ->
            data.doOnSuccessWithValue {
                mStatusView.dismiss()
                interperBookDetails = data.result
                interperBookDetails?.let {
                    binding.includeBuy.tvBookDetailsBuy.text =
                        "￥ ${NumberUtils.changeF2Y(interperBookDetails?.price?.toLong() ?: 0)} 立即购买"
                    //hasPurchaseds 是否已经购买
                    binding.includeBuy.llBookDetailsBuy.isVisible =
                        interperBookDetails?.hasPurchased != true
                    initPlayer()

                    mShareDialogFragment?.setShareItem(
                        ShareItem(
                            it.title,
                            it.subtitle,
                            it.shareUrl,
                            AppUtil.unitUrl(it.cover)
                        )
                    )
                }

            }
            data.doOnFailure { i, s ->
                ToastUtils.show(this, s)
            }

        }
    }
    private fun initDialog() {
        mShareDialogFragment = ShareDialogFragment.getInstance()
    }
    fun initVideo() {
        orderPresenter = OrderPresenter(this)
        binding.includeBuy.tvBookDetailsBuy.setOnClickListener {
            viewModel.interpretBookObserver.value?.doOnSuccessWithValue {
                params = PayParams("12", it.interpretId, null)
                val dialog = ChoosePayTypeDialog(this@InterperBookDetailsActivity)
                dialog.setAliPaySelected {
                    orderPresenter!!.order(this@InterperBookDetailsActivity, "alipay_APP", params)
                    dialog.dismiss()
                }.setWxPaySelected {
                    orderPresenter!!.order(this@InterperBookDetailsActivity, "wxPay_APP", params)
                    dialog.dismiss()
                }.show()

            }
        }
    }


    private fun initViewPager() {
        //2-报名成功  1-审核中  负1-报名失败，不传applyStatus查全部
        var allMyEntry = LearnMaterialFragment()
        var bundleAllMyEntry = Bundle()
        bundleAllMyEntry.putParcelable("status", interperBookDetails)
        allMyEntry.arguments = bundleAllMyEntry

        var reviewFrag = TeachSelectionFragment()
        var bundleReview = Bundle()
        bundleReview.putParcelable("status", interperBookDetails)
        reviewFrag.arguments = bundleReview

        frags.add(allMyEntry)
        frags.add(reviewFrag)
        //是否滑动
        binding.viewPager.isUserInputEnabled = true
        binding.viewPager.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount(): Int = frags.size

            override fun createFragment(position: Int): Fragment {
                return frags[position]
            }
        }

    }

    private fun initIndicator() {
        val tabTitles = arrayOf("学习资料", "讲书选集")
        val commonNavigator = CommonNavigator(this)
        //是否均分
        commonNavigator.isAdjustMode = false
        commonNavigator.adapter = object : CommonNavigatorAdapter() {


            override fun getCount(): Int {
                return tabTitles.size
            }

            override fun getTitleView(context: Context, index: Int): IPagerTitleView {
                return ScaleTransitionPagerTitleView(context).apply {
                    normalColor = context.color(R.color.color999999)
                    selectedColor = context.color(R.color.color000000)
                    text = tabTitles[index]
                    textStyle = bold
                    textSize = 15F
                    padding_horizontal = 15
                    onClick = {
                        binding.viewPager.currentItem = index
                    }
                }
            }

            override fun getIndicator(context: Context): IPagerIndicator {
                val indicator = LinePagerIndicator(context)
                indicator.mode = LinePagerIndicator.MODE_EXACTLY
                indicator.lineHeight = 3F.dp
                indicator.lineWidth = 16F.dp
                indicator.roundRadius = 1.5F.dp
                indicator.startInterpolator = AccelerateInterpolator()
                indicator.endInterpolator = DecelerateInterpolator(1.6f)
                indicator.setColors(context.color(R.color.colorF66C5E))
                return indicator
            }
        }
        binding.indicator.navigator = commonNavigator
        binding.indicator.bind(binding.viewPager)
        // initVideo(interperBookDetails)
    }

    //初始话播放
    private fun initPlayer() {
        controller = VodController(this)
        controller?.setEnableOrientation(true)
        //隐藏转语音图标
        controller?.setVisibilityTeach()
        controller?.addControlComponent(GestureView(this))
        controller?.setOnVodCallback(object : VodController.OnVodCallback {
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
                controller!!.hide()
//                viewModel.interpretBookObserver.value?.doOnSuccessWithValue {
//                    val courseId = viewModel.browseObserver.value?.videoId
//                    mediaViewModel.assignPlayData(it)
//                    mediaViewModel.togglePlay(courseId, binding.videoView.currentPosition)
//                    AudioBrowseActivity.launch(this@InterperBookDetailsActivity)
//                    finish()
//                }
            }

            override fun toShare() {
                controller!!.hide()
                mShareDialogFragment?.show(supportFragmentManager)
            }

            override fun onCompleted() {
                viewModel.setBroadcast(REQUEST_NEXT)
            }

            override fun onProgressChanged(duration: Int, position: Int) {
                if (duration != 0) {
                    viewModel.setBroadcast(
                        REQUEST_PROGRESS, position.toFloat() / duration
                    )
                }
            }
        })
        binding.videoView.setScreenScaleType(BaseVideoView.SCREEN_SCALE_16_9)
        binding.videoView.setVideoController(controller)
        binding.videoView.setProgressManager(object : ProgressManager() {
            override fun saveProgress(url: String?, progress: Long) {

                viewModel.interpretBookObserver.value?.doOnSuccessWithValue { album ->
                    val saveObj = album.videoList?.find { it.vodPlayInfo.sdPlayUrl == url }

                    if (saveObj != null) {
                        val duration = saveObj.vodPlayInfo.duration * 1000
                        if (duration == 0F) return@doOnSuccessWithValue
                        val percent: Float = BigDecimal(progress.toDouble() / duration).setScale(
                            2, BigDecimal.ROUND_HALF_UP
                        ).toFloat()

//                        if (percent - saveObj.playProgress < 0.05) return@doOnSuccessWithValue

                        viewModel.reportProgress(percent)
                    }
                }
            }

            override fun getSavedProgress(url: String?): Long {

                val current = viewModel.browseObserver.value
                val progress = current?.playProgress ?: 0F
                return if (progress > 0.95) {
                    0L
                } else {
                    val duration = (current?.vodPlayInfo?.duration ?: 0F) * 1000
                    (progress * duration).toLong()
                }
            }
        })
        //设置封面图
        controller?.setThumb(AppUtil.unitUrl(interperBookDetails?.thumb))

    }

    private fun onCourseItemSelected(data: InterperBookDetails.TeachVideo?) {
        data ?: return
        binding.videoView.release()
        controller!!.setTitle(data.title)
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
        //上报时间 做播放记录使用
    //   viewModel.reportStay((System.currentTimeMillis() - time) / 1000)
//        val duration = saveObj.vodPlayInfo.duration * 1000
//        if (duration == 0F) return
//        val percent: Float = BigDecimal(progress.toDouble() / duration).setScale(
//            2, BigDecimal.ROUND_HALF_UP
//        ).toFloat()
//        if (percent - saveObj.playProgress < 0.05)
//        viewModel.reportProgress(if (percent > 0.95) 1F else percent)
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
        orderPresenter!!.detach()
        super.onDestroy()
    }

    companion object {
        const val interperId = "com.sharker.interperBook"
        const val REQUEST_NEXT = "com.sharker.albumTeach.next"
        const val REQUEST_PROGRESS = "com.sharker.albumTeach.progress"

        @JvmStatic
        fun launch(context: Context?, InterperId: String?) {
            val intent = Intent(context, InterperBookDetailsActivity::class.java)
            intent.putExtra(interperId, InterperId)
            context?.startActivity(intent)
        }
    }

    override fun orderSuccess(order: AlipayInfo?) {
        if (order == null) {
            return
        }
        AliPayUtils.toPay(this, order.payParam, object : AliPayCallback {
            override fun onSuccess() {
                ToastUtils.show(this@InterperBookDetailsActivity, "支付成功")
                //  PaySuccessActivity.launch(this@InterperBookDetailsActivity, params!!.productType)
                getData()

            }

            override fun onError(error: String) {
                ToastUtils.show(this@InterperBookDetailsActivity, error)
            }
        })
    }

    override fun orderSuccess(order: WXpayInfo?) {
        if (order != null) {
            WxPayUtils.toWXPayNotSign(this, order.payParam)
        }
    }

    override fun orderFail(msg: String?) {
        ToastUtils.show(this, msg)
    }
}