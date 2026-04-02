package com.sharker.base;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.JsResult;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import com.sharker.R;
import com.sharker.util.ViewUtil;
import com.sharker.widget.AlertDialog;
import com.sharker.widget.TopBar;
import com.tencent.bugly.crashreport.CrashReport;
import com.tencent.bugly.crashreport.crash.h5.H5JavaScriptInterface;


public abstract class WebActivity extends BaseActivity {
    public TopBar topBar;
    public WebView webView;
    private View empty, error;
    public String url;

    @Override
    protected void init() {
        topBar.setNavigationOnClickListener(v -> onBackPressed());
        initWebViewSettings();
        webView.loadUrl(url);
    }

    public abstract void setTitle(String title);

    @SuppressWarnings("deprecation")
    @SuppressLint("SetJavaScriptEnabled")
    private void initWebViewSettings() {
        WebSettings webSetting = webView.getSettings();
        webSetting.setJavaScriptEnabled(true);
        webSetting.setJavaScriptCanOpenWindowsAutomatically(true);
        webSetting.setAllowFileAccess(true);
        webSetting.setLayoutAlgorithm(WebSettings.LayoutAlgorithm.NARROW_COLUMNS);
        webSetting.setSupportZoom(true);
        webSetting.setBuiltInZoomControls(true);
        webSetting.setUseWideViewPort(true);
        webSetting.setSupportMultipleWindows(true);
//        webSetting.setAppCacheEnabled(true);
        webSetting.setDomStorageEnabled(true);
        webSetting.setGeolocationEnabled(true);
//        webSetting.setAppCacheMaxSize(Long.MAX_VALUE);
        webSetting.setPluginState(WebSettings.PluginState.ON_DEMAND);
        webSetting.setCacheMode(WebSettings.LOAD_NO_CACHE);
        /* 不支持http与https混合*/
        webSetting.setMixedContentMode(android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        webView.setWebViewClient(mWebViewClient);
        webView.setWebChromeClient(mWebChromeClient);
    }

    private final WebViewClient mWebViewClient = new WebViewClient() {

        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            super.onPageStarted(view, url, favicon);
            hideError();
            showLoading();
        }

        @Override
        public void onReceivedError(WebView webView, int i, String s, String s1) {
            showError();
        }
    };

    private final WebChromeClient mWebChromeClient = new WebChromeClient() {

        @Override
        public void onReceivedTitle(WebView view, String title) {
            setTitle(title);
        }

        @Override
        public void onProgressChanged(WebView view, int newProgress) {
            if (newProgress >= 95) {
                dismissLoading();
            }
            super.onProgressChanged(view, newProgress);
        }

        @Override
        public boolean onJsConfirm(WebView view, String url, String message, final JsResult result) {
            AlertDialog dialog = new AlertDialog.MessageBuilder(WebActivity.this)
                    .setTitle(getString(R.string.tip))
                    .setContent(message)
                    .setOnConfirmClickListener(v -> result.confirm())
                    .setOnCancelClickListener(v -> result.cancel())
                    .show();
            dialog.setCancelable(false);
            return true;
        }

        @Override
        public boolean onJsAlert(WebView view, String url, String message, final JsResult result) {
            AlertDialog dialog = new AlertDialog.MessageBuilder(WebActivity.this)
                    .setTitle(getString(R.string.tip))
                    .setContent(message)
                    .setOnConfirmClickListener(v -> result.confirm())
                    .setOnCancelClickListener(v -> result.cancel())
                    .show();
            dialog.setCancelable(false);
            return true;
        }
    };

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
            topBar.setRightTitle("").setRightIcon(null);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        webView.onPause();
        webView.pauseTimers();
    }

    @Override
    public void onResume() {
        super.onResume();
        webView.resumeTimers();
        webView.onResume();
    }

    @Override
    public void showLoading() {
        if (webView != null) {
            if (empty == null) {
                empty = getLayoutInflater().inflate(R.layout.layout_no_data, (ViewGroup) webView.getParent(), false);
            }
            ViewUtil.show(empty, (ViewGroup) webView.getParent());
        }
    }

    @Override
    public void dismissLoading() {
        if (webView != null) {
            ViewUtil.hide((ViewGroup) webView.getParent(), empty);
        }
    }

    public void showError() {
        if (webView != null) {
            if (error == null) {
                error = getLayoutInflater().inflate(R.layout.layout_no_data2, (ViewGroup) webView.getParent(), false);
                error.setOnClickListener(v -> {
                    if (webView != null) {
                        webView.reload();
                    }
                });
            }
            ViewUtil.show(error, (ViewGroup) webView.getParent());
        }
    }

    public void hideError() {
        if (webView != null) {
            ViewUtil.hide((ViewGroup) webView.getParent(), error);
        }
    }
}
