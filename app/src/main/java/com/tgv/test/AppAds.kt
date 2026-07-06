package com.tgv.test

import com.tomo.monetization.Monetization
import com.tomo.monetization.ads.banner.BannerAdGroup
import com.tomo.monetization.ads.natives.NativeAdGroup
import com.tomo.monetization.ads.interstitial.InterstitialAdGroup
import com.tomo.monetization.ads.rewarded.RewardedAdGroup

/**
 * AppAds is the central class for accessing all ad placements in the application.
 * It maps the string keys defined in the JSON configuration to strongly-typed properties.
 *
 * Dev Note: The SDK automatically clones Banner and Native ad groups inside getBanner/getNative
 * to prevent screen view conflicts, so you can safely use these properties anywhere!
 */
object AppAds {
    // 1. Centralized keys matching Remote Config JSON
    const val KEY_BANNER_HOME = "banner_home"
    const val KEY_NATIVE_FEED = "native_home_feed"
    const val KEY_INTER_SPLASH = "inter_splash"
    const val KEY_REWARDED_COINS = "rewarded_double_coins"

    // 2. Strongly-typed ad groups with safe fallbacks
    val bannerHome: BannerAdGroup
        get() = Monetization.ads.getBanner(KEY_BANNER_HOME) ?: Monetization.ads.bannerAd

    val nativeHomeFeed: NativeAdGroup
        get() = Monetization.ads.getNative(KEY_NATIVE_FEED) ?: Monetization.ads.nativeAd

    val interSplash: InterstitialAdGroup
        get() = Monetization.ads.getInterstitial(KEY_INTER_SPLASH) ?: Monetization.ads.interAd

    val rewardedDoubleCoins: RewardedAdGroup
        get() = Monetization.ads.getRewarded(KEY_REWARDED_COINS) ?: Monetization.ads.rewardedAd
}
