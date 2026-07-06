# 📱 Monetization SDK - Hướng Dẫn Tích Hợp

## 🚀 Giới Thiệu
Monetization SDK là thư viện quản lý quảng cáo và billing toàn diện cho Android, hỗ trợ:
- ✅ Banner Ads, Native Ads, Interstitial Ads, Rewarded Ads, App Open Ads
- ✅ In-App Purchase & Subscription (Google Play Billing)
- ✅ Quản lý cấu hình quảng cáo động qua JSON (Firebase Remote Config)
- ✅ Tích hợp dễ dàng với Jetpack Compose và XML Layout
- ✅ Tracking revenue (AppsFlyer, Firebase Analytics, etc.)

---

## 📦 Bước 1: Cài Đặt

### 1.1. Thêm JitPack Repository
Mở file **`settings.gradle.kts`** (project root) và thêm JitPack:

```kotlin
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
        // Các mediation networks (optional)
        maven { url = uri("https://artifact.bytedance.com/repository/pangle") }
        maven { url = uri("https://dl-maven-android.mintegral.com/repository/mbridge_android_sdk_oversea") }
    }
}
```

### 1.2. Thêm Dependency
Mở file **`app/build.gradle.kts`** và thêm:

```kotlin
dependencies {
    implementation("com.github.vodoigame4-droid:monetization-sdk:1.0.5")
    
    // Các dependencies khác của bạn...
}
```

> **Lưu ý**: Nếu trước đó bạn dùng local module `implementation(project(":monetization"))`, hãy comment hoặc xóa dòng đó.

### 1.3. Sync Gradle
Nhấn **Sync Now** trong Android Studio để tải thư viện.

---

## ⚙️ Bước 2: Khởi Tạo SDK

### 2.1. Tạo Application Class
Tạo file **`TestApplication.kt`** (hoặc tên app của bạn):

```kotlin
package com.tgv.test

import android.app.Application
import android.util.Log
import com.google.android.gms.ads.AdValue
import com.google.android.gms.ads.ResponseInfo
import com.tomo.monetization.Monetization
import com.tomo.monetization.ads.app_open.AppOpenResumeManager
import com.tomo.monetization.analytics.AdRevenueAdType
import com.tomo.monetization.analytics.OnPaidAdImpressionListener

class TestApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // 1. Khởi tạo fallback default ad keys (bắt buộc)
        Monetization.ads.initDefault()
        
        // 2. Cấu hình SDK cơ bản
        Monetization.config(
            context = this,
            testDeviceIds = listOf("YOUR_TEST_DEVICE_ID"), // Lấy từ Logcat khi test ads
            enableInitMediation = false, // true nếu dùng mediation như AppLovin, Pangle
            isPremiumProvider = { false } // Lambda kiểm tra user có premium không
        )
        
        // 3. Load cấu hình quảng cáo từ JSON (Firebase Remote Config hoặc hardcode)
        val adsConfigJson = """
            {
              "ads_enable": true,
              "interstitial_distance_time": 20,
              "app_open_distance_time": 30,
              "ad_groups": {
                "banner_home": {
                  "type": "BANNER",
                  "enabled": true,
                  "ad_units": [
                    { "id": "ca-app-pub-3940256099942544/6300978111", "name": "banner_home_high" }
                  ]
                },
                "native_home_feed": {
                  "type": "NATIVE",
                  "enabled": true,
                  "layout_type": "DEFAULT",
                  "ad_units": [
                    { "id": "ca-app-pub-3940256099942544/2247696110", "name": "native_feed" }
                  ]
                },
                "inter_splash": {
                  "type": "INTERSTITIAL",
                  "enabled": true,
                  "ad_units": [
                    { "id": "ca-app-pub-3940256099942544/1033173712", "name": "inter_splash" }
                  ]
                },
                "rewarded_coins": {
                  "type": "REWARDED",
                  "enabled": true,
                  "ad_units": [
                    { "id": "ca-app-pub-3940256099942544/5224354917", "name": "rewarded_coins" }
                  ]
                },
                "app_open_resume": {
                  "type": "APP_OPEN",
                  "enabled": true,
                  "ad_units": [
                    { "id": "ca-app-pub-3940256099942544/9257395921", "name": "app_open" }
                  ]
                }
              }
            }
        """.trimIndent()
        
        // Khởi tạo App Open Resume Manager (tự động show ads khi back to app)
        AppOpenResumeManager.init(this)
        
        // Load config JSON
        Monetization.loadConfigFromJson(
            context = this,
            jsonString = adsConfigJson,
            resumeActivities = listOf(MainActivity::class) // Các activity show app open ads
        )
        
        // 4. (Optional) Track revenue events
        Monetization.onPaidAdImpressionListener = object : OnPaidAdImpressionListener {
            override fun onPaidAdImpression(
                adValue: AdValue,
                adUnitId: String?,
                responseInfo: ResponseInfo,
                adType: AdRevenueAdType
            ) {
                val revenue = adValue.valueMicros / 1_000_000.0
                val currency = adValue.currencyCode
                Log.i("AppRevenue", "💵 Revenue: $revenue $currency ($adType)")
                // TODO: Gửi đến AppsFlyer, Firebase Analytics, custom server...
            }
        }
        
        // 5. Khởi động ads system
        Monetization.init(this) {
            Monetization.updateAdsInit(true)
            Log.i("MonetizationSDK", "✅ Ads initialized successfully!")
        }
    }
}
```

