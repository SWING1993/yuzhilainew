package com.sharker.ui.interperBook

import android.content.Context
import android.content.Intent
import android.view.View
import androidx.core.view.isVisible
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import com.sharker.adapter.STATE_EMPTY
import com.sharker.adapter.STATE_LOADING
import com.sharker.adapter.STATE_NORMAL
import com.sharker.adapter.StatusAdapter
import com.sharker.base.BaseKActivity
import com.sharker.bean.interpretBook.InterperBookDetails

import com.sharker.databinding.ActivityMindMappingBinding
import com.sharker.ui.interperBook.Adapter.MindMappingAdapter
import com.sharker.util.immersive

class MindMappingActivity: BaseKActivity() {
    private val binding by lazy { ActivityMindMappingBinding.inflate(layoutInflater) }
    private val rvAdapter by lazy { MindMappingAdapter() }
    private var interperBook: InterperBookDetails? = null
    override fun getLayoutId(): View {
        return  binding.root
    }

    override fun initView() {
        immersive(darkMode = true)

        binding.toolBar.setNavigationOnClickListener { onBackPressed() }
       interperBook = intent.getParcelableExtra(interperBookDetails) as InterperBookDetails?

        binding.tvMappingLecturer.text = "${interperBook?.lecturer}讲书"
        binding.rv.layoutManager = LinearLayoutManager(this)
        binding.rv.adapter = rvAdapter
        val stateAdapter = StatusAdapter {

        }
        binding.rv.adapter  = ConcatAdapter(rvAdapter, stateAdapter)
        rvAdapter.submitList(interperBook?.mindMap)
        if (interperBook?.mindMap?.size == 0) {
            binding.includeBuy.llBookDetailsBuy.isVisible = false
            stateAdapter.submit(STATE_EMPTY)
        } else {
            stateAdapter.submit(STATE_NORMAL)
        }
        interperBook?.hasPurchased?.let { rvAdapter.isHasPurchased(it) }
        if (interperBook?.hasPurchased==false&&interperBook?.mindMap?.size?:0>0){
            binding.includeBuy.llBookDetailsBuy.isVisible = true
            binding.includeBuy.tvBookDetailsTips.isVisible = true
            binding.includeBuy.tvBookDetailsBuy.isVisible =  false
        }else{
            binding.includeBuy.llBookDetailsBuy.isVisible = false
        }

    }
    companion object {
        const val interperBookDetails = "com.sharker.interperBookDetails"
        @JvmStatic
        fun launch(context: Context?, interperBook: InterperBookDetails?) {
            val intent = Intent(context, MindMappingActivity::class.java)
            intent.putExtra(interperBookDetails, interperBook)
            context?.startActivity(intent)
        }
    }
}