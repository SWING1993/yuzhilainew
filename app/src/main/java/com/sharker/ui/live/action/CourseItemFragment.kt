package com.sharker.ui.live.action

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sharker.R
import com.sharker.bean.ImageText
import com.sharker.adapter.ImageTextAdapter
import com.sharker.bean.LiveItem
import com.sharker.viewmodel.LiveBrowseViewModel
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import java.util.*

class CourseItemFragment : Fragment() {
    private val viewMode by sharedViewModel<LiveBrowseViewModel>()
    private lateinit var mRvAdapter: ImageTextAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_course_item, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val rv = view.findViewById<RecyclerView>(R.id.rv)
        rv.layoutManager = LinearLayoutManager(context)
        mRvAdapter = ImageTextAdapter()
        rv.adapter = mRvAdapter
        viewMode.liveData.observe(viewLifecycleOwner) { setRvData(it) }
    }

    private fun setRvData(roomInfo: LiveItem) {
        val mData: MutableList<ImageText> = ArrayList()
        if (roomInfo.liveCatalog != null) {
            mData.addAll(roomInfo.liveCatalog!!)
        }
        if (roomInfo.liveDesc != null) {
            mData.addAll(roomInfo.liveDesc!!)
        }
        mRvAdapter.submitList(mData)
    }

    companion object {
        fun newInstance() = CourseItemFragment()
    }
}