package com.example.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Companion-app AdMob controller.
 * Strictly isolated from TeluguSmartImeService to guarantee <16ms keystroke latency
 * and 100% Google Play IME Policy compliance.
 */
object AdManager {
    private const val TAG = "TeluguSmartAdManager"
    private const val PREF_NAME = "telugu_smart_prefs"
    private const val KEY_LAST_INTERSTITIAL_MS = "last_interstitial_shown_ms"

    @Volatile
    private var isInitialized = false

    @Volatile
    private var isAdFree = false

    private var interstitialAd: InterstitialAd? = null
    private var isInterstitialLoading = false

    private var rewardedAd: RewardedAd? = null
    private var isRewardedLoading = false

    private val _isRewardedReady = MutableStateFlow(false)
    val isRewardedReady: StateFlow<Boolean> = _isRewardedReady.asStateFlow()

    fun initialize(context: Context, adFree: Boolean) {
        isAdFree = adFree
        if (adFree || isInitialized) return

        try {
            MobileAds.initialize(context.applicationContext) {
                isInitialized = true
                preloadInterstitial(context.applicationContext)
                preloadRewarded(context.applicationContext)
            }
        } catch (e: Exception) {
            Log.w(TAG, "AdMob initialization skipped: ${e.message}")
        }
    }

    fun updateAdFreeState(context: Context, adFree: Boolean) {
        isAdFree = adFree
        if (adFree) {
            interstitialAd = null
            rewardedAd = null
            _isRewardedReady.value = false
        } else {
            initialize(context, false)
            preloadInterstitial(context.applicationContext)
            preloadRewarded(context.applicationContext)
        }
    }

    fun preloadInterstitial(context: Context) {
        if (isAdFree || isInterstitialLoading || interstitialAd != null) return
        isInterstitialLoading = true

        val request = AdRequest.Builder().build()
        InterstitialAd.load(
            context.applicationContext,
            AdPlacements.interstitialAdUnitId,
            request,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    isInterstitialLoading = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitialAd = null
                    isInterstitialLoading = false
                    Log.d(TAG, "Interstitial failed to load: ${error.message}")
                }
            }
        )
    }

    fun preloadRewarded(context: Context) {
        if (isAdFree || isRewardedLoading || rewardedAd != null) return
        isRewardedLoading = true

        val request = AdRequest.Builder().build()
        RewardedAd.load(
            context.applicationContext,
            AdPlacements.rewardedAdUnitId,
            request,
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    isRewardedLoading = false
                    _isRewardedReady.value = true
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                    isRewardedLoading = false
                    _isRewardedReady.value = false
                    Log.d(TAG, "Rewarded failed to load: ${error.message}")
                }
            }
        )
    }

    /**
     * Shows an interstitial only if:
     * 1. User is not Ad-Free
     * 2. At least 4 hours have passed since last interstitial
     * 3. An ad is already preloaded
     */
    fun showInterstitialIfEligible(activity: Activity, onComplete: () -> Unit = {}) {
        if (isAdFree) {
            onComplete()
            return
        }

        val prefs = activity.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val lastShown = prefs.getLong(KEY_LAST_INTERSTITIAL_MS, 0L)
        val now = System.currentTimeMillis()
        if (now - lastShown < AdPlacements.INTERSTITIAL_COOLDOWN_MS) {
            onComplete()
            return
        }

        val ad = interstitialAd
        if (ad == null) {
            preloadInterstitial(activity.applicationContext)
            onComplete()
            return
        }

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                preloadInterstitial(activity.applicationContext)
                onComplete()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                interstitialAd = null
                preloadInterstitial(activity.applicationContext)
                onComplete()
            }
        }

        prefs.edit().putLong(KEY_LAST_INTERSTITIAL_MS, now).apply()
        ad.show(activity)
    }

    /**
     * Shows a user-initiated Rewarded Video Ad.
     * Grants reward cleanly, or falls back gracefully if offline / ad unavailable so user is never blocked.
     */
    fun showRewardedAd(
        activity: Activity,
        onRewardEarned: () -> Unit,
        onDismissedWithoutReward: () -> Unit = {}
    ) {
        if (isAdFree) {
            onRewardEarned()
            return
        }

        val ad = rewardedAd
        if (ad == null) {
            // Graceful offline/fill-rate fallback: grant temporary unlock and preload next
            preloadRewarded(activity.applicationContext)
            onRewardEarned()
            return
        }

        var earned = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                _isRewardedReady.value = false
                preloadRewarded(activity.applicationContext)
                if (earned) {
                    onRewardEarned()
                } else {
                    onDismissedWithoutReward()
                }
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedAd = null
                _isRewardedReady.value = false
                preloadRewarded(activity.applicationContext)
                onRewardEarned()
            }
        }

        ad.show(activity) {
            earned = true
        }
    }

    fun loadNativeAd(context: Context, onLoaded: (NativeAd?) -> Unit) {
        if (isAdFree) {
            onLoaded(null)
            return
        }

        try {
            val adLoader = AdLoader.Builder(context.applicationContext, AdPlacements.nativeAdUnitId)
                .forNativeAd { nativeAd ->
                    onLoaded(nativeAd)
                }
                .withAdListener(object : com.google.android.gms.ads.AdListener() {
                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.d(TAG, "Native ad failed to load: ${error.message}")
                        onLoaded(null)
                    }
                })
                .withNativeAdOptions(
                    NativeAdOptions.Builder()
                        .setAdChoicesPlacement(NativeAdOptions.ADCHOICES_TOP_RIGHT)
                        .build()
                )
                .build()

            adLoader.loadAd(AdRequest.Builder().build())
        } catch (e: Exception) {
            Log.w(TAG, "Native ad load error: ${e.message}")
            onLoaded(null)
        }
    }
}
