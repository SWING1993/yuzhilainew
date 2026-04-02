package com.sharker.ui.lesson.fragment

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.common.anko.onClick
import com.common.property.Property.viewBinding
import com.sharker.R
import com.sharker.databinding.FragmentTestBinding
import com.sharker.ui.lesson.activity.CourseTestActivity
import com.sharker.util.AppUtil
import com.sharker.util.ToastUtils
import com.sharker.viewmodel.AlbumDetailViewModel
import org.koin.androidx.viewmodel.ext.android.sharedViewModel

class TestFragment : Fragment(R.layout.fragment_test) {
    private val binding by viewBinding(FragmentTestBinding::bind)
    private val viewModel by sharedViewModel<AlbumDetailViewModel>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.loadObserver.observe(viewLifecycleOwner) {
            it.doOnSuccessWithValue { album ->
                binding.content.text = album.albumExerciseDesc?.text
                Glide.with(this)
                    .load(AppUtil.unitUrl(album.albumExerciseDesc?.imgUrl))
                    .into(binding.cover)
            }
        }
        binding.bnTest.onClick = {
            viewModel.loadObserver.value?.doOnSuccessWithValue {
                if (!it.accessPermission) {
                    ToastUtils.show(context, getString(R.string.please_pay_learn))
                } else {
                    CourseTestActivity.launch(
                        context,
                        it.albumId,
                        it.albumTitle,
                        it.exerciseList
                    )
                }
            }
        }
    }

}