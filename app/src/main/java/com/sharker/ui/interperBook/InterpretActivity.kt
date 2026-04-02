package com.sharker.ui.interperBook

import android.content.Context
import android.content.Intent
import android.view.View
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.sharker.adapter.ImageTextAdapter
import com.sharker.base.BaseKActivity
import com.sharker.bean.interpretBook.InterperBookDetails
import com.sharker.databinding.ActivityMindMappingBinding
import com.sharker.util.immersive

class InterpretActivity : BaseKActivity() {
    private val binding by lazy { ActivityMindMappingBinding.inflate(layoutInflater) }
    private val rvAdapter by lazy { ImageTextAdapter() }
    private var interperBook: InterperBookDetails? = null

    override fun getLayoutId(): View {
        return binding.root
    }

    override fun initView() {
        immersive(darkMode = true)
        binding.toolBar.setNavigationOnClickListener { onBackPressed() }
        binding.toolBar.setTitle("解读文档")
        interperBook =
            intent.getParcelableExtra(InterperBook) as InterperBookDetails?
        binding.tvMappingLecturer.text = "${interperBook?.lecturer}讲书"
        binding.rv.layoutManager = LinearLayoutManager(this)
        binding.rv.adapter = rvAdapter
        if (interperBook?.hasPurchased == true) {
            rvAdapter.submitList(interperBook?.document)
        }else{
            rvAdapter.submitList(interperBook?.documentTrial)
        }
        if (interperBook?.hasPurchased==false){
            binding.includeBuy.llBookDetailsBuy.isVisible = true
            binding.includeBuy.tvBookDetailsTips.isVisible = true
            binding.includeBuy.tvBookDetailsBuy.isVisible =  false
        }else{
            binding.includeBuy.llBookDetailsBuy.isVisible = false
        }
    }


    companion object {
        const val InterperBook = "com.sharker.interperBook"

        @JvmStatic
        fun launch(context: Context?, interperBook: InterperBookDetails?) {
            val intent = Intent(context, InterpretActivity::class.java)
            intent.putExtra(InterperBook, interperBook)
            context?.startActivity(intent)
        }
    }
}