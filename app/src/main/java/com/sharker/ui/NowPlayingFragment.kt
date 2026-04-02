package com.sharker.ui

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.common.anko.onClick
import com.common.property.Property.viewBinding
import com.sharker.R
import com.sharker.databinding.FragmentNowPlayingBinding
import com.sharker.ui.lesson.activity.AudioBrowseActivity
import com.sharker.viewmodel.MediaItemViewModel
import com.sharker.voice.isPlaying
import org.koin.androidx.viewmodel.ext.android.sharedViewModel

class NowPlayingFragment : Fragment(R.layout.fragment_now_playing) {
    private val binding by viewBinding(FragmentNowPlayingBinding::bind)
    private val nowPlayingViewModel by sharedViewModel<MediaItemViewModel>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Attach observers to the LiveData coming from this ViewModel
        nowPlayingViewModel.mediaItem.observe(viewLifecycleOwner) { item ->
            Glide.with(view)
                .load(item.albumCover)
                .error(R.mipmap.icon_default_album)
                .into(binding.cover)
            binding.title.text = item.playTitle
            binding.author.text = item.playLecturer
        }
        nowPlayingViewModel.mediaPlayState.observe(viewLifecycleOwner) { playbackState ->
            if (playbackState.isPlaying) {
                binding.ibPlayPause.setImageResource(R.drawable.ic_now_play)
            } else {
                binding.ibPlayPause.setImageResource(R.drawable.ic_now_pause)
            }
        }
        binding.ibClose.onClick = {
            nowPlayingViewModel.stop()
        }
        binding.ibPlayPause.onClick = {
            val currentId = nowPlayingViewModel.mediaItem.value?.mediaId
            nowPlayingViewModel.togglePlay(currentId)
        }

        binding.ibExpand.onClick = {
            AudioBrowseActivity.launch(requireContext())
            requireActivity().overridePendingTransition(R.anim.dialog_push_in_bottom, R.anim.dialog_push_out_bottom)
        }
    }

    companion object {
        const val TAG = "com.sharker.audio_tag"
    }
}