package com.sharker.base

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.LayoutRes
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.android.material.tabs.TabLayout
import com.iinqu.inqu.dialog.loading.ILoadingDialog
import com.scwang.smart.refresh.layout.SmartRefreshLayout
import com.sharker.dialog.loading.AndroidLoadingDialog

abstract class BaseKFragment : Fragment() {



    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(getLayoutId(), null)
    }



    open fun lazyInit() {}
    open fun refreshViews() {}

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()

    }

    override fun onDestroyView() {
        super.onDestroyView()

    }

    override fun onResume() {
        super.onResume()

    }

    /**
     * 刷新或上啦加载结束
     */
    open fun overRefresh(refreshLayout: SmartRefreshLayout?) {
        if (refreshLayout == null) {
            return
        }
        if (refreshLayout.isLoading) {
            refreshLayout.finishLoadMore()
        }
        if (refreshLayout.isRefreshing) {
            refreshLayout.finishRefresh()
        }
    }



    @LayoutRes
    abstract fun getLayoutId(): Int

    abstract fun initView()


    private var mLoadingDialog: ILoadingDialog? = null
    fun useLoadingDialog(): Boolean = false
    fun showLoading() {
        if (mLoadingDialog == null) {
            mLoadingDialog = AndroidLoadingDialog(context)
        }
        mLoadingDialog?.let { dialog ->
            if (!dialog.isShowing()) {
                dialog.show()
                Handler().postDelayed({
                    hideLoading()
                }, 6000L)
            }
        }
    }

    fun hideLoading() {
        mLoadingDialog?.let { dialog ->
            Handler().postDelayed ({
                synchronized(this::class.java) {
                    dialog.dismiss()
                }
            }, 500L)
        }
    }
    override fun onDestroy() {
        super.onDestroy()
        mLoadingDialog?.dismiss()
        mLoadingDialog = null
    }













}