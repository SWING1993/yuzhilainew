package com.sharker.ui.live.action

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sharker.R
import com.sharker.image.browse.ImagePreviewActivity
import com.sharker.ui.live.adapter.PptItemAdapter
import com.sharker.util.AppUtil
import com.sharker.util.ToastUtils
import com.sharker.util.ViewUtil
import com.sharker.viewmodel.LiveBrowseViewModel
import com.sharker.widget.AlertDialog.MessageBuilder
import org.koin.androidx.viewmodel.ext.android.sharedViewModel

/**
 * A simple [Fragment] subclass.
 */
class PptItemFragment : Fragment() {
    private val viewMode by sharedViewModel<LiveBrowseViewModel>()
    private lateinit var mRvAdapter: PptItemAdapter
    private var empty: View? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_ppt_item, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val rv = view.findViewById<RecyclerView>(R.id.rv)
        rv.layoutManager = LinearLayoutManager(context)
        mRvAdapter = PptItemAdapter(this) { item ->
            if (item.pptStatus != 2) {
                if (viewMode.userInfo?.userId == viewMode.liveData.value?.assistantUserId) {
                    showAlertDialog(item.pptId)
                } else {
                    ToastUtils.show(context, "等待解锁")
                }
            } else {
                ImagePreviewActivity.launch(
                    requireActivity(),
                    mRvAdapter.pptUrls,
                    AppUtil.unitUrl(item.pptUrl)
                )
            }
        }
        rv.adapter = mRvAdapter
        viewMode.liveData.observe(viewLifecycleOwner) {
            mRvAdapter.submitList(it.pptList)
            val root = rv.parent as ViewGroup
            if (it.pptList.isNullOrEmpty()) {
                if (empty == null) {
                    empty = layoutInflater.inflate(R.layout.layout_no_data1, root, false)
                    empty!!.findViewById<TextView>(R.id.text).text = getString(R.string.no_ppt)
                }
                ViewUtil.show(empty, root)
            } else {
                ViewUtil.hide(root, empty)
            }
        }
        viewMode.mPptLockLivaData.observe(viewLifecycleOwner) {
            val msg = if (it) "解锁成功" else "解锁失败"
            ToastUtils.show(context, msg)
        }
    }

    private fun showAlertDialog(pptId: Int) {
        MessageBuilder(requireActivity())
            .setTitle(this.getString(R.string.tip))
            .setContent("是否解锁该图片")
            .setOnConfirmClickListener { viewMode.unlock(pptId) }
            .setOnCancelClickListener(null)
            .show()
    }
}