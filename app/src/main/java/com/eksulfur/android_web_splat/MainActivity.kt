package com.eksulfur.android_web_splat

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.webkit.WebViewAssetLoader
import java.io.File
import java.io.FileInputStream

/**
 * WebSplat 最小验证 App
 *
 * 功能：通过 WebView 加载本地 web-splat WASM 渲染器，验证 3DGS 在 Android WebView 中的可行性
 */
class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var assetLoader: WebViewAssetLoader

    companion object {
        private const val TAG = "WebSplat"
        private const val DEFAULT_SCENE_PATH = "/assets/web-splat/scenes/model.npz"
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 创建 WebView
        webView = WebView(this)
        setContentView(webView)

        // 配置 WebView 调试（仅 Debug 构建）
        WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG)

        // 初始化 Asset Loader - 使用 https://appassets.androidplatform.net 域名
        assetLoader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .addPathHandler("/res/", WebViewAssetLoader.ResourcesPathHandler(this))
            .build()

        // 配置 WebView 设置
        webView.settings.apply {
            // 启用 JavaScript（WASM 必需）
            javaScriptEnabled = true

            // 启用 DOM Storage
            domStorageEnabled = true

            // 允许加载本地文件内容
            allowFileAccess = true

            // 允许加载 content:// 和 file:// URI
            allowContentAccess = true

            // 设置混合内容模式（HTTPS 页面加载 HTTP 资源）
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW

            // 启用数据库（某些 WebGL/WASM 应用需要）
            databaseEnabled = true

            // 设置缓存模式
            cacheMode = WebSettings.LOAD_DEFAULT

            // 启用 WebGL（WebGPU 需要）
            // Android WebView 121+ 支持 WebGPU，但需要通过这些设置启用硬件加速
            setNeedInitialFocus(true)
        }

        // 设置 WebChromeClient 以捕获 console 日志
        webView.webChromeClient = object : WebChromeClient() {
            override fun onConsoleMessage(consoleMessage: ConsoleMessage): Boolean {
                val message = "[${consoleMessage.sourceId()}:${consoleMessage.lineNumber()}] ${consoleMessage.message()}"
                android.util.Log.d(TAG, message)
                return true
            }
        }

        // 设置 WebViewClient 以拦截资源请求
        webView.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(
                view: WebView,
                request: WebResourceRequest
            ): WebResourceResponse? {
                // 使用 assetLoader 处理本地资源请求
                return assetLoader.shouldInterceptRequest(request.url)
                    ?: super.shouldInterceptRequest(view, request)
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                Toast.makeText(this@MainActivity, "页面加载完成", Toast.LENGTH_SHORT).show()
            }

            override fun onReceivedError(
                view: WebView?,
                errorCode: Int,
                description: String?,
                failingUrl: String?
            ) {
                super.onReceivedError(view, errorCode, description, failingUrl)
                android.util.Log.e(TAG, "页面加载错误: $errorCode - $description - $failingUrl")
                Toast.makeText(
                    this@MainActivity,
                    "加载失败: $description",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        // 构建 URL，传递场景文件参数
        val scenePath = intent.getStringExtra("scene") ?: DEFAULT_SCENE_PATH
        val url = "https://appassets.androidplatform.net/assets/web-splat/index.html?file=$scenePath"

        android.util.Log.d(TAG, "Loading URL: $url")

        // 加载页面
        webView.loadUrl(url)
    }

    override fun onBackPressed() {
        // 如果 WebView 可以返回，则返回上一页
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        // 清理 WebView
        webView.apply {
            stopLoading()
            loadUrl("about:blank")
            clearHistory()
            removeAllViews()
            destroy()
        }
        super.onDestroy()
    }
}
