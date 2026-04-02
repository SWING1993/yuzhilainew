package com.sharker.ui.group.activity

import android.Manifest.permission
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.common.anko.corner
import com.common.anko.dp
import com.common.anko.onClick
import com.common.view.Toasty
import com.sharker.R
import com.sharker.adapter.GroupNewAdapter
import com.sharker.bean.ApiResult
import com.sharker.bean.GroupJoiner
import com.sharker.bean.UserData
import com.sharker.bean.group.Group
import com.sharker.databinding.ActivityNewGroupBinding
import com.sharker.image.picker.AlbumSelectActivity
import com.sharker.util.FileUtil
import com.sharker.util.immersive
import com.sharker.viewmodel.GroupNewViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class NewGroupActivity : AppCompatActivity() {
    private var coverStr: String? = null
    private val binding by lazy { ActivityNewGroupBinding.inflate(layoutInflater) }
    private val viewModel by viewModel<GroupNewViewModel>()
    private val rvAdapter by lazy { GroupNewAdapter(viewModel.createCreator()) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        immersive(darkMode = true)
        binding.toolBar.setNavigationOnClickListener { finish() }
        binding.tvCreate.corner = 20F.dp
        rvAdapter.setOnGroupInvitedListener {
            val intent = Intent(this@NewGroupActivity, NewGrouperInviteActivity::class.java)
            joinerInvite.launch(intent)
        }
        binding.rv.layoutManager = GridLayoutManager(this, 5)
        binding.rv.adapter = rvAdapter
        val permissions = arrayOf(permission.CAMERA, permission.READ_EXTERNAL_STORAGE)
        binding.groupAvatar.onClick = {
            albumRequired.launch(Intent(this, AlbumSelectActivity::class.java))
//            albumPermissions.launch(permissions)
        }
        binding.tvCreate.onClick = { createGroup() }
        viewModel.createResult.observe(this) { handleCreateResult(it) }
        coverStr = FileUtil.getDrawableStr(this, R.mipmap.icon_yuzhilai_normal)
    }

    private fun handleCreateResult(result: ApiResult<Group>) {
        result.doOnSuccess { s, group ->
            Toasty.success(this, s ?: "操作成功").show()
            val intent = Intent()
            intent.putExtra("group", group)
            setResult(RESULT_OK, intent)
            finish()
        }
        result.doOnFailure { _, s ->
            Toasty.error(this, s ?: "操作失败").show()
        }
    }

    private val albumRequired = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val temp = result?.data?.getStringExtra("uri")
        if (temp.isNullOrEmpty()) {
            Toasty.error(this, "图片获取失败，请重试！").show()
        } else {
            val uri = Uri.parse(temp)
            Glide.with(this).load(uri).transform(CenterCrop(), RoundedCorners(8.dp))
                .into(binding.groupAvatar)
            coverStr = FileUtil.getImageStr(uri, contentResolver)
        }
    }

    private val albumPermissions = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        for (item in result) {
            if (!item.value) return@registerForActivityResult
        }
        albumRequired.launch(Intent(this, AlbumSelectActivity::class.java))
    }

    @Suppress("DEPRECATION")
    private val joinerInvite = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val inviters = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            result?.data?.getParcelableArrayListExtra("inviters", UserData::class.java)
        } else {
            result?.data?.getParcelableArrayListExtra("inviters")
        }
        val inviterMaps = inviters?.map {
            GroupJoiner(it.userNickname, it.userAvatar, it.userId, it.userTel)
        }
        rvAdapter.addData(inviterMaps)
    }

    private fun createGroup() {
        if (coverStr == null) {
            Toasty.warning(this, "请选择小组头像").show()
            return
        }
        val groupName = binding.et.text.toString().trim()
        if (groupName.isEmpty()) {
            Toasty.warning(this, "请输入小组名称").show()
            return
        }
        viewModel.createGroup(groupName, coverStr!!, rvAdapter.getJoinerIds())
    }

    override fun onDestroy() {
        super.onDestroy()
        albumPermissions.unregister()
        albumRequired.unregister()
        joinerInvite.unregister()
    }
}