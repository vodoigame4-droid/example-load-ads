package com.tgv.test

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.tomo.monetization.ads.interstitial.InterstitialAdCallback
import com.tomo.monetization.ads.rewarded.RewardedAdCallback
import com.tomo.monetization.widget.MonetizationBannerView
import com.tomo.monetization.widget.MonetizationNativeView

class XmlMainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_xml_main)

        // 1. Simply bind dynamic AdGroups from central AppAds to the custom views. They will auto-load and display!
        findViewById<MonetizationBannerView>(R.id.customBannerAdView).setAdGroup(AppAds.bannerHome)
        findViewById<MonetizationNativeView>(R.id.customNativeAdView).setAdGroup(AppAds.nativeHomeFeed)

        // 2. Register click listeners to load and show full screen ads using central AppAds!
        findViewById<Button>(R.id.btnShowInterAd).setOnClickListener { showInterstitialAd() }
        findViewById<Button>(R.id.btnShowRewardedAd).setOnClickListener { showRewardedAd() }
    }

    private fun showInterstitialAd() {
        // Load and show interstitial using clean AppAds wrapper
        AppAds.interSplash.loadAndShow(this, object : InterstitialAdCallback {
            override fun onNextAction(show: Boolean) {
                Toast.makeText(this@XmlMainActivity, "Interstitial loadAndShow finished (show=$show)", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun showRewardedAd() {
        // Load and show rewarded ad using clean AppAds wrapper
        AppAds.rewardedDoubleCoins.loadAndShow(this, object : RewardedAdCallback {
            override fun onNextAction(show: Boolean) {
                Toast.makeText(this@XmlMainActivity, "Rewarded loadAndShow finished (show=$show)", Toast.LENGTH_SHORT).show()
            }

            override fun onUserEarnedReward(rewardItem: com.google.android.gms.ads.rewarded.RewardItem) {
                Toast.makeText(this@XmlMainActivity, "User rewarded: ${rewardItem.amount} ${rewardItem.type}", Toast.LENGTH_LONG).show()
            }
        })
    }
}
