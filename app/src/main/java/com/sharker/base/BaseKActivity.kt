package com.sharker.base

import android.os.Bundle
import android.os.Handler
import android.view.View

import androidx.annotation.LayoutRes
import androidx.appcompat.app.AppCompatActivity
import com.iinqu.inqu.dialog.loading.ILoadingDialog
import com.sharker.dialog.loading.AndroidLoadingDialog

abstract class BaseKActivity: AppCompatActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(getLayoutId())
        initView()
    }




    override fun onResume() {
        super.onResume()

    }





    @LayoutRes
    abstract fun getLayoutId(): View

    abstract fun initView()


    private var mLoadingDialog: ILoadingDialog? = null
    fun useLoadingDialog(): Boolean = false
    fun showLoading() {
        if (mLoadingDialog == null) {
            mLoadingDialog = AndroidLoadingDialog(this)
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