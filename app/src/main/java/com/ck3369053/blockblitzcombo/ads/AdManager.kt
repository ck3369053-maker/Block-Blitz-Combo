package com.ck3369053.blockblitzcombo.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface RewardedAdState {
    data object Idle : RewardedAdState
    data object Loading : RewardedAdState
    data object Ready : RewardedAdState
    data class Failed(val message: String) : RewardedAdState
}

/**
 * Centralized Google AdMob manager handling Banner, Interstitial (every 3rd game over),
 * and Rewarded ads cleanly with safe failure handling and test-mode switching.
 */
class AdManager(
    context: Context,
    val isTestMode: Boolean = false
) {
    private val appContext = context.applicationContext

    companion object {
        private const val TAG = "BlockBlitzAds"

        // Official Google AdMob test ad unit IDs
        private const val TEST_BANNER_ID = "ca-app-pub-3940256099942544/6300978111"
        private const val TEST_INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712"
        private const val TEST_REWARDED_ID = "ca-app-pub-3940256099942544/5224354917"

        // Production AdMob ad unit IDs
        private const val PROD_BANNER_ID = "ca-app-pub-4100990672727786/4310233213"
        private const val PROD_INTERSTITIAL_ID = "ca-app-pub-4100990672727786/9699601743"
        private const val PROD_REWARDED_ID = "ca-app-pub-4100990672727786/4880933064"
    }

    val bannerAdUnitId: String
        get() = if (isTestMode) TEST_BANNER_ID else PROD_BANNER_ID

    private val interstitialAdUnitId: String
        get() = if (isTestMode) TEST_INTERSTITIAL_ID else PROD_INTERSTITIAL_ID

    private val rewardedAdUnitId: String
        get() = if (isTestMode) TEST_REWARDED_ID else PROD_REWARDED_ID

    private var interstitialAd: InterstitialAd? = null
    private var isLoadingInterstitial = false

    private var rewardedAd: RewardedAd? = null
    private val _rewardedState = MutableStateFlow<RewardedAdState>(RewardedAdState.Idle)
    val rewardedState: StateFlow<RewardedAdState> = _rewardedState.asStateFlow()

    private val _isShowingAdLoadingOverlay = MutableStateFlow(false)
    val isShowingAdLoadingOverlay: StateFlow<Boolean> = _isShowingAdLoadingOverlay.asStateFlow()

    fun initialize() {
        try {
            MobileAds.initialize(appContext) {
                loadInterstitial()
                loadRewarded()
            }
        } catch (t: Throwable) {
            Log.w(TAG, "AdMob init skipped or failed: ${t.message}")
            _rewardedState.value = RewardedAdState.Failed("Ads unavailable offline.")
        }
    }

    fun loadInterstitial() {
        if (isLoadingInterstitial || interstitialAd != null) return
        isLoadingInterstitial = true
        try {
            InterstitialAd.load(
                appContext,
                interstitialAdUnitId,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitialAd = ad
                        isLoadingInterstitial = false
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.w(TAG, "Interstitial failed to load: ${error.message}")
                        interstitialAd = null
                        isLoadingInterstitial = false
                    }
                }
            )
        } catch (t: Throwable) {
            Log.w(TAG, "Interstitial load exception: ${t.message}")
            isLoadingInterstitial = false
        }
    }

    /**
     * Shows the interstitial ad if ready. Always calls [onDismissed] afterwards so
     * gameplay navigation is never blocked.
     */
    fun showInterstitialIfReady(activity: Activity?, onDismissed: () -> Unit) {
        val ad = interstitialAd
        if (activity == null || ad == null || activity.isFinishing) {
            loadInterstitial()
            onDismissed()
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                loadInterstitial()
                onDismissed()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                Log.w(TAG, "Interstitial failed to show: ${error.message}")
                interstitialAd = null
                loadInterstitial()
                onDismissed()
            }
        }
        try {
            ad.show(activity)
        } catch (t: Throwable) {
            Log.w(TAG, "Interstitial show exception: ${t.message}")
            interstitialAd = null
            loadInterstitial()
            onDismissed()
        }
    }

    fun loadRewarded(
        onLoaded: (() -> Unit)? = null,
        onFailed: ((String) -> Unit)? = null
    ) {
        if (rewardedAd != null) {
            _rewardedState.value = RewardedAdState.Ready
            onLoaded?.invoke()
            return
        }
        if (_rewardedState.value is RewardedAdState.Loading && onLoaded == null && onFailed == null) {
            return
        }
        _rewardedState.value = RewardedAdState.Loading
        try {
            RewardedAd.load(
                appContext,
                rewardedAdUnitId,
                AdRequest.Builder().build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        rewardedAd = ad
                        _rewardedState.value = RewardedAdState.Ready
                        onLoaded?.invoke()
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.w(TAG, "Rewarded failed to load: ${error.message}")
                        rewardedAd = null
                        val msg = error.message.ifBlank { "Ad failed to load." }
                        _rewardedState.value = RewardedAdState.Failed(msg)
                        onFailed?.invoke(msg)
                    }
                }
            )
        } catch (t: Throwable) {
            Log.w(TAG, "Rewarded load exception: ${t.message}")
            rewardedAd = null
            val msg = t.message ?: "Ad unavailable."
            _rewardedState.value = RewardedAdState.Failed(msg)
            onFailed?.invoke(msg)
        }
    }

    /**
     * Shows a rewarded ad immediately if cached, otherwise loads with a loading overlay flag.
     * Gracefully notifies [onUnavailable] on failure without crashing.
     */
    fun showRewardedAd(
        activity: Activity?,
        onRewardEarned: () -> Unit,
        onUnavailable: (String) -> Unit
    ) {
        if (activity == null || activity.isFinishing) {
            onUnavailable("Unable to display ad right now.")
            return
        }

        val cached = rewardedAd
        if (cached != null) {
            presentRewarded(activity, cached, onRewardEarned, onUnavailable)
            return
        }

        _isShowingAdLoadingOverlay.value = true
        loadRewarded(
            onLoaded = {
                _isShowingAdLoadingOverlay.value = false
                val loaded = rewardedAd
                if (loaded != null && !activity.isFinishing) {
                    presentRewarded(activity, loaded, onRewardEarned, onUnavailable)
                } else {
                    onUnavailable("Ad isn't ready right now. Please try again.")
                }
            },
            onFailed = { message ->
                _isShowingAdLoadingOverlay.value = false
                onUnavailable(message)
            }
        )
    }

    private fun presentRewarded(
        activity: Activity,
        ad: RewardedAd,
        onRewardEarned: () -> Unit,
        onUnavailable: (String) -> Unit
    ) {
        var rewardGranted = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                _rewardedState.value = RewardedAdState.Idle
                loadRewarded()
                if (rewardGranted) {
                    onRewardEarned()
                }
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                Log.w(TAG, "Rewarded failed to show: ${error.message}")
                rewardedAd = null
                _rewardedState.value = RewardedAdState.Failed(error.message)
                loadRewarded()
                onUnavailable("Ad failed to display. Please try again.")
            }
        }
        try {
            ad.show(activity) {
                rewardGranted = true
            }
        } catch (t: Throwable) {
            Log.w(TAG, "Rewarded show exception: ${t.message}")
            rewardedAd = null
            _rewardedState.value = RewardedAdState.Idle
            loadRewarded()
            onUnavailable("Ad failed to display. Please try again.")
        }
    }
}
