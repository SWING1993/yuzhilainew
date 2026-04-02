package com.sharker.ui.user.activity

import android.content.Intent
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.sharker.base.BaseKActivity
import com.sharker.bean.user.TeachInfo

import com.sharker.databinding.ActivityTeachBinding
import com.sharker.ui.lesson.activity.HotKnowledgeActivity
import com.sharker.ui.lesson.activity.VideoCourseActivity
import com.sharker.ui.user.adapter.TeachAdapter
import com.sharker.util.immersive
import com.sharker.viewmodel.SelfModel
import org.koin.androidx.viewmodel.ext.android.viewModel


class TeachActivity : BaseKActivity() {
    private val binding by lazy { ActivityTeachBinding.inflate(layoutInflater) }
    private var mAdapter: TeachAdapter? = null
    private val viewModel by viewModel<SelfModel>()
    private var noDataView: View? = null
    override fun getLayoutId(): View {
        return binding.root
    }

    override fun initView() {
        immersive(darkMode = true)
        binding.topBar.setNavigationOnClickListener { onBackPressed() }
        viewModel.getTeachVideo()
        noDataView = layoutInflater.inflate(
            com.sharker.R.layout.layout_no_data1, binding.rvTeach?.parent as ViewGroup, false
        )
        viewModel.teachResult.observe(this) {

            if (it.result?.isNotEmpty() == true) {
                mAdapter?.setNewData(it.result)
            } else {
                mAdapter?.emptyView = noDataView
            }
        }

        binding.rvTeach?.let { recyclerView ->
            val adapter = TeachAdapter()
            mAdapter = adapter
            recyclerView.layoutManager = LinearLayoutManager(this)
            recyclerView.adapter = adapter
        }
        mAdapter?.setOnItemSingleClickListener { it->
//            val intent = Intent(this, TeachPlayActivity::class.java)
//            startActivity(intent)
            TeachPlayActivity.launch(this@TeachActivity, it)
//            VideoCourseActivity.launch(this@TeachActivity, it.video)
//      HotKnowledgeActivity.launch(this@TeachActivity, it.video.toInt())
        }

    }
}