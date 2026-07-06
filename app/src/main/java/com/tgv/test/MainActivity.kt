package com.tgv.test

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tomo.monetization.ads.interstitial.InterstitialAdCallback
import com.tomo.monetization.ads.rewarded.RewardedAdCallback
import com.tomo.monetization.ads.ui.BannerAdContent
import com.tomo.monetization.ads.ui.NativeAdContent
import com.tomo.monetization.billing.AppBilling
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Note: Banner and Native ads are automatically loaded by their Composables.
        // Interstitial and Rewarded ads will be loaded & shown on the spot (no preloading!)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ComposeAdsScreen(
                        activity = this,
                        onShowInterClick = { showInterstitialAd() },
                        onShowRewardedClick = { showRewardedAd() }
                    )
                }
            }
        }
    }

    private fun showInterstitialAd() {
        // Load and show interstitial using clean AppAds wrapper
        AppAds.interSplash.loadAndShow(this, object : InterstitialAdCallback {
            override fun onNextAction(show: Boolean) {
                Toast.makeText(this@MainActivity, "Interstitial loadAndShow finished (show=$show)", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun showRewardedAd() {
        // Load and show rewarded ad using clean AppAds wrapper
        AppAds.rewardedDoubleCoins.loadAndShow(this, object : RewardedAdCallback {
            override fun onNextAction(show: Boolean) {
                Toast.makeText(this@MainActivity, "Rewarded loadAndShow finished (show=$show)", Toast.LENGTH_SHORT).show()
            }

            override fun onUserEarnedReward(rewardItem: com.google.android.gms.ads.rewarded.RewardItem) {
                Toast.makeText(this@MainActivity, "User rewarded: ${rewardItem.amount} ${rewardItem.type}", Toast.LENGTH_LONG).show()
            }
        })
    }
}

@Composable
fun ComposeAdsScreen(
    activity: ComponentActivity,
    onShowInterClick: () -> Unit,
    onShowRewardedClick: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    // Observe Premium ad-free state in real-time from the SDK
    val isAdFree by AppBilling.isAdFreeFlow.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Jetpack Compose Ads & Billing Demo",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Display current Premium Status
        Text(
            text = if (isAdFree) "👑 PREMIUM STATUS: ACTIVE (AD-FREE)" else "⚡ PREMIUM STATUS: INACTIVE (WITH ADS)",
            color = if (isAdFree) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // --- Billing Operations ---
        Button(
            onClick = {
                coroutineScope.launch {
                    val success = AppBilling.checkPurchased()
                    Toast.makeText(activity, "Restore purchases: isPremium = $success", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
        ) {
            Text("🔄 Restore Purchases / Check Billing")
        }

        Button(
            onClick = {
                coroutineScope.launch {
                    // Try to fetch test product from Google Play Console
                    val products = AppBilling.getSubsProductsList(listOf("premium_monthly_test_id"))
                    val selectedItem = products.firstOrNull()
                    if (selectedItem != null) {
                        AppBilling.purchaseIAPBillingItem(activity, selectedItem)
                    } else {
                        Toast.makeText(activity, "Product 'premium_monthly_test_id' not found in Play Console", Toast.LENGTH_LONG).show()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
        ) {
            Text("🛒 Buy Monthly Premium (Subscription)")
        }

        // --- Ads Operations ---
        Button(
            onClick = onShowInterClick,
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
        ) {
            Text("Load & Show Interstitial Ad")
        }

        Button(
            onClick = onShowRewardedClick,
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
        ) {
            Text("Load & Show Rewarded Ad")
        }

        Text(
            text = "Native Ad (Compose - AppAds):",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.align(Alignment.Start).padding(bottom = 8.dp)
        )

        // Show dynamic Native Ad in Compose from central AppAds
        NativeAdContent(
            adGroup = AppAds.nativeHomeFeed,
            modifier = Modifier.fillMaxWidth().height(300.dp).padding(bottom = 24.dp)
        )

        Text(
            text = "Banner Ad (Compose - AppAds):",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.align(Alignment.Start).padding(bottom = 8.dp)
        )

        // Show dynamic Banner Ad in Compose from central AppAds
        BannerAdContent(
            adGroup = AppAds.bannerHome,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
