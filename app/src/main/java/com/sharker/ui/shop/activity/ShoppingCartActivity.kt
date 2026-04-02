package com.sharker.ui.shop.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import com.common.decoration.RecyclerLinearDivider
import com.sharker.R
import com.sharker.adapter.STATE_EMPTY
import com.sharker.adapter.STATE_NORMAL
import com.sharker.adapter.StatusAdapter
import com.sharker.databinding.ActivityShoppingCartBinding
import com.sharker.ui.shop.adapter.ShoppingCartAdapter
import com.sharker.util.ContextExt.color
import com.sharker.util.NumberUtils
import com.sharker.util.immersive
import com.sharker.viewmodel.ShoppingCartViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import splitties.intents.start
import splitties.views.onClick
import splitties.views.recyclerview.verticalLayoutManager

class ShoppingCartActivity : AppCompatActivity() {
    private val binding by lazy { ActivityShoppingCartBinding.inflate(layoutInflater) }
    private val viewModel by viewModel<ShoppingCartViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        immersive(darkMode = true)
        binding.toolBar.setNavigationOnClickListener { finish() }
        binding.swipe.setOnRefreshListener { viewModel.getData() }
        val contentAdapter = ShoppingCartAdapter()
        val stateAdapter = StatusAdapter {}
        binding.rv.layoutManager = verticalLayoutManager()
        binding.rv.addItemDecoration(RecyclerLinearDivider())
        binding.rv.adapter = ConcatAdapter(contentAdapter, stateAdapter)
        binding.submit.onClick {
            val checkedData = contentAdapter.currentList.filter { it.checked }
            OrderConfirmActivity.launch(this, checkedData)
        }
        viewModel.totalCount.observe(this) {
            if (it == 0) {
                binding.submit.setBackgroundColor(color(R.color.color99ff654f))
                binding.submit.isEnabled = false
            } else {
                binding.submit.setBackgroundColor(color(R.color.main_color))
                binding.submit.isEnabled = true
            }
            binding.submit.text = String.format(getString(R.string.settle), it)
//            binding.cb.text = if (it == contentAdapter.itemCount) {
//                "取消全选"
//            } else {
//                "全选"
//            }
        }
        viewModel.totalPrice.observe(this) {
            binding.price.text = NumberUtils.format(this, it.toLong())
        }
        viewModel.books.observe(this) { result ->
            if (binding.swipe.isRefreshing) binding.swipe.finishRefresh()
            contentAdapter.submitList(result)
            if (result.isEmpty()) {
                stateAdapter.submit(STATE_EMPTY)
            } else {
                stateAdapter.submit(STATE_NORMAL)
            }
        }
        contentAdapter.setItemClickEvent { start(BookDetailActivity) { _, extras -> extras.bookExtra = it } }
        contentAdapter.setCheckUpdateEvent { price, add ->
            val lastPrice = viewModel.totalPrice.value ?: 0
            viewModel.totalPrice.value = (lastPrice + add * price)
            val lastCount = viewModel.totalCount.value ?: 0
            viewModel.totalCount.value = (lastCount + add)
        }
        contentAdapter.setItemUpdateEvent { viewModel.update(it) }
        contentAdapter.setItemDeleteEvent {
            viewModel.delete(it)
            viewModel.getData()
        }
        viewModel.getData()
    }
}