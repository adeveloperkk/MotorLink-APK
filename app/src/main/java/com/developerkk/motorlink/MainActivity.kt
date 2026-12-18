package com.developerkk.motorlink

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkRequest
import android.os.Bundle
import android.view.View
import android.view.animation.Animation
import android.view.animation.RotateAnimation
import android.webkit.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import com.developerkk.motorlink.databinding.ActivityMainBinding
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var networkMonitor: NetworkMonitor
    private var checkJob: Job? = null
    private var pollingJob: Job? = null
    private val hostUrl = "http://motorcontroller.local/"

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Enable Edge-to-Edge
        WindowCompat.setDecorFitsSystemWindows(window, false)

        networkMonitor = NetworkMonitor(this)

        setupWebView()
        setupSwipeRefresh()
        setupRetryButton()
        setupNetworkCallback()

        // Initial check
        performFullCheck()
    }

    override fun onResume() {
        super.onResume()
        performFullCheck()
    }

    override fun onPause() {
        super.onPause()
        stopAutoRefreshPolling()
        checkJob?.cancel()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        binding.webView.apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            
            // Keep screen awake
            keepScreenOn = true

            // Allow cookies
            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

            webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    binding.pbLoading.visibility = View.VISIBLE
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    binding.pbLoading.visibility = View.GONE
                    binding.swipeRefresh.isRefreshing = false
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    // Only handle main frame errors
                    if (request?.isForMainFrame == true) {
                        showError(NetworkMonitor.NetworkStatus.HOST_UNREACHABLE)
                    }
                }
            }

            webChromeClient = WebChromeClient()
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            performFullCheck()
        }
        
        // Only enable swipe if webview is at the top
        binding.swipeRefresh.viewTreeObserver.addOnScrollChangedListener {
            binding.swipeRefresh.isEnabled = binding.webView.scrollY == 0
        }
    }

    private fun setupRetryButton() {
        binding.errorView.btnRetry.setOnClickListener {
            performFullCheck(isRetry = true)
        }
    }

    private fun performFullCheck(isRetry: Boolean = false) {
        checkJob?.cancel()
        checkJob = lifecycleScope.launch {
            if (isRetry) {
                binding.errorView.btnRetry.isEnabled = false
                binding.errorView.pbRetry.visibility = View.VISIBLE
                binding.errorView.btnRetry.text = ""
            } else {
                binding.pbLoading.visibility = View.VISIBLE
            }

            val status = networkMonitor.getFullStatus()
            
            if (status == NetworkMonitor.NetworkStatus.AVAILABLE) {
                showWebView()
            } else {
                showError(status)
            }

            if (isRetry) {
                binding.errorView.btnRetry.isEnabled = true
                binding.errorView.pbRetry.visibility = View.GONE
                binding.errorView.btnRetry.text = getString(R.string.retry_connection)
            }
            binding.pbLoading.visibility = View.GONE
            binding.swipeRefresh.isRefreshing = false
        }
    }

    private fun showWebView() {
        stopAutoRefreshPolling()
        binding.webView.visibility = View.VISIBLE
        binding.errorView.errorContainer.visibility = View.GONE
        binding.pbLoading.visibility = View.VISIBLE
        stopMotorAnimation()
        
        if (binding.webView.url == null) {
            binding.webView.loadUrl(hostUrl)
        } else {
            binding.webView.reload()
        }
    }

    private fun showError(status: NetworkMonitor.NetworkStatus) {
        binding.webView.visibility = View.GONE
        binding.errorView.errorContainer.visibility = View.VISIBLE
        binding.pbLoading.visibility = View.GONE
        binding.swipeRefresh.isRefreshing = false
        startMotorAnimation()
        startAutoRefreshPolling()

        when (status) {
            NetworkMonitor.NetworkStatus.WIFI_DISCONNECTED -> {
                binding.errorView.tvErrorTitle.text = getString(R.string.error_wifi_title)
                binding.errorView.tvErrorDesc.text = getString(R.string.error_wifi_desc)
            }
            NetworkMonitor.NetworkStatus.HOST_UNREACHABLE -> {
                binding.errorView.tvErrorTitle.text = getString(R.string.error_unreachable_title)
                binding.errorView.tvErrorDesc.text = getString(R.string.error_unreachable_desc)
            }
            else -> {}
        }
    }

    private fun startAutoRefreshPolling() {
        if (pollingJob?.isActive == true) return
        pollingJob = lifecycleScope.launch {
            while (true) {
                delay(4000) // Poll every 4 seconds when unreachable
                if (binding.errorView.errorContainer.visibility == View.VISIBLE && networkMonitor.isWifiConnected()) {
                    if (networkMonitor.checkHostReachability()) {
                        showWebView()
                        break
                    }
                }
            }
        }
    }

    private fun stopAutoRefreshPolling() {
        pollingJob?.cancel()
        pollingJob = null
    }

    private fun startMotorAnimation() {
        val rotate = RotateAnimation(
            -1f, 1f,
            Animation.RELATIVE_TO_SELF, 0.5f,
            Animation.RELATIVE_TO_SELF, 0.5f
        ).apply {
            duration = 150
            repeatCount = Animation.INFINITE
            repeatMode = Animation.REVERSE
        }
        binding.errorView.ivMotor.startAnimation(rotate)
    }

    private fun stopMotorAnimation() {
        binding.errorView.ivMotor.clearAnimation()
    }

    private fun setupNetworkCallback() {
        val connectivityManager = getSystemService(ConnectivityManager::class.java)
        val networkRequest = NetworkRequest.Builder().build()
        connectivityManager.registerNetworkCallback(networkRequest, object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                lifecycleScope.launch {
                    delay(1000) // Small delay for network stabilization
                    performFullCheck()
                }
            }
        })
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (binding.webView.canGoBack()) {
            binding.webView.goBack()
        } else {
            @Suppress("DEPRECATION")
            super.onBackPressed()
        }
    }
}