### 2.2. Khai Báo Trong AndroidManifest.xml
```xml
<application
    android:name=".TestApplication"
    ...>
```

---

## 🎯 Bước 3: Tạo AppAds Object (Best Practice)

Tạo file **`AppAds.kt`** để quản lý tất cả ad placements:

```kotlin
package com.tgv.test

import com.tomo.monetization.Monetization
import com.tomo.monetization.ads.banner.BannerAdGroup
import com.tomo.monetization.ads.natives.NativeAdGroup
import com.tomo.monetization.ads.interstitial.InterstitialAdGroup
import com.tomo.monetization.ads.rewarded.RewardedAdGroup

object AppAds {
    // 1. Define ad placement keys (phải khớp với JSON config)
    const val KEY_BANNER_HOME = "banner_home"
    const val KEY_NATIVE_FEED = "native_home_feed"
    const val KEY_INTER_SPLASH = "inter_splash"
    const val KEY_REWARDED_COINS = "rewarded_coins"
    
    // 2. Strongly-typed ad groups với fallback
    val bannerHome: BannerAdGroup
        get() = Monetization.ads.getBanner(KEY_BANNER_HOME) ?: Monetization.ads.bannerAd
    
    val nativeHomeFeed: NativeAdGroup
        get() = Monetization.ads.getNative(KEY_NATIVE_FEED) ?: Monetization.ads.nativeAd
    
    val interSplash: InterstitialAdGroup
        get() = Monetization.ads.getInterstitial(KEY_INTER_SPLASH) ?: Monetization.ads.interAd
    
    val rewardedCoins: RewardedAdGroup
        get() = Monetization.ads.getRewarded(KEY_REWARDED_COINS) ?: Monetization.ads.rewardedAd
}
```

---

## 📺 Bước 4: Hiển Thị Quảng Cáo

### 4.1. Banner Ad

#### Jetpack Compose:
```kotlin
import com.tomo.monetization.ads.ui.BannerAdContent

@Composable
fun MyScreen() {
    Column {
        Text("My App Content")
        
        // Banner Ad tự động load và hiển thị
        BannerAdContent(
            adGroup = AppAds.bannerHome,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
```

#### XML Layout:
```xml
<!-- layout/activity_main.xml -->
<com.tomo.monetization.widget.MonetizationBannerView
    android:id="@+id/bannerAdView"
    android:layout_width="match_parent"
    android:layout_height="wrap_content" />
```

```kotlin
// MainActivity.kt
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_main)
    
    findViewById<MonetizationBannerView>(R.id.bannerAdView)
        .setAdGroup(AppAds.bannerHome)
}
```

---

### 4.2. Native Ad

#### Jetpack Compose:
```kotlin
import com.tomo.monetization.ads.ui.NativeAdContent

@Composable
fun MyScreen() {
    NativeAdContent(
        adGroup = AppAds.nativeHomeFeed,
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
    )
}
```

#### XML Layout:
```xml
<com.tomo.monetization.widget.MonetizationNativeView
    android:id="@+id/nativeAdView"
    android:layout_width="match_parent"
    android:layout_height="300dp" />
```

