package com.lookism.fighter

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private var rewardedAd: RewardedAd? = null

    // Live Ad Unit ID: "ca-app-pub-9427469709476454/3438167533"
    // Testing ke liye pehle Google ki test ID use karein:
    private val adUnitId = "ca-app-pub-3940256099942544/5224354917"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this)
        setContentView(webView)

        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.webViewClient = WebViewClient()

        webView.addJavascriptInterface(AdMobBridge(), "Android")
        webView.loadUrl("file:///android_asset/Lookism_The_Fighter_Rewarded_Unlock_v2.html")

        MobileAds.initialize(this) {}
        loadRewardedAd()
    }

    private fun loadRewardedAd() {
        val adRequest = AdRequest.Builder().build()
        RewardedAd.load(this, adUnitId, adRequest, object : RewardedAdLoadCallback() {
            override fun onAdFailedToLoad(error: LoadAdError) {
                rewardedAd = null
            }

            override fun onAdLoaded(ad: RewardedAd) {
                rewardedAd = ad
            }
        })
    }

    inner class AdMobBridge {
        @JavascriptInterface
        fun showRewardedAd(placement: String) {
            runOnUiThread {
                val ad = rewardedAd
                if (ad != null) {
                    ad.show(this@MainActivity) {
                        webView.evaluateJavascript("window.onRewardedAdCompleted()", null)
                        rewardedAd = null
                        loadRewardedAd()
                    }
                } else {
                    webView.evaluateJavascript(
                        "window.onRewardedAdFailed('Ad abhi load nahi hua, dubara try karein')",
                        null
                    )
                    loadRewardedAd()
                }
            }
        }
    }
}
