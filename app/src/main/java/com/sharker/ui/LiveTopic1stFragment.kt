package com.sharker.ui

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.sharker.adapter.ImageTextAdapter
import com.sharker.viewmodel.LiveTopicViewModel
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import splitties.dimensions.dp
import splitties.views.backgroundColor
import splitties.views.bottomPadding
import splitties.views.dsl.core.add
import splitties.views.dsl.core.frameLayout
import splitties.views.dsl.core.lParams
import splitties.views.dsl.core.matchParent
import splitties.views.dsl.recyclerview.recyclerView
import splitties.views.horizontalPadding
import splitties.views.recyclerview.verticalLayoutManager
import splitties.views.verticalPadding

/**
 * @description:
 * @author:  79120
 * @date :   2023/2/8 17:58
 */
class LiveTopic1stFragment : Fragment() {
    private val viewModel by sharedViewModel<LiveTopicViewModel>()
    private val rvAdapter by lazy { ImageTextAdapter() }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.context.frameLayout {
            backgroundColor = Color.WHITE
            add(recyclerView {
                layoutManager = verticalLayoutManager()
                adapter = rvAdapter
                bottomPadding = dp(30)
                horizontalPadding = dp(12)
                verticalPadding = dp(10)
                clipToPadding = false
            }, lParams(matchParent, matchParent))
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        viewModel.liveTopicObserver.observe(viewLifecycleOwner) { data ->
            rvAdapter.submitList(data.introduce)
        }
    }
}