```kotlin
findViewById<MonetizationNativeView>(R.id.nativeAdView)
    .setAdGroup(AppAds.nativeHomeFeed)
```

---

### 4.3. Interstitial Ad

```kotlin
import com.tomo.monetization.ads.interstitial.InterstitialAdCallback

private fun showInterstitialAd() {
    AppAds.interSplash.loadAndShow(this, object : InterstitialAdCallback {
        override fun onNextAction(show: Boolean) {
            // show = true nếu ads đã hiển thị, false nếu không có ads
            if (show) {
                Log.i("Ads", "Interstitial ad shown successfully")
            } else {
                Log.i("Ads", "No interstitial ad available")
            }
            // Tiếp tục logic của bạn (navigate, etc.)
        }
    })
}
```

---

### 4.4. Rewarded Ad

```kotlin
import com.tomo.monetization.ads.rewarded.RewardedAdCallback
import com.google.android.gms.ads.rewarded.RewardItem

private fun showRewardedAd() {
    AppAds.rewardedCoins.loadAndShow(this, object : RewardedAdCallback {
        override fun onNextAction(show: Boolean) {
            Log.i("Ads", "Rewarded ad flow finished (show=$show)")
        }
        
        override fun onUserEarnedReward(rewardItem: RewardItem) {
            // User đã xem đủ ads và nhận reward
            val amount = rewardItem.amount
            val type = rewardItem.type
            Log.i("Reward", "User earned: $amount $type")
            // TODO: Thêm coins cho user
        }
    })
}
```

---

### 4.5. App Open Ad (Resume từ background)

App Open Ads tự động hiển thị khi user quay lại app từ background. Bạn chỉ cần:

1. Gọi `AppOpenResumeManager.init(this)` trong Application class
2. Truyền danh sách activities vào `Monetization.loadConfigFromJson(..., resumeActivities = listOf(MainActivity::class))`

SDK sẽ tự động quản lý!

---

## 💳 Bước 5: In-App Purchase (Billing)

### 5.1. Khởi Tạo Billing (Trong Application hoặc Activity)
```kotlin
import com.tomo.monetization.billing.AppBilling

// Trong onCreate của Application hoặc MainActivity
lifecycleScope.launch {
    AppBilling.checkPurchased() // Restore purchases từ Google Play
}
```

### 5.2. Kiểm Tra Trạng Thái Premium
```kotlin
import com.tomo.monetization.billing.AppBilling
import kotlinx.coroutines.flow.collectAsState

@Composable
fun PremiumScreen() {
    val isAdFree by AppBilling.isAdFreeFlow.collectAsState()
    
    if (isAdFree) {
        Text("👑 Bạn đang là Premium User!")
    } else {
        Text("Nâng cấp Premium để tắt quảng cáo")
    }
}
```

### 5.3. Mua Gói Premium
```kotlin
import com.tomo.monetization.billing.AppBilling

suspend fun purchasePremium(activity: Activity) {
    // Lấy danh sách sản phẩm từ Google Play Console
    val products = AppBilling.getSubsProductsList(listOf("premium_monthly"))
    val product = products.firstOrNull()
    
    if (product != null) {
        AppBilling.purchaseIAPBillingItem(activity, product)
    } else {
        Toast.makeText(activity, "Product not found", Toast.LENGTH_SHORT).show()
    }
}
```

> **Lưu ý**: Phải tạo sản phẩm trong Google Play Console trước!

---

## 🔧 Cấu Hình Firebase Remote Config (Optional)

### JSON Schema Cho Remote Config
Tạo key `ads_config` trong Firebase Remote Config với giá trị JSON:

```json
{
  "ads_enable": true,
  "interstitial_distance_time": 20,
  "app_open_distance_time": 30,
  "ad_groups": {
    "banner_home": {
      "type": "BANNER",
      "enabled": true,
      "ad_units": [
        { 
          "id": "ca-app-pub-XXXXXXXX/YYYYYY", 
          "name": "banner_home_high_floor" 
        },
        { 
          "id": "ca-app-pub-XXXXXXXX/ZZZZZZ", 
          "name": "banner_home_all_floor" 
        }
      ]
    },
    "native_home_feed": {
      "type": "NATIVE",
      "enabled": true,
      "layout_type": "DEFAULT",
      "ad_units": [
        { "id": "ca-app-pub-XXXXXXXX/NATIVE_ID", "name": "native_feed" }
      ]
    }
  }
}
```

