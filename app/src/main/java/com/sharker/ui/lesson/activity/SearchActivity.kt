package com.sharker.ui.lesson.activity

import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.Rect
import android.os.Bundle
import android.view.MotionEvent
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.common.anko.*
import com.common.decoration.RecyclerLinearDivider
import com.google.android.flexbox.FlexWrap
import com.google.android.flexbox.FlexboxLayoutManager
import com.sharker.R
import com.sharker.adapter.*
import com.sharker.databinding.ActivitySearchBinding
import com.sharker.util.CheckLoginUtils
import com.sharker.util.ContextExt.color
import com.sharker.util.ContextExt.hideSoftInput
import com.sharker.util.RecyclerViewHelper.bind
import com.sharker.util.immersive
import com.sharker.viewmodel.SearchViewModel
import net.lucode.hackware.magicindicator.buildins.commonnavigator.CommonNavigator
import org.koin.androidx.viewmodel.ext.android.viewModel


class SearchActivity : AppCompatActivity() {
    private val binding by lazy { ActivitySearchBinding.inflate(layoutInflater) }
    private val viewModel by viewModel<SearchViewModel>()
    private val stateAdapter by lazy {
        StatusAdapter {
            if (it == STATE_ERROR || it == STATE_EMPTY) {
                val tag = binding.tvSearch.text.toString().trim()
                viewModel.search(tag)
                viewModel.saveRecord(tag)
            }
        }
    }
    private val albumAdapter by lazy {
        AlbumAdapter {
            if (CheckLoginUtils.isLogout(this)) return@AlbumAdapter
            if (it.albumMediaType == 0) {
                VideoCourseActivity.launch(this, it.albumId)
            } else {
                AudioListActivity.launch(this, it.albumId)
            }
            viewModel.saveRecord(binding.tvSearch.text.toString().trim())
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        immersive(darkMode = true)
        viewModel.getSearchHot()
        binding.tvSearch.background = shape {
            setStroke(1.dp, color(R.color.color909090))
            corner_radius = 15.dp
        }

        binding.tvBack.onClick = { finish() }

        val navigatorAdapter = TabAdapter {
            binding.hot.smoothScrollToPosition(it)
            binding.indicator.onPageSelected(it)
        }

        binding.indicator.navigator = CommonNavigator(this).also {
            it.adapter = navigatorAdapter
        }

        binding.hot.layoutManager = LinearLayoutManager(this).also {
            it.orientation = RecyclerView.HORIZONTAL
        }
        PagerSnapHelper().attachToRecyclerView(binding.hot)
        val hotKeyAdapter = SearchHotAdapter {
            binding.tvSearch.setText(it)
            search(it)
            viewModel.saveRecord(it)
        }
        binding.hot.adapter = hotKeyAdapter
        binding.indicator.bind(binding.hot)
        viewModel.hotObserver.observe(this) { result ->
            result.doOnSuccessWithValue { data ->
                navigatorAdapter.tabTitles = data.map { it.type }
                navigatorAdapter.notifyDataSetChanged()
                hotKeyAdapter.data = data.map { it.keywords }
                hotKeyAdapter.notifyItemRangeInserted(0, data.size)
            }
        }
        binding.tvRecord.setOnTouchListener { v, event ->
            return@setOnTouchListener if (event.action != MotionEvent.ACTION_DOWN) {
                false
            } else {
                if (event.x > (v.width - v.paddingStart - 36.dp)) {
                    viewModel.clearRecord()
                    true
                } else false
            }
        }

        val flexboxLayoutManager = FlexboxLayoutManager(this)
        flexboxLayoutManager.flexWrap = FlexWrap.WRAP
        binding.record.layoutManager = flexboxLayoutManager
        val recordAdapter = SearchRecordAdapter({
            binding.tvSearch.setText(it)
            search(it)
            viewModel.saveRecord(it)
        }) {
            // viewModel.removeRecord(KeywordRecord(it))
        }
        binding.record.adapter = recordAdapter

        binding.rvResult.layoutManager = LinearLayoutManager(this)
        binding.rvResult.adapter = ConcatAdapter(albumAdapter, stateAdapter)
        binding.rvResult.addItemDecoration(RecyclerLinearDivider(15.dp, Color.TRANSPARENT))
        viewModel.historyObserver.observe(this) { value ->
            recordAdapter.submitList(value.map { it.keyword })
        }
        viewModel.loadObserver.observe(this) { result ->
            result.doOnSuccess { _, list ->
                albumAdapter.submitList(list)
                if (list.isNullOrEmpty()) {
                    stateAdapter.submit(STATE_EMPTY)
                } else {
                    stateAdapter.submit(STATE_NORMAL)
                }
            }
            result.doOnFailure { _, _ ->
                albumAdapter.submitList(emptyList())
                stateAdapter.submit(STATE_ERROR)
            }
        }
        viewModel.getRecord()
        binding.tvSearch.apply {
            imeOptions = EditorInfo.IME_ACTION_SEARCH
            setSingleLine()
            setOnEditorActionListener { _, actionId, _ ->
                when (actionId) {
                    EditorInfo.IME_ACTION_SEARCH -> {
                        hideSoftInput(currentFocus)
                        val keyword = this.text.toString().trim()
                        search(keyword)
                        viewModel.saveRecord(keyword)
                    }
                }
                return@setOnEditorActionListener false
            }
            setOnTouchListener { _, event ->
                if (event.action == MotionEvent.ACTION_DOWN && isClearEditEvent(this, event)) {
                    text = null
                }
                return@setOnTouchListener super.onTouchEvent(event)
            }

            onTextChange = textWatcher {
                afterTextChanged = {
                    search(binding.tvSearch.text.toString().trim())
                }
            }
        }
    }

    private fun search(input: String) {
        if (input.isNotEmpty()) {
            binding.rvResult.visibility = visible
            binding.tvSearch.drawable_end = R.mipmap.icon_edit_delete
            viewModel.search(input)
        } else {
            binding.tvSearch.drawable_end = 0
            binding.rvResult.visibility = gone
            albumAdapter.submitList(emptyList())
            stateAdapter.submit(STATE_LOADING)
            viewModel.getRecord()
        }
    }

    private fun isClearEditEvent(target: TextView, event: MotionEvent): Boolean {
        val mEndDrawable = target.compoundDrawables.getOrNull(2) ?: return false
        val drawableHeight = mEndDrawable.intrinsicHeight
        val drawableWidth = mEndDrawable.intrinsicWidth
        val topOfDrawable = target.compoundPaddingTop
        val bottomOfDrawable = target.height - target.compoundPaddingBottom
        val drawableCenterY = 0.5 * (bottomOfDrawable - topOfDrawable) + topOfDrawable
        val bounds = Rect(
            target.width - target.paddingRight - drawableWidth,
            (drawableCenterY - 0.5 * drawableHeight).toInt(),
            target.width - target.paddingRight,
            (drawableCenterY + 0.5 * drawableHeight).toInt()
        )
        return bounds.contains(event.x.toInt(), event.y.toInt())
    }

    override fun onPause() {
        super.onPause()
        hideSoftInput(currentFocus)
    }
}