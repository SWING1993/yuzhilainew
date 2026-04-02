package com.sharker.ui.lesson.fragment

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.common.property.Property.viewBinding
import com.sharker.R
import com.sharker.adapter.ImageTextAdapter
import com.sharker.databinding.FragmentIntroduceBinding
import com.sharker.viewmodel.AlbumDetailViewModel
import org.koin.androidx.viewmodel.ext.android.sharedViewModel

class IntroduceFragment : Fragment(R.layout.fragment_introduce) {
    private val binding by viewBinding(FragmentIntroduceBinding::bind)
    private val viewModel by sharedViewModel<AlbumDetailViewModel>()
    private val rvAdapter by lazy { ImageTextAdapter() }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rv.layoutManager = LinearLayoutManager(context)
        binding.rv.adapter = rvAdapter
        viewModel.loadObserver.observe(viewLifecycleOwner) {
            it.doOnSuccessWithValue { album ->
                binding.tv.text = String.format("%s:%s", album.lecturerName, album.albumTitle)
                rvAdapter.submitList(album.albumDesc)
            }
        }
    }

}