### Load Từ Firebase
```kotlin
import com.google.firebase.remoteconfig.FirebaseRemoteConfig

val remoteConfig = FirebaseRemoteConfig.getInstance()
remoteConfig.fetchAndActivate().addOnCompleteListener { task ->
    if (task.isSuccessful) {
        val adsConfigJson = remoteConfig.getString("ads_config")
        Monetization.loadConfigFromJson(
            context = this,
            jsonString = adsConfigJson,
            resumeActivities = listOf(MainActivity::class)
        )
    }
}
```

---

## 📊 Tracking Revenue (AppsFlyer, Firebase Analytics)

```kotlin
Monetization.onPaidAdImpressionListener = object : OnPaidAdImpressionListener {
    override fun onPaidAdImpression(
        adValue: AdValue,
        adUnitId: String?,
        responseInfo: ResponseInfo,
        adType: AdRevenueAdType
    ) {
        val revenue = adValue.valueMicros / 1_000_000.0
        val currency = adValue.currencyCode
        
        // AppsFlyer
        AppsFlyerLib.getInstance().logEvent(
            applicationContext,
            AFInAppEventType.AD_REVENUE,
            mapOf(
                AFInAppEventParameterName.REVENUE to revenue,
                AFInAppEventParameterName.CURRENCY to currency,
                "ad_type" to adType.name
            )
        )
        
        // Firebase Analytics
        firebaseAnalytics.logEvent("ad_impression") {
            param("value", revenue)
            param("currency", currency)
            param("ad_type", adType.name)
        }
    }
}
```

---

## 🎨 Layout Types Cho Native Ads

SDK hỗ trợ 3 loại layout:
- `DEFAULT`: Layout native cơ bản
- `COLAB`: Layout dành cho collab/partnership ads
- `OBD_FULL`: Layout full-width cho OBD style

Cấu hình trong JSON:
```json
{
  "type": "NATIVE",
  "enabled": true,
  "layout_type": "DEFAULT", // hoặc "COLAB" hoặc "OBD_FULL"
  "ad_units": [...]
}
```

---

## 🧪 Test Ads (AdMob Test IDs)

Google cung cấp test ad IDs cho development:

| Ad Type        | Test Ad Unit ID                          |
|----------------|------------------------------------------|
| Banner         | `ca-app-pub-3940256099942544/6300978111` |
| Native         | `ca-app-pub-3940256099942544/2247696110` |
| Interstitial   | `ca-app-pub-3940256099942544/1033173712` |
| Rewarded       | `ca-app-pub-3940256099942544/5224354917` |
| App Open       | `ca-app-pub-3940256099942544/9257395921` |

> Thay bằng ad IDs thật khi release production!

---

## ❓ Troubleshooting

### 1. Ads không hiển thị
- ✅ Kiểm tra `Monetization.updateAdsInit(true)` đã được gọi
- ✅ Xem Logcat có error từ Google Mobile Ads SDK không
- ✅ Đảm bảo `ads_enable: true` trong JSON config
- ✅ Kiểm tra test device ID đúng chưa

### 2. Billing không hoạt động
- ✅ Đảm bảo app đã được upload lên Google Play Console (Internal Testing track)
- ✅ Kiểm tra product ID đã tạo trong Play Console
- ✅ Test account phải được thêm vào License Testing

### 3. App Open Ads không show khi resume
- ✅ Đảm bảo `AppOpenResumeManager.init(this)` đã được gọi
- ✅ Kiểm tra activity có trong `resumeActivities` list không
- ✅ Xem log có message về app open distance time không

---

## 📚 Tham Khảo Thêm

- [Google AdMob Documentation](https://developers.google.com/admob/android/quick-start)
- [Google Play Billing Documentation](https://developer.android.com/google/play/billing)
- [Firebase Remote Config](https://firebase.google.com/docs/remote-config)

---

## 📝 License & Support

Thư viện: `com.github.vodoigame4-droid:monetization-sdk:1.0.5`

Nếu gặp vấn đề, vui lòng mở issue trên GitHub repository.

---

**Happy Coding! 🎉**
