package com.sharker.ui.lesson

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.NotificationManagerCompat
import androidx.fragment.app.Fragment
import com.scwang.smart.refresh.layout.SmartRefreshLayout
import com.sharker.R
import com.sharker.bean.*
import com.sharker.bean.interpretBook.HomeInterperBook
import com.sharker.bean.lecture.LectureEntity
import com.sharker.bean.week.WeekLive
import com.sharker.component.IRecommendPresenter
import com.sharker.component.RecommendUI
import com.sharker.ui.LiveTopicActivity
import com.sharker.ui.consult.action.ConsultCaseActivity
import com.sharker.ui.consult.action.ConsultDetailActivity
import com.sharker.ui.interperBook.InterperBookActivity
import com.sharker.ui.interperBook.InterperBookDetailsActivity
import com.sharker.ui.lesson.activity.AudioListActivity
import com.sharker.ui.lesson.activity.CollegeCourseActivity
import com.sharker.ui.lesson.activity.HotKnowledgeActivity
import com.sharker.ui.lesson.activity.VideoCourseActivity
import com.sharker.ui.main.H5Activity
import com.sharker.util.CheckLoginUtils
import com.sharker.util.ViewUtil
import com.sharker.view.MySwitch
import com.sharker.viewmodel.LiveBrowseViewModel
import com.sharker.viewmodel.RecommendViewModel

import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import splitties.intents.start
import timber.log.Timber

/**
 * @description:
 * @author:  79120
 * @date :   2022/2/14 13:17
 */
