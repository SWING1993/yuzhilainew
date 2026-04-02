package com.sharker.ui.group.activity

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.common.anko.*
import com.common.decoration.RecyclerLinearDivider
import com.common.view.Toasty
import com.sharker.R
import com.sharker.adapter.GroupKickAdapter
import com.sharker.adapter.SingleItemAdapter
import com.sharker.bean.group.GroupMember
import com.sharker.databinding.ActivityKickOutBinding
import com.sharker.dialog.MessageTipDialog
import com.sharker.util.immersive
import com.sharker.viewmodel.GroupKickViewModel
import org.koin.android.ext.android.get
import org.koin.androidx.viewmodel.ext.android.viewModel
import splitties.dimensions.dp
import splitties.views.dsl.core.*
import splitties.views.gravityCenter
import splitties.views.imageResource
import splitties.views.textColorResource
import splitties.views.textResource

class GroupKickOutActivity : AppCompatActivity() {
    private val binding by lazy { ActivityKickOutBinding.inflate(layoutInflater) }
    private val viewModel by viewModel<GroupKickViewModel>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        immersive(darkMode = true)

        val members = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableArrayListExtra("members", GroupMember::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableArrayListExtra("members")
        }
        binding.toolBar.setNavigationOnClickListener { finish() }
        binding.rv.layoutManager = LinearLayoutManager(this)
        val rvAdapter = if (members != null && members.size > 1) {
            GroupKickAdapter(members.drop(1)).also {
                it.setOnCheckChangedListener { count ->
                    binding.tvConfirm.text = String.format("删除（%d）", count)
                }
            }
        } else {
            SingleItemAdapter(verticalLayout {
                gravity = gravityCenter
                layoutParams = ViewGroup.LayoutParams(matchParent, matchParent)
                add(imageView {
                    imageResource = R.drawable.ic_empty_data
                }, lParams(){
                    topMargin=dp(90)
                })

                add(textView {
                    textSize = 13F
                    textResource = R.string.no_data
                    textColorResource = R.color.color666666
                }, lParams(height = matchParent) {
                    topMargin = dp(30)
                    bottomMargin=dp(300)
                })
            })
        }
        binding.rv.adapter = rvAdapter
        binding.rv.addItemDecoration(RecyclerLinearDivider())
        binding.tvConfirm.onClick = {
            if (rvAdapter is GroupKickAdapter) {
                val checkedIdData = rvAdapter.getCheckedIdData()
                if (checkedIdData.isEmpty()) {
                    Toasty.warning(this, "请选择要删除的组员").show()
                } else {
                    showKickConfirm(checkedIdData)
                }
            }
        }
        viewModel.kicksResult.observe(this) { result ->
            val successList = result.filter { it.succeed() }
            if (successList.isEmpty()) {
                Toasty.warning(this, "删除失败").show()
            } else {
                setResult(RESULT_OK, null)
                finish()
            }
        }
    }

    private fun showKickConfirm(groupItems: List<GroupMember>) {
        val dialog = get<MessageTipDialog>()
        dialog.setTitleText("删除提示")
        dialog.setContentText("确认删除选中的${groupItems.size}位组员？")
        dialog.setOnDialogButtonClickListener {
            val groupId = intent.getIntExtra("groupId", -1)
            viewModel.groupKicks(groupId, groupItems)
        }
        dialog.setShowCancel(true)
        dialog.show(supportFragmentManager, "kick")
    }
}