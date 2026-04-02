package com.sharker.ui.lesson.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.common.anko.*
import com.common.decoration.RecyclerLinearDivider
import com.sharker.R
import com.sharker.adapter.AudioListHeaderAdapter
import com.sharker.adapter.MediaItemAdapter
import com.sharker.app.PersistentStorage
import com.sharker.bean.AlbumData
import com.sharker.databinding.ActivityAudioListBinding
import com.sharker.http.HttpApi
import com.sharker.ui.main.H5Activity
import com.sharker.util.AppUtil
import com.sharker.util.ToastUtils
import com.sharker.util.darkMode
import com.sharker.util.immersive
import com.sharker.view.StatusView
import com.sharker.viewmodel.AlbumDetailViewModel
import com.sharker.viewmodel.MediaItemViewModel
import com.sharker.voice.notInPlayState
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf

class AudioListActivity : AppCompatActivity() {
    private val binding by lazy { ActivityAudioListBinding.inflate(layoutInflater) }
    private val viewModel by viewModel<MediaItemViewModel> { parametersOf(true) }
    private val userInfo by lazy { PersistentStorage.userInfo }
    private val albumViewModel by viewModel<AlbumDetailViewModel>()
    private val mStatusView: StatusView by lazy {
        StatusView(binding.root)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        immersive()
        val albumId = intent.getStringExtra(AlbumId)
        binding.ivBack.onClick = { finish() }
        binding.rv.addItemDecoration(RecyclerLinearDivider())
        binding.rv.layoutManager = LinearLayoutManager(this)
        val mHeaderAdapter = AudioListHeaderAdapter()
        val mContentAdapter = MediaItemAdapter { access, source, playing ->
            if (access) {
                if (!playing) {
                    val progress = source.coursePlayProgress * source.vodPlayInfo.duration * 1000
                    viewModel.togglePlay(source.courseId, progress.toLong())
                }
                AudioBrowseActivity.launch(this)
            } else {
                ToastUtils.show(this, getString(R.string.no_access))
            }
        }
        binding.rv.adapter = ConcatAdapter(mHeaderAdapter, mContentAdapter)
        albumViewModel.loadObserver.observe(this) { result ->
            result.doOnSuccessWithValue {
                mHeaderAdapter.submitData(it)
                Glide.with(this)
                    .load(AppUtil.unitUrl(it.albumAudioImg ?: it.albumMediaCover))
                    .placeholder(R.mipmap.icon_default_banner)
                    .error(R.mipmap.icon_default_banner)
                    .into(binding.cover)
                binding.tvTitle.text = it.albumTitle
                mContentAdapter.submit(it.accessPermission, it.courseList)
                setPayButton(it)
                binding.ivBack.setImageResource(R.mipmap.ic_back_white)
                setScrollEvent()
                mStatusView.dismiss()
                viewModel.assignPlayData(it)
            }
            result.doOnFailure { _, _ ->
                mStatusView.error {
                    onClick = { albumId?.let { getData(it) } }
                }
            }
        }
        viewModel.mediaItem.observe(this) { data ->
            val index = mContentAdapter.currentList.indexOfFirst { it.courseId == data.mediaId }
            mContentAdapter.notifyPlayingItem(index)
        }

        viewModel.mediaPlayState.observe(this) { playbackState ->
            if (playbackState.notInPlayState) {
                mContentAdapter.notifyPlayingItem(-1)
            }
        }
        albumId?.let { getData(it) }

        binding.tvCard.onClick = {
            albumViewModel.loadObserver.value?.doOnSuccessWithValue {
                H5Activity.launch(this, HttpApi.SUPER_GUIDE)
            }
        }
        binding.tvSingle.onClick = {
            albumViewModel.loadObserver.value?.doOnSuccessWithValue {
                CoursePayActivity.launch(
                    this,
                    it.albumId,
                    AppUtil.unitUrl(it.albumCover),
                    it.albumTitle,
                    it.lecturerName + "   " + it.lecturerIntro,
                    it.albumPrice,
                    it.albumMediaType
                )
            }
        }
    }

    private fun getData(albumId: String) {
        mStatusView.loading()
        binding.ivBack.src = R.mipmap.ic_back_grey
        binding.root.bringChildToFront(binding.ivBack)
        albumViewModel.getData(albumId)
    }

    private fun setPayButton(data: AlbumData) {
        val vipTip = data.createOpenEntry(resources, userInfo)
        if (vipTip.isNullOrEmpty()) {
            binding.tvCard.visibility = gone
        } else {
            binding.tvCard.visibility = visible
            binding.tvCard.text = vipTip
        }
        val buyTip = data.createBuyEntry(resources, userInfo)
        if (buyTip.isNullOrEmpty()) {
            binding.tvSingle.visibility = gone
        } else {
            binding.tvSingle.visibility = visible
            binding.tvSingle.text = buyTip
        }
    }

    /**
     * 返回按钮是否变换
     */
    private var imageSetFlag: Boolean = false

    /**
     * 是否为亮度模式
     */
    private var statusBarMode: Boolean = true
    private fun setScrollEvent() {
        binding.rv.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            private var totalDy = 0
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                totalDy += dy
                val scrollYRatio = (totalDy / 140F.dp)
                if (scrollYRatio >= 1 && binding.tvTitle.translationY != 0F) {
                    imageSetFlag = false
                    binding.ivBack.setImageResource(R.mipmap.ic_back_grey)
                    binding.tvTitle.translationY = 0F
                    if (binding.shadow.visibility == gone) {
                        binding.shadow.visibility = visible
                    }
                } else if (scrollYRatio < 1) {
                    if (binding.shadow.visibility == visible) {
                        binding.shadow.visibility = gone
                    }
                    if (!imageSetFlag) {
                        binding.ivBack.setImageResource(R.mipmap.ic_back_white)
                        imageSetFlag = true
                    }
                    binding.tvTitle.translationY = 80F.dp * (scrollYRatio - 1)
                    if (scrollYRatio == 0F) {
                        if (!statusBarMode) {
                            darkMode(false)
                            statusBarMode = true
                        }
                    } else {
                        if (statusBarMode) {
                            darkMode(true)
                            statusBarMode = false
                        }
                    }
                }
            }
        })
    }

    companion object {
        private const val AlbumId = "com.sharker.album_id"
        fun launch(context: Context?, albumId: String?) {
            val intent = Intent(context, AudioListActivity::class.java)
                .putExtra(AlbumId, albumId)
            context?.startActivity(intent)
        }
    }
}