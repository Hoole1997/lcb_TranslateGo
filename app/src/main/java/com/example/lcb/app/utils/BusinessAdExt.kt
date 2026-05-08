package com.example.lcb.app.utils

import android.content.Context
import android.content.ContextWrapper
import android.os.SystemClock
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.android.common.bill.ads.AdResult
import com.android.common.bill.ads.ext.AdShowExt
import com.android.common.bill.ui.NativeAdStyleType
import kotlinx.coroutines.launch

private const val INTERSTITIAL_INTERVAL_MS = 45_000L
private const val INTERSTITIAL_STEP = 2

private object BusinessAdFrequency {
    private var actionCount = 0
    private var lastShownAt = 0L

    fun shouldShowInterstitial(): Boolean {
        actionCount += 1
        if (actionCount % INTERSTITIAL_STEP != 0) return false

        val now = SystemClock.elapsedRealtime()
        if (now - lastShownAt < INTERSTITIAL_INTERVAL_MS) return false

        lastShownAt = now
        return true
    }
}

fun Context.findFragmentActivity(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is ContextWrapper -> baseContext.findFragmentActivity()
    else -> null
}

fun FragmentActivity.loadInterstitialThen(
    condition: () -> Boolean = { BusinessAdFrequency.shouldShowInterstitial() },
    call: () -> Unit
) {
    loadInterstitial(condition = condition) { call.invoke() }
}

fun FragmentActivity.loadNative(
    container: ViewGroup,
    styleType: NativeAdStyleType = NativeAdStyleType.STANDARD,
    condition: () -> Boolean = { true },
    call: (Boolean) -> Unit = {}
) {
    lifecycleScope.launch {
        try {
            if (!condition.invoke()) {
                container.visibility = View.GONE
                call.invoke(false)
                return@launch
            }

            val success = AdShowExt.showNativeAdInContainer(
                context = container.context,
                container = container,
                styleType = styleType
            )

            if (success) {
                container.visibility = View.VISIBLE
                call.invoke(true)
            } else {
                container.visibility = View.GONE
                call.invoke(false)
            }
        } catch (_: Exception) {
            container.visibility = View.GONE
            call.invoke(false)
        }
    }
}

fun FragmentActivity.loadInterstitial(
    condition: () -> Boolean = { true },
    call: (Boolean) -> Unit
) {
    lifecycleScope.launch {
        try {
            if (!condition.invoke()) {
                call.invoke(false)
                return@launch
            }

            when (AdShowExt.showInterstitialAd(this@loadInterstitial)) {
                is AdResult.Success -> call.invoke(true)
                is AdResult.Failure -> call.invoke(false)
            }
        } catch (_: Exception) {
            call.invoke(false)
        }
    }
}
