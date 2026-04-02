package com.sharker.ui.shop.activity

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.recyclerview.widget.ConcatAdapter
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.common.anko.corner
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.sharker.R
import com.sharker.adapter.BookDetailHeader
import com.sharker.bean.book.Book
import com.sharker.ui.shop.adapter.BookDetailAdapter
import com.sharker.util.AmountUtils
import com.sharker.util.AppUtil
import com.sharker.util.immersive
import com.sharker.view.TitleBar
import com.sharker.viewmodel.ShoppingCartViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import splitties.bundle.BundleSpec
import splitties.bundle.bundle
import splitties.bundle.withExtras
import splitties.dimensions.dp
import splitties.experimental.InternalSplittiesApi
import splitties.intents.ActivityIntentSpec
import splitties.intents.activitySpec
import splitties.intents.activityWithoutExtrasSpec
import splitties.intents.intent
import splitties.resources.color
import splitties.resources.drawable
import splitties.resources.str
import splitties.snackbar.action
import splitties.snackbar.longSnack
import splitties.toast.UnreliableToastApi
import splitties.toast.toast
import splitties.views.*
import splitties.views.dsl.constraintlayout.*
import splitties.views.dsl.core.*
import splitties.views.dsl.recyclerview.recyclerView
import splitties.views.recyclerview.verticalLayoutManager

class BookDetailActivity : AppCompatActivity() {
    private val viewModel by viewModel<ShoppingCartViewModel>()
    private val ui by lazy { BookDetailUI(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        immersive(darkMode = true)
        setContentView(ui)

        withExtras(ExtrasSpec) { ui.updateExtraValue(this.bookExtra) }
        viewModel.totalCount.observe(this) { count -> ui.updateCartValue(count) }
        viewModel.getData()
    }

    @OptIn(UnreliableToastApi::class)
    private fun popupConfirmWindow(book: Book, onlyAdd: Boolean) {
        if (book.bookStatus == Book.BOOK_SHOW_ONLY) {
            toast(book.bannedReason ?: "暂无库存！")
        } else if (book.bookStatus == Book.BOOK_NORMAL) {
            val dialog = BottomSheetDialog(this)
            dialog.setContentView(R.layout.layout_choose_order)
            dialog.findViewById<ImageView>(R.id.cover)?.let {
                Glide.with(this)
                    .load(AppUtil.unitUrl(book.bookImageList))
                    .placeholder(R.drawable.placeholder_image)
                    .error(R.drawable.placeholder_image)
                    .transform(RoundedCorners(dp(4)))
                    .into(it)
            }

            dialog.findViewById<TextView>(R.id.title)?.text = book.bookTitle
            dialog.findViewById<TextView>(R.id.price)?.text =
                String.format(str(R.string.price), AmountUtils.changeF2Y(book.bookPrice))
            dialog.findViewById<TextView>(R.id.subtitle)?.text = book.bookSubtitle

            val tv = dialog.findViewById<TextView>(R.id.tv_num)
            dialog.findViewById<TextView>(R.id.sure)?.onClick {
                if (onlyAdd) {
                    val cart = book.copy(quantity = tv?.text.toString().trim().toInt(), checked = true)
                    viewModel.save(cart)
                    ui.coordinate.longSnack("添加成功，可从“我的->购物车”查看")
                        .also { it.view.corner = dp(8F) }
                        .action("进入", color(R.color.main_color)) { toCartDetailPage() }
                } else {
                    val cart = book.copy(quantity = tv?.text.toString().trim().toInt())
                    OrderConfirmActivity.launch(this, mutableListOf(cart))
                }
                dialog.dismiss()
            }
            dialog.findViewById<ImageButton>(R.id.add_bt)?.onClick {
                tv?.let { fluctuate(it, 1) }
            }
            dialog.findViewById<ImageButton>(R.id.sub_bt)?.onClick {
                tv?.let { fluctuate(it, -1) }
            }
            if (!dialog.isShowing) {
                dialog.show()
            }
        }
    }

    private fun toCartDetailPage() {
        startActivity(activityWithoutExtrasSpec<ShoppingCartActivity>().intent())
    }

    @OptIn(UnreliableToastApi::class)
    private fun fluctuate(tv: TextView, count: Int) {
        val numString = tv.text.toString().trim()
        val num = numString.toInt()
        //获取增量条件
        val condition = (count > 0 && num < 100) || (count < 0 && num > 1)
        //设置增量拒绝提示
        val tip = when {
            count > 0 -> str(R.string.add_tip)
            else -> str(R.string.sub_tip)
        }
        //更新显示
        if (condition) {
            tv.text = num.inc().toString()
        } else toast(tip)
    }

    companion object : ActivityIntentSpec<BookDetailActivity, ExtrasSpec> by activitySpec(ExtrasSpec)

    object ExtrasSpec : BundleSpec() {
        var bookExtra: Book by bundle()
    }

    inner class BookDetailUI(override val ctx: Context) : Ui {
        private val header by lazy { BookDetailHeader().also { it.bannerLoop(this@BookDetailActivity) } }
        override val root: View
            get() = constraintLayout {

                addView(toolbar, lParams(height = wrapContent) {
                    topOfParent()
                    startOfParent()
                    endOfParent()
                })

                addView(tvCart, lParams(height = dp(45)) {
                    startOfParent()
                    bottomOfParent()
                    before(tvBuy)
                })

                addView(tvBuy, lParams(height = dp(45)) {
                    endOfParent()
                    bottomOfParent()
                    after(tvCart)
                })

                addView(rvContent, lParams {
                    startOfParent()
                    endOfParent()
                    below(toolbar)
                    above(tvCart)
                })

                addView(coordinate, lParams(wrapContent, wrapContent) {
                    startOfParent()
                    endOfParent()
                    bottomOfParent(dp(50))
                })
            }

        private val tvCartNum = textView {
            textColorResource = R.color.color909090
            textSize = 14F
            setCompoundDrawables(start = R.drawable.ic_shopping_cart)
            onClick { this@BookDetailActivity.toCartDetailPage() }
        }

        @OptIn(InternalSplittiesApi::class)
        private val toolbar = view<TitleBar> {
            setNavigationIcon(drawable(R.drawable.ic_back))
            setTitle(str(R.string.book_detail))
            setNavigationOnClickListener { this@BookDetailActivity.finish() }

            addView(tvCartNum, lParams(gravity = gravityEndCenter))
        }

        private val tvCart = textView {
            generateViewId()
            textResource = R.string.add_to_cart
            textColorResource = android.R.color.white
            textSize = 18F
            gravity = gravityCenter
            backgroundColor = color(R.color.colorF9DA47)
        }

        private val tvBuy = textView {
            generateViewId()
            textResource = R.string.right_buy
            textColorResource = android.R.color.white
            textSize = 18F
            gravity = gravityCenter
            backgroundColor = color(R.color.colorF66C5E)
        }

        private val rvContent = recyclerView {
            layoutManager = verticalLayoutManager()
            isVerticalScrollBarEnabled = false
        }

        @OptIn(InternalSplittiesApi::class)
        val coordinate = view<CoordinatorLayout>()

        fun updateExtraValue(bookData: Book) {
            rvContent.adapter = ConcatAdapter(
                header,
                BookDetailAdapter(bookData.bookImageDesc)
            )
            header.updateData(bookData)
            tvBuy.onClick { this@BookDetailActivity.popupConfirmWindow(bookData, false) }
            tvCart.onClick { this@BookDetailActivity.popupConfirmWindow(bookData, true) }
        }

        fun updateCartValue(num: Int) {
            tvCartNum.text = String.format("（%d）", num)
        }
    }
}