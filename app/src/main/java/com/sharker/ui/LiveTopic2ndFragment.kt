package com.sharker.ui

import android.app.Activity
import android.app.Activity.RESULT_OK
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.common.anko.maxLength
import com.common.decoration.LinearDivider
import com.common.view.Toasty
import com.scwang.smart.refresh.header.ClassicsHeader
import com.scwang.smart.refresh.layout.SmartRefreshLayout
import com.sharker.R
import com.sharker.adapter.LiveTopicCatalogAdapter
import com.sharker.adapter.STATE_NORMAL
import com.sharker.app.PersistentStorage
import com.sharker.bean.*
import com.sharker.bean.group.Group
import com.sharker.dialog.MessageTipDialog
import com.sharker.ui.live.action.LiveBrowseActivity
import com.sharker.view.ListPopupView
import com.sharker.viewmodel.LiveTopicViewModel
import org.koin.android.ext.android.get
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import splitties.bundle.withExtras
import splitties.dimensions.dp
import splitties.resources.color
import splitties.views.*
import splitties.views.dsl.core.*
import splitties.views.dsl.recyclerview.recyclerView
import splitties.views.recyclerview.verticalLayoutManager


/**
 * @description:
 * @author:  79120
 * @date :   2023/2/8 17:59
 */
class LiveTopic2ndFragment : Fragment() {
    private val viewModel by sharedViewModel<LiveTopicViewModel>()
    private var recyclerView: RecyclerView? = null
    private var tvDesc: TextView? = null
    private val rvAdapter by lazy { LiveTopicCatalogAdapter { play(it) } }
    private var popup: ListPopupView? = null
    private var createResult: ActivityResultLauncher<Intent>?=null;
    var smartRefreshLayout:SmartRefreshLayout?=null
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.context.frameLayout {

            add(horizontalLayout {

                gravity = gravityCenterVertical
                backgroundColor = Color.WHITE
                popup = ListPopupView(context)
                popup?.setAnchor(this)
                add(textView {
                    textSize = 13F
                    text = "直播目录"
                    gravity = gravityCenter
                    horizontalPadding = dp(10)
                    background = GradientDrawable().apply {
                        setColor(color(R.color.colorF2F2F2))
                        cornerRadii = FloatArray(8) { dp(15F) }
                        setColor(Color.parseColor("#F7F7F7"))
                        cornerRadii = FloatArray(8) { dp(15F) }
                    }
                    textColorResource = R.color.color666666
                    compoundDrawablePadding = dp(5)
                    setCompoundDrawables(end = R.drawable.ic_drop)
                    onClick { popup?.show() }
                }, lParams(wrapContent, dp(30)) { startMargin = dp(10) })

                tvDesc = textView {
                    textSize = 12F
                    textColorResource = R.color.colorB6B6B6
                }
                add(tvDesc!!, lParams { marginStart = dp(10) })
            }, lParams(matchParent, dp(50)))
            recyclerView = recyclerView {
                layoutManager = verticalLayoutManager()
                adapter = rvAdapter
                addItemDecoration(LinearDivider(color = color(R.color.colorECECEC)))
            }
            smartRefreshLayout = view(::SmartRefreshLayout) {
                setEnableOverScrollBounce(true)
                setEnableOverScrollDrag(true)
                setOnRefreshListener {
                    (context as Activity).  withExtras(LiveTopicActivity.ExtrasSpec) { viewModel.getLiveTopic(
                        LiveTopicActivity.ExtrasSpec.topicColumnId
                    ) }
                }
                setRefreshHeader(ClassicsHeader(context).also { it.setAccentColorId(R.color.color909090) })
            }
            add(smartRefreshLayout!!,lParams(matchParent, matchParent){ topMargin = dp(50) })
            smartRefreshLayout!!.add(recyclerView!!, lParams(matchParent, matchParent))

              add(imageView {
                alpha = 0.4F
                imageResource = R.mipmap.shadows_topbar
            }, lParams(matchParent, dp(5)) { topMargin = dp(50) })
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        popup?.setOnItemClickListener { description ->
            recyclerView?.post {
                val mLayoutManager = recyclerView?.layoutManager as? LinearLayoutManager
                val scrollToPosition = rvAdapter.getHeaderPosition(description)
                mLayoutManager?.scrollToPositionWithOffset(scrollToPosition, 0)
            }
        }
        viewModel.liveTopicObserver.observe(viewLifecycleOwner) { data ->
            smartRefreshLayout?.finishRefresh()
            popup?.setUIData(data.chapterTitles)
            rvAdapter.submit(data.chapters)
            tvDesc?.text = String.format("%d堂课", data.courseItemCount)
        }
        viewModel.confirmObserver.observe(viewLifecycleOwner) { data ->
            data.doOnSuccess { _, _ ->
                rvAdapter.modifyTheItem(data.ext as String?)
            }
        }

    }


    private fun play(liveItem: LiveItem) {
        if (liveItem.purchaseStatus != PURCHASED) {
            Toasty.warning(requireContext(), "请先购买课程").show()
        } else if (liveItem.liveStatus == AVAILABLE_RESERVE) {
            Toasty.warning(requireContext(), "直播尚未开始").show()
        } else if ( liveItem.liveStatus == LIVE_OVER) {
            Toasty.warning(requireContext(), "直播已结束").show()
        }else if (liveItem.liveStatus == AVAILABLE_PLAYBACK){
            if (liveItem.learnStatus == LEARNED) {
                launch(liveItem.liveId)
                //LiveBrowseActivity.launch(requireContext(), liveItem.liveId)
            } else {
                val dialog = get<MessageTipDialog>()
                dialog.setTitleText(getString(R.string.tip))
                dialog.setContentText("确认播放该课程进行学习吗？")
                dialog.setBtnText("确定")
                dialog.setShowCancel(true)
                dialog.setOnDialogButtonClickListener {
                    launch(liveItem.liveId)
                    viewModel.confirm(liveItem.liveId)
                }
                dialog.show(childFragmentManager, "confirm")
            }
        } else if (liveItem.liveStatus == LIVING) {
            if (liveItem.learnStatus == LEARNED) {
                launch(liveItem.liveId)
                //LiveBrowseActivity.launch(requireContext(), liveItem.liveId)
            } else {
                val dialog = get<MessageTipDialog>()
                dialog.setTitleText(getString(R.string.tip))
                dialog.setContentText("确认播放该课程进行学习吗？")
                dialog.setBtnText("确定")
                dialog.setShowCancel(true)
                dialog.setOnDialogButtonClickListener {
                    launch(liveItem.liveId)
                    viewModel.confirm(liveItem.liveId)
                }
                dialog.show(childFragmentManager, "confirm")
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        createResult?.unregister()
        createResult=null;
    }
    public fun launch(liveId: String?){
        if (!PersistentStorage.userToken.isEmpty()) {
            val intent = Intent(requireContext(), LiveBrowseActivity::class.java)
            intent.putExtra("liveId",liveId)
            createResult?.launch(intent)
        }
    }

    fun setActivityResultLauncher(createResult: ActivityResultLauncher<Intent>) {
       this.createResult=createResult;
    }
}