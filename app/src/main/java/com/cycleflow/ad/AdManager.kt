package com.cycleflow.ad

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object AdManager {

    const val BANNER = "ca-app-pub-3940256099942544/6300978111"
    const val INTERSTITIAL = "ca-app-pub-3940256099942544/1033173712"
    const val REWARDED = "ca-app-pub-3940256099942544/5224354917"
    const val REWARDED_INTERSTITIAL = "ca-app-pub-3940256099942544/5354046379"
    const val NATIVE = "ca-app-pub-3940256099942544/2247696110"
    const val APP_OPEN = "ca-app-pub-3940256099942544/3419835294"

    private var _interstitialAd: InterstitialAd? = null
    private var _rewardedAd: RewardedAd? = null
    private var _nativeAd: NativeAd? = null
    private var _appOpenAd: AppOpenAd? = null
    private var _interstitialLoadTime: Long = 0
    private var _rewardedInterstitialAd: RewardedInterstitialAd? = null
    private var _isLoadingInterstitial = false
    private var _isLoadingRewarded = false
    private var _isLoadingRewardedInterstitial = false

    private var _isInterstitialReady = MutableStateFlow(false)
    val isInterstitialReady: StateFlow<Boolean> = _isInterstitialReady.asStateFlow()

    private var _isRewardedReady = MutableStateFlow(false)
    val isRewardedReady: StateFlow<Boolean> = _isRewardedReady.asStateFlow()

    private var _isRewardedInterstitialReady = MutableStateFlow(false)
    val isRewardedInterstitialReady: StateFlow<Boolean> = _isRewardedInterstitialReady.asStateFlow()

    fun createAdRequest(): AdRequest = AdRequest.Builder().build()

    fun initialize(context: Context) {
        MobileAds.initialize(context)
    }

    fun loadInterstitialAd(activity: Activity) {
        if (_isLoadingInterstitial || _interstitialAd != null) return
        _isLoadingInterstitial = true
        InterstitialAd.load(
            activity, INTERSTITIAL, createAdRequest(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    _interstitialAd = ad
                    _interstitialLoadTime = System.currentTimeMillis()
                    _isInterstitialReady.value = true
                    _isLoadingInterstitial = false
                    ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            _interstitialAd = null
                            _isInterstitialReady.value = false
                            loadInterstitialAd(activity)
                        }

                        override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                            _interstitialAd = null
                            _isInterstitialReady.value = false
                        }
                    }
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    _interstitialAd = null
                    _isInterstitialReady.value = false
                    _isLoadingInterstitial = false
                }
            }
        )
    }

    fun showInterstitialAd(activity: Activity): Boolean {
        _interstitialAd?.let { ad ->
            ad.show(activity)
            _interstitialAd = null
            _isInterstitialReady.value = false
            return true
        }
        return false
    }

    fun loadRewardedAd(activity: Activity) {
        if (_isLoadingRewarded || _rewardedAd != null) return
        _isLoadingRewarded = true
        RewardedAd.load(
            activity, REWARDED, createAdRequest(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    _rewardedAd = ad
                    _isRewardedReady.value = true
                    _isLoadingRewarded = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    _rewardedAd = null
                    _isRewardedReady.value = false
                    _isLoadingRewarded = false
                }
            }
        )
    }

    fun showRewardedAd(
        activity: Activity,
        onEarned: (Int) -> Unit,
        onFailed: () -> Unit
    ) {
        _rewardedAd?.let { ad ->
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    _rewardedAd = null
                    _isRewardedReady.value = false
                    loadRewardedAd(activity)
                }

                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    _rewardedAd = null
                    _isRewardedReady.value = false
                    onFailed()
                }
            }
            ad.show(activity) { rewardItem ->
                val rewardAmount = rewardItem.amount
                onEarned(rewardAmount)
            }
            _rewardedAd = null
            _isRewardedReady.value = false
        } ?: run { onFailed() }
    }

    fun loadRewardedInterstitialAd(activity: Activity) {
        if (_isLoadingRewardedInterstitial || _rewardedInterstitialAd != null) return
        _isLoadingRewardedInterstitial = true
        RewardedInterstitialAd.load(
            activity, REWARDED_INTERSTITIAL, createAdRequest(),
            object : RewardedInterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedInterstitialAd) {
                    _rewardedInterstitialAd = ad
                    _isRewardedInterstitialReady.value = true
                    _isLoadingRewardedInterstitial = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    _rewardedInterstitialAd = null
                    _isRewardedInterstitialReady.value = false
                    _isLoadingRewardedInterstitial = false
                }
            }
        )
    }

    fun showRewardedInterstitialAd(
        activity: Activity,
        onEarned: (Int) -> Unit,
        onFailed: () -> Unit
    ) {
        _rewardedInterstitialAd?.let { ad ->
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    _rewardedInterstitialAd = null
                    _isRewardedInterstitialReady.value = false
                    loadRewardedInterstitialAd(activity)
                }

                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    _rewardedInterstitialAd = null
                    _isRewardedInterstitialReady.value = false
                    onFailed()
                }
            }
            ad.show(activity) { rewardItem ->
                onEarned(rewardItem.amount)
            }
            _rewardedInterstitialAd = null
            _isRewardedInterstitialReady.value = false
        } ?: run { onFailed() }
    }

    fun loadAppOpenAd(activity: Activity) {
        AppOpenAd.load(
            activity, APP_OPEN, createAdRequest(),
            AppOpenAd.APP_OPEN_AD_ORIENTATION_PORTRAIT,
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    _appOpenAd = ad
                    ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            _appOpenAd = null
                        }

                        override fun onAdFailedToShowFullScreenContent(error: AdError) {
                            _appOpenAd = null
                        }
                    }
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    _appOpenAd = null
                }
            }
        )
    }

    fun showAppOpenAd(activity: Activity): Boolean {
        _appOpenAd?.let { ad ->
            ad.show(activity)
            _appOpenAd = null
            loadAppOpenAd(activity)
            return true
        }
        return false
    }
}
