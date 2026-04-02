package com.sharker.ui.interperBook.fragment

import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.common.anko.dp
import com.common.property.Property.viewBinding
import com.sharker.R
import com.sharker.adapter.ImageTextAdapter
import com.sharker.base.BaseKFragment

import com.sharker.bean.interpretBook.InterperBookDetails
import com.sharker.databinding.FragmentLearnMaterialBinding
import com.sharker.ui.interperBook.InterpretActivity
import com.sharker.ui.interperBook.MindMappingActivity
import com.sharker.ui.interperBook.viewmodel.InterperBookModel
import com.sharker.util.AppUtil
import org.koin.androidx.viewmodel.ext.android.sharedViewModel

class LearnMaterialFragment : BaseKFragment() {
    private var interperBook: InterperBookDetails? = null
    private val binding by viewBinding(FragmentLearnMaterialBinding::bind)
    private val rvAdapter by lazy { ImageTextAdapter() }
    private val viewModel by sharedViewModel<InterperBookModel>()
    override fun getLayoutId(): Int {
        return R.layout.fragment_learn_material
    }

    override fun initView() {
        viewModel.interpretBookObserver.observe(this) { data ->
            interperBook = data?.result
            context?.let {
                Glide.with(it).load(AppUtil.unitUrl(interperBook?.cover))
                    .transform(RoundedCorners(3.dp)).placeholder(R.mipmap.icon_default_short)
                    .error(R.mipmap.icon_default_short).into(binding.imgItemBook)
                binding.tvLecturerType.text = interperBook?.lecturer ?: ""
                binding.tvItemHomeBookTitle.text = interperBook?.title ?: ""
                binding.tvItemHomeBookSubtitle.text = "主讲人: ${interperBook?.lecturer ?: ""}"
                binding.rv.layoutManager = LinearLayoutManager(context)
                binding.rv.adapter = rvAdapter
                rvAdapter.submitList(interperBook?.introduction)

                binding.flMindMapping?.setOnClickListener {
                    interperBook?.let {
                        MindMappingActivity.launch(context, interperBook)
                    }
                }
                binding.flInterpret?.setOnClickListener {
                    InterpretActivity.launch(context, interperBook)
                }
            }
        }
    }
}