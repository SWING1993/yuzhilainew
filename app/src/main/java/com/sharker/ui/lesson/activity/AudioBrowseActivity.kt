package com.sharker.ui.lesson.activity

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.format.DateUtils
import android.widget.FrameLayout
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.common.anko.*
import com.sharker.R
import com.sharker.bean.other.ShareItem
import com.sharker.databinding.ActivityAudioBrowseBinding
import com.sharker.ui.common.dialog.ShareDialogFragment
import com.sharker.ui.consult.action.ConsultDetailActivity
import com.sharker.ui.lesson.AudioSpeedSelectFragment
import com.sharker.ui.lesson.AudioTimingSelectFragment
import com.sharker.ui.lesson.PlayListDialogFragment
import com.sharker.ui.live.action.LiveBrowseActivity
import com.sharker.util.immersive
import com.sharker.viewmodel.AudioBrowseViewModel
import com.sharker.viewmodel.MediaItemViewModel.Companion.Genre_Album
import com.sharker.viewmodel.MediaItemViewModel.Companion.Genre_ConsultCase
import com.sharker.viewmodel.MediaItemViewModel.Companion.Genre_Week
import com.sharker.viewmodel.MediaItemViewModel.Companion.TYPE_MIXED
import org.koin.androidx.viewmodel.ext.android.viewModel

class AudioBrowseActivity : AppCompatActivity() {
    private val binding by lazy { ActivityAudioBrowseBinding.inflate(layoutInflater) }
    private val viewModel by viewModel<AudioBrowseViewModel>()
    private var mMediaDuration: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        immersive()
        binding.toolBar.setNavigationOnClickListener { finish() }
        binding.ibList.onClick = {
            PlayListDialogFragment.newInstance().show(supportFragmentManager, "list")
        }
        binding.ibSpeed.onClick = {
            AudioSpeedSelectFragment.newInstance().show(supportFragmentManager, "speed")
        }
        binding.ibTimer.onClick = {
            AudioTimingSelectFragment.newInstance().show(supportFragmentManager, "timing")
        }
        binding.ibShare.onClick = {
            viewModel.nowPlayingMedia.value?.let {
                val dialog = ShareDialogFragment.getInstance()
                dialog.setShareItem(
                    ShareItem(
                        it.subtitle, it.title, it.shareUrl, it.albumArtUri.toString()
                    )
                )
                dialog.show(supportFragmentManager, "share")
            }
        }

        binding.ibToggleState.onClick = {
            val nowPlayingtitle = viewModel.nowPlayingMedia.value?.title
            val nowPlaying = viewModel.nowPlayingMedia.value?.id
            viewModel.togglePlay(nowPlaying,nowPlayingtitle)
        }
        binding.ibBackward.onClick = { viewModel.skipPrevious() }
        binding.ibForward.onClick = { viewModel.skipNext() }
        binding.ibFor15.onClick = { viewModel.fastForward() }
        binding.ibBack15.onClick = { viewModel.fastReward() }
        viewModel.nowPlayingMedia.observe(this) { metadata ->
            Glide.with(this).load(metadata.albumArtUri).placeholder(R.mipmap.icon_default_history)
                .error(R.mipmap.icon_default_history).transform(RoundedCorners(10.dp))
                .into(binding.cover)
            binding.tvTitle.text = metadata.title
            binding.toolBar.setTitle(metadata.subtitle)
            binding.totalTime.text = DateUtils.formatElapsedTime(metadata.duration / 1000)
            mMediaDuration = metadata.duration
            if (metadata.type == TYPE_MIXED) {
                binding.toolBar.TextView {
                    layoutParams = FrameLayout.LayoutParams(wrap_content, wrap_content).also {
                        it.gravity = gravity_right or gravity_center_vertical
                    }
                    textSize = 12F
                    setTextColor(Color.WHITE)
                    text = getString(R.string.enter_video)
                    onClick = {
                        if (metadata.dataGenre == Genre_Album) {
                            VideoCourseActivity.launch(this@AudioBrowseActivity, metadata.dataId)
                        } else if (metadata.dataGenre == Genre_ConsultCase) {
                            ConsultDetailActivity.launch(this@AudioBrowseActivity, metadata.dataId)
                        } else if (metadata.dataGenre == Genre_Week) {
                            LiveBrowseActivity.launch(this@AudioBrowseActivity, metadata.dataId)
                        }
                        finish()
                    }
                }
            }
        }
        viewModel.nowMediaButton.observe(this) { res ->
            binding.ibToggleState.setImageResource(res)
        }
        viewModel.nowMediaPosition.observe(this) { pos ->
            binding.curTime.text = DateUtils.formatElapsedTime(pos / 1000)
            binding.seekBar.progress = mMediaDuration.takeIf { it != 0L }?.let {
                pos * 1000 / it
            }?.toInt() ?: 0
        }
        // Initialize playback duration and position to zero
        binding.totalTime.text = DateUtils.formatElapsedTime(0L)
        binding.curTime.text = DateUtils.formatElapsedTime(0L)
        binding.seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, f: Boolean) = Unit

            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                val currentProgress = seekBar?.progress ?: return
                val duration = viewModel.nowPlayingMedia.value?.duration ?: return
                viewModel.seekTo(currentProgress * duration / 1000L)
            }
        })
    }

    companion object {
        fun launch(context: Context) {
            val intent = Intent(context, AudioBrowseActivity::class.java)
            context.startActivity(intent)
        }
    }
}
