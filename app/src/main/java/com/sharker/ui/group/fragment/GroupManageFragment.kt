package com.sharker.ui.group.fragment

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.bumptech.glide.Glide
import com.common.anko.corner
import com.common.anko.dp
import com.common.property.Property.viewBinding
import com.common.view.Toasty
import com.sharker.R
import com.sharker.adapter.GroupManageAdapter
import com.sharker.bean.ApiResult
import com.sharker.bean.group.Group
import com.sharker.bean.group.GroupMember
import com.sharker.bean.other.ShareItem
import com.sharker.databinding.FragmentGroupManageBinding
import com.sharker.dialog.BottomListDialog
import com.sharker.image.loader.GlideApp
import com.sharker.image.loader.GlideRequest
import com.sharker.image.picker.AlbumSelectActivity
import com.sharker.ui.common.dialog.ShareDialogFragment
import com.sharker.ui.group.activity.AddGrouperActivity
import com.sharker.ui.group.activity.GroupKickOutActivity
import com.sharker.util.AppUtil
import com.sharker.util.FileUtil
import com.sharker.util.ToastUtils
import com.sharker.viewmodel.GroupDetailViewModel
import org.koin.android.ext.android.get
import org.koin.androidx.viewmodel.ext.android.sharedStateViewModel
import splitties.toast.UnreliableToastApi
import splitties.toast.toast
import splitties.views.onClick


class GroupManageFragment : Fragment(R.layout.fragment_group_manage) {
    private val binding by viewBinding(FragmentGroupManageBinding::bind)
    private val viewModel by sharedStateViewModel<GroupDetailViewModel>()
    private val rvAdapter by lazy { GroupManageAdapter() }

    @OptIn(UnreliableToastApi::class)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.groupAvatar.corner = 8F.dp
        binding.et.setOnEditorActionListener { _, actionId: Int, _ ->
            when (actionId) {
                KeyEvent.KEYCODE_ENDCALL, KeyEvent.KEYCODE_ENTER -> {
                    if (!binding.et.text.isNullOrBlank()) {
//                        imm?.hideSoftInputFromWindow(binding.et.windowToken, 0)
                        viewModel.groupEdit(name = binding.et.text.toString().trim())
                    } else {
                        ToastUtils.show(context, "输入内容不能为空！")
                    }
                    return@setOnEditorActionListener true
                }
                KeyEvent.KEYCODE_BACK -> {
//                    imm?.hideSoftInputFromWindow(binding.et.windowToken, 0)
                    return@setOnEditorActionListener false
                }
                else -> return@setOnEditorActionListener false
            }
        }
        val permissions = arrayOf(Manifest.permission.CAMERA, Manifest.permission.READ_EXTERNAL_STORAGE)
        binding.groupAvatar.onClick { if (viewModel.isLeader())
        //    albumPermissions.launch(permissions)
            albumRequired.launch(Intent(context, AlbumSelectActivity::class.java))
        }

        binding.rv.layoutManager = GridLayoutManager(context, 5)
        rvAdapter.setOnAddOrSubMemberListener { value ->
            when (value) {//to invite grouper
                GroupMember.AddId -> {
                    showBottomDialog()
                }
                GroupMember.SubId -> {// to remove grouper
                    groupKicked.launch(modifiedIntent(GroupKickOutActivity::class.java))
                }
            }
        }
        binding.rv.adapter = rvAdapter
        viewModel.groupData.observe(viewLifecycleOwner) { setTheUiData(it) }
        viewModel.editResult.observe(viewLifecycleOwner) { result ->
            toast(result.msg ?: "")
            result.doOnSuccess { _, _ ->
                refreshGroupMembers()
            }
        }
    }

    private fun refreshGroupMembers() {
        val groupId = viewModel.groupData.value?.result?.groupId ?: return
        viewModel.getGroupDetail(groupId)
        viewModel.mContentModified = true
    }

    @Suppress("DEPRECATION")
    private val grouperInvite = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            refreshGroupMembers()
        }
    }

    @Suppress("DEPRECATION")
    private val groupKicked = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            refreshGroupMembers()
        }
    }

    private val albumRequired = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val temp = result?.data?.getStringExtra("uri")
        if (temp.isNullOrEmpty()) {
            Toasty.error(requireContext(), "图片获取失败，请重试！").show()
        } else {
            val uri = Uri.parse(temp)
            Glide.with(this).load(uri).into(binding.groupAvatar)
            binding.ivRefresh.isVisible = false
            binding.groupAvatar.translationZ = 0F
            val coverStr = FileUtil.getImageStr(uri, requireContext().contentResolver)
            viewModel.groupEdit(avatar = coverStr)
        }
    }

    private val albumPermissions = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        for (item in result) {
            if (!item.value) return@registerForActivityResult
        }
        albumRequired.launch(Intent(context, AlbumSelectActivity::class.java))
    }

    private fun setTheUiData(data: ApiResult<Group>) {
        data.doOnSuccessWithValue { detail ->
            binding.et.hint = detail.groupName
            val transforms: GlideRequest<Drawable> =
                GlideApp.with(this).load(R.mipmap.icon_yuzhilai_normal)
            Glide.with(this).load(AppUtil.unitUrl(detail.groupAvatar))
                .thumbnail(transforms).error(transforms)
                .into(binding.groupAvatar)
            rvAdapter.submitData(viewModel.isLeader(), detail.groupMembers?.toMutableList())
            if (viewModel.isLeader()) {
                binding.et.isEnabled = true
                binding.ivRefresh.isVisible = true
            } else {
                binding.et.isEnabled = false
                binding.ivRefresh.isVisible = false
            }
        }
    }

    private fun showBottomDialog() {
        viewModel.groupData.value?.doOnSuccessWithValue { data ->
            val dialog = get<BottomListDialog>()
            val title = (data.groupName ?: "我的小组").plus("添加组员")
            val array = arrayOf("分享链接邀请加入", "手机号邀请添加")
            dialog.setData(title, array)
            dialog.setOnDescItemClickListener { item ->
                when (item) {
                    array[0] -> {
                        showShareDialog(data.shareUrl, AppUtil.unitUrl(data.groupAvatar))
                    }
                    array[1] -> {
                        grouperInvite.launch(modifiedIntent(AddGrouperActivity::class.java))
                    }
                }
                dialog.dismiss()
            }
            dialog.show(childFragmentManager, "group")
        }
    }

    //弹出分享弹框
    private fun showShareDialog(shareUrl: String?, imageUrl: String) {
        val mShareDialogFragment = ShareDialogFragment.getInstance()
        mShareDialogFragment.setShareItem(
            ShareItem("邀请您加入预知来学习小组", "学习更多美业知识", shareUrl, imageUrl)
        )
        mShareDialogFragment.show(childFragmentManager)
    }

    private fun modifiedIntent(clazz: Class<out Activity>): Intent? {
        val newMembers = ArrayList(rvAdapter.currentList)
        repeat(2) {
            newMembers.removeLast()
        }
        val groupId = viewModel.groupData.value?.result?.groupId ?: return null
        val intent = Intent(context, clazz)
        intent.putExtra("groupId", groupId)
        intent.putParcelableArrayListExtra("members", newMembers)
        return intent
    }

    override fun onDestroyView() {
        super.onDestroyView()
        grouperInvite.unregister()
        groupKicked.unregister()
        albumRequired.unregister()
        albumPermissions.unregister()
    }
}