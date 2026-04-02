package com.sharker.ui.shop.fragment

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import com.common.decoration.RecyclerLinearDivider
import com.common.property.Property.viewBinding
import com.sharker.R
import com.sharker.adapter.*
import com.sharker.databinding.FragmentBooksBinding
import com.sharker.ui.shop.activity.BookDetailActivity
import com.sharker.ui.shop.adapter.BookAdapter
import com.sharker.viewmodel.BookViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import splitties.intents.activitySpec
import splitties.intents.start

class BooksFragment : Fragment(R.layout.fragment_books) {
    private val binding by viewBinding(FragmentBooksBinding::bind)
    private val viewModel by viewModel<BookViewModel>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.swipe.setOnRefreshListener { viewModel.getBooks() }
        binding.rv.layoutManager = LinearLayoutManager(context)
        binding.rv.addItemDecoration(RecyclerLinearDivider())
        val rvAdapter = BookAdapter {
            start(BookDetailActivity) { _, extrasSpec -> extrasSpec.bookExtra = it }
        }
        val stateAdapter = StatusAdapter {
            if (it == STATE_ERROR) {
                viewModel.getBooks()
            }
        }
        binding.rv.adapter = ConcatAdapter(rvAdapter, stateAdapter)
        stateAdapter.submit(STATE_LOADING)
        viewModel.getBooks()
        viewModel.booksObserver.observe(viewLifecycleOwner) { result ->
            binding.swipe.finishRefresh()
            result.doOnSuccessWithValue {
                rvAdapter.submitList(it.bookList)
                if (it.bookList.isEmpty()) {
                    stateAdapter.submit(STATE_EMPTY)
                } else {
                    stateAdapter.submit(STATE_NORMAL)
                }
            }
            result.doOnFailure { _, _ ->
                stateAdapter.submit(STATE_ERROR)
            }
        }
    }
}