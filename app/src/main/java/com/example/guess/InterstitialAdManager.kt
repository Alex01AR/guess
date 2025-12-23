package com.example.guess

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

class InterstitialAdManager(private val context: Context) {

    // Use the sample Ad Unit ID for testing.
    private val AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
    private var interstitialAd: InterstitialAd? = null

    init {
        loadAd()
    }

    private fun loadAd() {
        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(
            context,
            AD_UNIT_ID,
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    Log.e("InterstitialAdManager", "Ad failed to load: ${loadAdError.message}")
                    interstitialAd = null
                }
            }
        )
    }

    fun showAdIfAvailable(activity: Activity, onAdDismissed: () -> Unit) {
        if (interstitialAd != null) {
            interstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    AdState.isShowingFullScreenAd = false
                    AdState.lastFullScreenAdDismissTime = System.currentTimeMillis()
                    interstitialAd = null
                    loadAd()
                    onAdDismissed.invoke()
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    AdState.isShowingFullScreenAd = false
                    interstitialAd = null
                    onAdDismissed.invoke()
                }

                override fun onAdShowedFullScreenContent() {
                    AdState.isShowingFullScreenAd = true
                }
            }
            interstitialAd?.show(activity)
        } else {
            onAdDismissed.invoke()
        }
    }
}
