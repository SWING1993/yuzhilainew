package com.sharker.adapter

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.View
import android.view.ViewGroup
import androidx.core.text.buildSpannedString
import androidx.core.text.scale
import androidx.lifecycle.LifecycleOwner
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.common.anko.*
import com.sharker.R
import com.sharker.bean.book.Book
import com.sharker.util.AppUtil
import com.sharker.util.NumberUtils.changeF2Y
import com.youth.banner.Banner
import com.youth.banner.adapter.BannerAdapter
import com.youth.banner.holder.BannerImageHolder
import com.youth.banner.indicator.RectangleIndicator
import splitties.dimensions.dp
import splitties.experimental.InternalSplittiesApi
import splitties.resources.str
import splitties.systemservices.layoutInflater
import splitties.views.backgroundColor
import splitties.views.dsl.constraintlayout.*
import splitties.views.dsl.core.*
import splitties.views.generateViewId
import splitties.views.textAppearance
import splitties.views.textColorResource

/**
 * @description:
 * @author:  79120
 * @date :   2022/10/17 14:40
 */
class BookDetailHeader : RecyclerView.Adapter<BookDetailHeader.Vh>() {
    private var mBook: Book? = null
    private var mLifecycleOwner: LifecycleOwner? = null

    fun updateData(data: Book) {
        mBook = data
        notifyItemChanged(0)
    }

    fun bannerLoop(lifecycleOwner: LifecycleOwner) {
        mLifecycleOwner = lifecycleOwner
    }

    inner class Vh(val ui: HeaderBookDetailUI) : RecyclerView.ViewHolder(ui.root)

    inner class HeaderBookDetailUI(override val ctx: Context) : Ui {
        @OptIn(InternalSplittiesApi::class)
        private val vBanner = view<Banner<String, BannerAdapter<String, BannerImageHolder>>> {
            generateViewId()
            setAdapter(object : BannerAdapter<String, BannerImageHolder>(emptyList()) {
                override fun onCreateHolder(parent: ViewGroup, viewType: Int): BannerImageHolder {
                    return BannerImageHolder(parent.imageView {
                        layoutParams = ViewGroup.LayoutParams(matchParent, matchParent)
                        contentDescription = null
                        adjustViewBounds = true
                        scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
                    })
                }

                override fun onBindView(holder: BannerImageHolder, data: String?, position: Int, size: Int) {
                    Glide.with(ctx)
                        .load(AppUtil.unitUrl(data))
                        .placeholder(R.mipmap.icon_default_banner)
                        .error(R.mipmap.icon_default_banner)
                        .into(holder.imageView)
                }
            })
            indicator = RectangleIndicator(ctx)
        }

        private val tvPrice = textView {
            generateViewId()
            textColorResource = R.color.main_color
            textSize = 20F
        }

        private val tvTitle = textView {
            generateViewId()
            textSize = 18F
            textAppearance = Typeface.BOLD
            textColorResource = R.color.mine_shaft
        }

        private val tvSubtitle = textView {
            generateViewId()
            textSize = 13F
            textColorResource = R.color.mine_shaft
        }

        private val tvSale = textView {
            generateViewId()
            textSize = 11F
            textColorResource = R.color.color666666
        }

        fun updateUI(data: Book) {
            vBanner.setDatas(data.bookImageCover)
            tvPrice.text = buildSpannedString {
                scale(0.75F) { append("￥ ") }
                append(changeF2Y(data.bookPrice.toLong()))
            }
            tvTitle.text = data.bookTitle
            tvSubtitle.text = data.bookSubtitle
            tvSale.text = String.format(ctx.str(R.string.sale_num), data.bookSales)
        }

        fun loopObserveOnLifecycle(lifecycleOwner: LifecycleOwner) {
            vBanner.addBannerLifecycleObserver(lifecycleOwner)
        }

        override val root: View
            get() = constraintLayout {
                layoutParams = ViewGroup.LayoutParams(matchParent, dp(300))
                backgroundColor = Color.WHITE

                addView(vBanner, lParams(height = dp(180)) {
                    startOfParent()
                    topOfParent()
                    endOfParent()
                })

                addView(tvPrice, lParams(wrapContent, wrapContent) {
                    startOfParent(dp(12))
                    below(vBanner, dp(15))
                })

                addView(tvTitle, lParams(wrapContent, wrapContent) {
                    startToStartOf(tvPrice)
                    below(tvPrice, dp(10))
                })

                addView(tvSubtitle, lParams(wrapContent, wrapContent) {
                    startToStartOf(tvPrice)
                    below(tvTitle, dp(10))
                })

                addView(tvSale, lParams(wrapContent, wrapContent) {
                    endOfParent(dp(12))
                    below(tvPrice)
                })

                addView(textView {
                    textSize = 11F
                    textColorResource = R.color.color666666
                    text = str(R.string.express_desc)
                }, lParams(wrapContent, wrapContent) {
                    bottomToBottomOf(tvSubtitle)
                    endToEndOf(tvSale)
                })
            }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        val ui = HeaderBookDetailUI(parent.context)
        mLifecycleOwner?.let { ui.loopObserveOnLifecycle(it) }
        return Vh(ui)
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        mBook?.let { holder.ui.updateUI(it) }
    }

    override fun getItemCount(): Int = 1
}