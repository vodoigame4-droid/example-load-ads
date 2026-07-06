package com.tgv.test

import android.app.Application
import com.tomo.monetization.Monetization
import com.tomo.monetization.AdType
import com.tomo.monetization.ads.app_open.AppOpenResumeManager
import com.tomo.monetization.analytics.OnPaidAdImpressionListener
import com.tomo.monetization.analytics.AdRevenueAdType
import com.google.android.gms.ads.AdValue
import com.google.android.gms.ads.ResponseInfo
import android.util.Log

class TestApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // 1. Initialize fallback default ad keys inside SDK registry
        Monetization.ads.initDefault()
        
        // 2. Initialize monetization SDK library base
        Monetization.config(
            context = this,
            testDeviceIds = listOf("35A9CE9AEA90668EC7EF210A548361D9"),
            enableInitMediation = false,
            isPremiumProvider = { false }
        )
        
        // 3. Demo: Parsing ad keys dynamically from a JSON string (representing Firebase Remote Config value)
        val mockFirebaseRemoteConfigJson = """
            {
              "ads_enable": true,
              "interstitial_distance_time": 20,
              "app_open_distance_time": 30,
              "ad_groups": {
                "banner_home": {
                  "type": "BANNER",
                  "enabled": true,
                  "ad_units": [
                    { "id": "ca-app-pub-3940256099942544/6300978111", "name": "banner_home_high_floor" },
                    { "id": "ca-app-pub-3940256099942544/6300978111", "name": "banner_home_all_floor" }
                  ]
                },
                "native_home_feed": {
                  "type": "NATIVE",
                  "enabled": true,
                  "layout_type": "DEFAULT", 
                  "ad_units": [
                    { "id": "ca-app-pub-3940256099942544/2247696110", "name": "native_feed_high_floor" },
                    { "id": "ca-app-pub-3940256099942544/2247696110", "name": "native_feed_all_floor" }
                  ]
                },
                "inter_splash": {
                  "type": "INTERSTITIAL",
                  "enabled": true,
                  "ad_units": [
                    { "id": "ca-app-pub-3940256099942544/1033173712", "name": "inter_splash_high_floor" },
                    { "id": "ca-app-pub-3940256099942544/1033173712", "name": "inter_splash_all_floor" }
                  ]
                },
                "rewarded_double_coins": {
                  "type": "REWARDED",
                  "enabled": true,
                  "ad_units": [
                    { "id": "ca-app-pub-3940256099942544/5224354917", "name": "rewarded_coins_high_floor" },
                    { "id": "ca-app-pub-3940256099942544/5224354917", "name": "rewarded_coins_all_floor" }
                  ]
                },
                "app_open_test": {
                  "type": "APP_OPEN",
                  "enabled": true,
                  "ad_units": [
                    { "id": "ca-app-pub-3940256099942544/9257395921", "name": "app_open_high_floor" },
                    { "id": "ca-app-pub-3940256099942544/9257395921", "name": "app_open_all_floor" }
                  ]
                }
              }
            }
        """.trimIndent()
        
        // Load the parsed Remote Config JSON to override keys and configurations dynamically directly via Monetization wrapper
        AppOpenResumeManager.init(this) // Initialize resume lifecycle observer
        Monetization.loadConfigFromJson(
            context = this, 
            jsonString = mockFirebaseRemoteConfigJson,
            resumeActivities = listOf(MainActivity::class, XmlMainActivity::class)
        )

        // 4. Register custom paid impression listener to log revenue at the App Layer (e.g. to AppsFlyer / custom server)
        Monetization.onPaidAdImpressionListener = object : OnPaidAdImpressionListener {
            override fun onPaidAdImpression(
                adValue: AdValue,
                adUnitId: String?,
                responseInfo: ResponseInfo,
                adType: AdRevenueAdType
            ) {
                val revenue = adValue.valueMicros / 1_000_000.0
                val currency = adValue.currencyCode
                // Simulating AppsFlyer or custom server log
                Log.i("CustomAppRevenue", "💵 [CUSTOM REVENUE] Logged $revenue $currency for $adType ($adUnitId)")
            }
        }
        
        // 5. Start ads initialization
        Monetization.init(this) {
            // Callback when initialization completes
            Monetization.updateAdsInit(true)
        }
    }
}
