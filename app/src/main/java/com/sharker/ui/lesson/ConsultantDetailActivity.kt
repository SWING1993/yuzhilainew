package com.sharker.ui.lesson

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import com.common.anko.dp
import com.common.decoration.RecyclerLinearDivider
import com.sharker.adapter.ConsultantAdapter2
import com.sharker.adapter.ConsultantDetailAdapter
import com.sharker.bean.Consultant
import com.sharker.databinding.ActivityConsultantDetailBinding
import com.sharker.util.immersive

/**
 * @description:
 * @author:  79120
 * @date :   2022/4/25 9:24
 */
class ConsultantDetailActivity : AppCompatActivity() {
    private val binding by lazy { ActivityConsultantDetailBinding.inflate(layoutInflater) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        immersive(darkMode = true)
        binding.toolBar.setNavigationOnClickListener { finish() }
        val consultants = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(KEY_CONSULTANT,Consultant::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(KEY_CONSULTANT)
        }
        val headerAdapter = ConsultantAdapter2()
        val contentAdapter = ConsultantDetailAdapter()
        binding.rv.apply {
            layoutManager = LinearLayoutManager(this@ConsultantDetailActivity)
            addItemDecoration(RecyclerLinearDivider(20.dp, Color.TRANSPARENT))
            setHasFixedSize(true)
            adapter = ConcatAdapter(headerAdapter, contentAdapter)
        }
        headerAdapter.submitList(mutableListOf(consultants))
        contentAdapter.submitList(consultants?.counselorDesc)
    }

    companion object {
        const val KEY_CONSULTANT = "key_consultants"
    }
}