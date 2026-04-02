package com.sharker.ui.group.activity

import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import com.common.FlowBus
import com.common.anko.dp
import com.common.anko.onClick
import com.common.decoration.RecyclerLinearDivider
import com.sharker.adapter.*
import com.sharker.app.Constant
import com.sharker.bean.GroupModifiedState
import com.sharker.bean.group.Group
import com.sharker.databinding.ActivityMyGroupBinding
import com.sharker.util.immersive
import com.sharker.viewmodel.GroupViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class MyGroupActivity : AppCompatActivity() {
    private val binding by lazy { ActivityMyGroupBinding.inflate(layoutInflater) }
    private val rvAdapter by lazy { GroupAdapter() }
    private val stateAdapter by lazy { StatusAdapter {} }
    private val viewModel by viewModel<GroupViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        immersive(darkMode = true)
        binding.topBar.setNavigationOnClickListener { finish() }
        binding.rv.layoutManager = LinearLayoutManager(this)
        binding.rv.addItemDecoration(RecyclerLinearDivider(10.dp, Color.TRANSPARENT))
        rvAdapter.setOnItemClickListener {
            GroupDetailActivity.launch(this, it.groupId)
        }
        binding.rv.adapter = ConcatAdapter(rvAdapter, stateAdapter)
        binding.swipe.setOnRefreshListener { viewModel.fetchData() }
        viewModel.groupsData.observe(this) { result ->
            binding.swipe.finishRefresh()
            result.doOnSuccessWithValue { data ->
                rvAdapter.submitData(data)
                if (data.isEmpty()) {
                    stateAdapter.submit(STATE_EMPTY)
                } else {
                    stateAdapter.submit(STATE_NORMAL)
                }
            }
            result.doOnFailure { _, _ ->
                stateAdapter.submit(STATE_ERROR)
            }
        }
        stateAdapter.submit(STATE_LOADING)
        viewModel.fetchData()
        binding.tvAdd.onClick = {
            val intent = Intent(this, NewGroupActivity::class.java)
            createResult.launch(intent)
        }
        FlowBus.with<GroupModifiedState>(Constant.KEY_MSG).register(this) { state ->
            if (state.changed) {
                rvAdapter.modifyTheItem(state.group)
            } else {
                rvAdapter.removeItemById(state.group.groupId)
            }
        }
    }

    @Suppress("DEPRECATION")
    private val createResult = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val group = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            result?.data?.getParcelableExtra("group", Group::class.java)
        } else {
            result?.data?.getParcelableExtra("group")
        }
        if (group != null) {
            stateAdapter.submit(STATE_NORMAL)
            rvAdapter.addData(group)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        createResult.unregister()
    }
}