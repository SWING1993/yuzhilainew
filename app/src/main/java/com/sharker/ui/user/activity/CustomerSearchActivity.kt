package com.sharker.ui.user.activity

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.common.anko.*
import com.common.view.CardFrameLayout
import com.sharker.R
import com.sharker.bean.CustomerSearch
import com.sharker.http.ApiRepository
import com.sharker.util.AppUtil
import com.sharker.util.ContextExt.color
import com.sharker.util.ContextExt.drawable
import com.sharker.util.immersive
import com.sharker.view.TitleBar
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class CustomerSearchActivity : AppCompatActivity() {
    private lateinit var tv: TextView
    private val repository by inject<ApiRepository>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        immersive(darkMode = true)
        setContentView(LinearLayout {
            layoutParams = ViewGroup.LayoutParams(match_parent, match_parent)
            orientation = vertical

            addView(TitleBar(context).apply {
                layoutParams = ViewGroup.LayoutParams(match_parent, wrap_content)
                setTitle("顾客查询")
                setNavigationIcon(drawable(R.mipmap.ic_back_grey))
                setNavigationOnClickListener { finish() }
            })

            addView(CardFrameLayout(context).apply {
                layoutParams = ViewGroup.LayoutParams(match_parent, wrap_content)
                setRadius(10.dp)
                setShadowAlpha(0.5F)
                setShadowElevation(10.dp)
                background = ColorDrawable(Color.WHITE)
                margin_horizontal = 20
                margin_top = 20

                EditText {
                    layoutParams = ViewGroup.LayoutParams(match_parent, 45.dp)
                    padding_horizontal = 8.dp
                    gravity = gravity_center_vertical
                    hint = "请输入手机号码查询"
                    textSize = 15F
                    text_color_res = R.color.mine_shaft
                    setHintTextColor(color(R.color.color909090))
                    inputType = input_type_number
                    maxLines = 1
                    isSingleLine = true
                    background = null
                    val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                    onTextChange = TextWatcher {
                        val text = this.text.toString().trim()
                        if (text.isNotEmpty() && AppUtil.isPhone(text)) {
                            search(text)
                            imm?.hideSoftInputFromWindow(this.windowToken, 0)
                        } else {
                            tv.text = ""
                        }
                    }
                }
            })

            tv = TextView {
                layoutParams = ViewGroup.LayoutParams(match_parent, match_parent)
                padding_bottom = 20
                gravity = gravity_center
                textSize = 15F
            }
        })
    }

    private fun search(text: String) {
        lifecycleScope.launch(CoroutineExceptionHandler { _, e ->
            onFailure(e.message)
        }) {
            val data = repository.getCustomerInfo(text)
            data.doOnSuccessWithValue { onSuccess(it) }
            data.doOnFailure { _, s -> onFailure(s) }
        }
    }

    private fun onSuccess(value: CustomerSearch) {
        tv.text = if (value.clientExist) "查询到该客户已成为我们的意向客户，不可开发"
        else "未查询到该客户的意向信息，可开发"
        tv.textColor = if (value.clientExist) "#FD0202" else "#0574FE"
    }

    private fun onFailure(s: String?) {
//        tv.text = "数据获取失败，请检查网络后重试"
        tv.text = s
        tv.text_color_res = R.color.color666666
    }
}