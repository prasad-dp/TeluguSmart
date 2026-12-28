package com.example.ads

import com.example.BuildConfig

/**
 * Centralized AdMob IDs and monetization constants.
 * Uses Google official test IDs in DEBUG builds to strictly prevent invalid traffic,
 * and switches automatically to production AdMob unit IDs in RELEASE builds.
 *
 * IMPORTANT: Never import or call any AdMob API inside TeluguSmartImeService.
 */
object AdPlacements {
    const val ADMOB_APP_ID = "ca-app-pub-4572028109031472~5454021396"

    private const val PROD_BANNER_ID = "ca-app-pub-4572028109031472/6468766343"
    private const val PROD_INTERSTITIAL_ID = "ca-app-pub-4572028109031472/4395614261"
    private const val PROD_REWARDED_ID = "ca-app-pub-4572028109031472/7613280871"
    private const val PROD_NATIVE_ID = "ca-app-pub-4572028109031472/6638634220"

    private const val TEST_BANNER_ID = "ca-app-pub-3940256099942544/6300978111"
    private const val TEST_INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712"
    private const val TEST_REWARDED_ID = "ca-app-pub-3940256099942544/5224354917"
    private const val TEST_NATIVE_ID = "ca-app-pub-3940256099942544/2247696110"

    val bannerAdUnitId: String
        get() = if (BuildConfig.DEBUG) TEST_BANNER_ID else PROD_BANNER_ID

    val interstitialAdUnitId: String
        get() = if (BuildConfig.DEBUG) TEST_INTERSTITIAL_ID else PROD_INTERSTITIAL_ID

    val rewardedAdUnitId: String
        get() = if (BuildConfig.DEBUG) TEST_REWARDED_ID else PROD_REWARDED_ID

    val nativeAdUnitId: String
        get() = if (BuildConfig.DEBUG) TEST_NATIVE_ID else PROD_NATIVE_ID

    // In-App Purchase (One-Time Lifetime Ad-Free Pass)
    const val PRODUCT_ID_AD_FREE_LIFETIME = "remove_ads_lifetime"
    const val DEFAULT_PRICE_DISPLAY = "₹49"

    // Frequency Caps & Unlock Durations
    const val INTERSTITIAL_COOLDOWN_MS = 4L * 60 * 60 * 1000 // 4 hours
    const val REWARDED_PRO_UNLOCK_DURATION_MS = 48L * 60 * 60 * 1000 // 48 hours
}