class RecommendFragment : Fragment(), IRecommendPresenter {
    private val viewModel by sharedViewModel<RecommendViewModel>()
    private val viewModelLive by viewModel<LiveBrowseViewModel>()
    private val ui by lazy { RecommendUI(requireContext(), this) }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = ui.root

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        viewModel.data.observe(viewLifecycleOwner) { data ->
            if (view is SmartRefreshLayout) {
                view.finishRefresh()
            }
            data.doOnSuccessWithValue { value -> ui.updateBaseUI(value) }
            data.doOnFailure { _, _ -> }
        }
        context?.let {
            marketResult =
                registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                    result?.let { it1->
                        val isPushOpen = isNotificationEnabled(it)
                        remind?.isChecked = isPushOpen
                    }
                }
        }

        viewModel.liveState.observe(viewLifecycleOwner) { result ->
            result?.let {
                toLiveDetailPage(result)
            }
        }
        viewModel.hotCourse.observe(viewLifecycleOwner) { data ->
            data.doOnSuccessWithValue { ui.updateHotLessonUI(it.records.take(3)) }
        }

        viewModel.hotLive.observe(viewLifecycleOwner) { data ->
            data.doOnSuccessWithValue { ui.updateHotLiveUI(it.take(3)) }
        }
        viewModel.hotLive.observe(viewLifecycleOwner) { data ->
            data.doOnSuccessWithValue { ui.updateHotLiveUI(it.take(3)) }
        }
        viewModel.topicData.observe(viewLifecycleOwner) { data ->
            data.doOnSuccessWithValue { ui.updateLiveTopics(it) }
        }
        viewModel.lectureObserver.observe(viewLifecycleOwner) { data ->
            data.doOnSuccessWithValue { ui.updateLectureZone(it) }
        }
        viewModel.interpretBookObserver.observe(viewLifecycleOwner) { data ->

            data.doOnSuccessWithValue {
                ui.updateInterperBook(it)
            }

        }
        //每周一播
        ui.weekBroadcastUI()
        //每周一播
        viewModel.weekBroadcastData.observe(viewLifecycleOwner) { data ->
            data.doOnSuccessWithValue {
                ui.updateWeekBroadcast(it)
            }

        }
        viewModel.getNewAndTopData()
        viewModelLive.liveData.observe(viewLifecycleOwner) { result ->
            if (result.liveStatus == 3) {
                H5Activity.launch(context, result?.livePreviewUrl)
            } else {
                result.jump(requireContext())
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.getHomeTopic()
        viewModel.getLecture()
        viewModel.getInterpretBook()
        viewModel.getWeekBroadcast()
    }

    override fun getData() {
        viewModel.getHomeData(false)
        viewModel.getWeekBroadcast()
        viewModel.getNewAndTopData()
        viewModel.getHomeTopic()
        viewModel.getLecture()
        viewModel.getInterpretBook()
    }

    override fun visitRedirect(redirect: Redirect?) {
        if (redirect == null || CheckLoginUtils.isLogout(context)) return
        redirect.jump(context) {
            viewModel.getLiveStatus(it)
        }
    }

    override fun visitAlbumList(college: Int) {
        if (CheckLoginUtils.isLogout(context)) return
        start(CollegeCourseActivity) { _, extrasSpec -> extrasSpec.type = college }
    }

    override fun visitLiveTopicDetail(columnId: Int?) {
        columnId?.let {
            start(LiveTopicActivity) { _, extrasSpec ->
                extrasSpec.topicColumnId = it
            }
        }
    }

    override fun visitAlbumDetail(album: AlbumData?) {
        if (CheckLoginUtils.isLogout(context)) return
        album ?: return
        if (album.albumMediaType == 0) {
            VideoCourseActivity.launch(requireContext(), album.albumId)
        } else {
            AudioListActivity.launch(context, album.albumId)
        }
    }

    override fun visitLiveDetail(columnId: Int?) {
        columnId?.let { viewModel.getLiveStatus(it) }
    }

    override fun visitHotspot(id: String?) {
        HotKnowledgeActivity.launch(context, id?.toInt() ?: 0)
    }

    override fun visitCaseList() {
        startActivity(Intent(context, ConsultCaseActivity::class.java))
    }

    override fun visitCaseDetail(caseId: String?) {
        ConsultDetailActivity.launch(requireContext(), caseId)
    }

    override fun visitConsultantList() {
        parentFragmentManager.setFragmentResult("toConsultant", Bundle.EMPTY)
    }

    override fun visitLectureList() {
        parentFragmentManager.setFragmentResult("toLecture", Bundle.EMPTY)
    }

    override fun visitInterperBookList() {
        if (!ViewUtil.isFastClick()) {
            val intent = Intent(context, InterperBookActivity::class.java)
            context?.startActivity(intent)
        }
    }


    override fun visitConsultantDetail(consultant: Consultant) {
        val intent = Intent(context, ConsultantDetailActivity::class.java)
        intent.putExtra(ConsultantDetailActivity.KEY_CONSULTANT, consultant)
        context?.startActivity(intent)
    }

    override fun visitLectureDetail(lecture: LectureEntity?) {
        H5Activity.launch(context, lecture?.lectureUrl)
    }

    override fun visitWeekDetail(columnDescUrl: String) {
        H5Activity.launch(context, columnDescUrl)
    }
    private var marketResult: ActivityResultLauncher<Intent>? = null
    var remind :MySwitch?=null
    override fun visitWeekRemind() {
        context?.let {
            var chooseView = LayoutInflater.from(it).inflate(R.layout.dialog_tips, null)
            var builder = Dialog(it)
            builder!!.setContentView(chooseView!!)
            val isPushOpen = isNotificationEnabled(it)
            remind = chooseView?.findViewById<MySwitch>(R.id.cb)
            remind?.isChecked = isPushOpen
            remind?.setOnClickListener { startModifyState() }

            builder!!.getWindow()!!.setBackgroundDrawable(BitmapDrawable())
            builder!!.getWindow()!!.setBackgroundDrawableResource(android.R.color.transparent)
            builder!!.show()
        }

    }

    private fun isNotificationEnabled(context: Context): Boolean {
        return NotificationManagerCompat.from(context.applicationContext).areNotificationsEnabled()
    }
    private fun startModifyState() {
        activity?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                //这种方案适用于 API 26, 即8.0（含8.0）以上可以用
                val intent = Intent()
                intent.action = Settings.ACTION_APP_NOTIFICATION_SETTINGS
                intent.putExtra(Settings.EXTRA_APP_PACKAGE, it.packageName)
                intent.putExtra(Settings.EXTRA_CHANNEL_ID, it.applicationInfo.uid)
                marketResult?.launch(intent)
            } else {
                if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.LOLLIPOP_MR1) {
                    try {
                        val intent = Intent(Settings.ACTION_SETTINGS)
                        marketResult?.launch(intent)
                    } catch (e: Exception) {
                        Timber.e(e)
                    }
                } else {
                    try {
                        val localIntent = Intent()
                        localIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        localIntent.action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                        localIntent.data =
                            Uri.fromParts("package", it.packageName, null)
                          marketResult?.launch(it.intent)
                    } catch (e: Exception) {
                        try {
                            val intent = Intent(Settings.ACTION_SETTINGS)
                            marketResult?.launch(intent)
                        } catch (e1: Exception) {
                            Timber.e(e1)
                        }
                    }
                }
            }
        }

    }
    override fun onDestroy() {
        marketResult?.unregister()
        super.onDestroy()
    }
    var weekBaseLive: WeekLive? = null
    override fun visitOneWeekDetail(weekLive: WeekLive?) {
        println("dddddddddddd" + weekLive?.columnId)
        weekBaseLive = weekLive
        //weekLive?.columnId?.let { viewModel.getLiveStatus(it) }
        viewModelLive.refreshLiveData(weekLive?.liveId.toString())

    }

    override fun visitinterperBookDetail(lecture: HomeInterperBook?) {
        InterperBookDetailsActivity.launch(context, lecture?.interpretId)
    }


    private fun toLiveDetailPage(columnInfo: ApiResult<LiveColumnData>) {
        columnInfo.doOnSuccessWithValue {
            it.jump(requireContext())
        }
    }

}