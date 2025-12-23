package com.example.guess

import android.app.Application
import com.google.android.gms.ads.MobileAds

/** The Application class that manages App Open Ads. */
class MyApplication : Application() {

    private lateinit var appOpenAdManager: AppOpenAdManager
    lateinit var interstitialAdManager: InterstitialAdManager

    override fun onCreate() {
        super.onCreate()
        MobileAds.initialize(this) {}
        appOpenAdManager = AppOpenAdManager(this)
        interstitialAdManager = InterstitialAdManager(this)
    }
}
