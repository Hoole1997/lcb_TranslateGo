package com.example.lcb.app

import android.app.Activity
import org.json.JSONObject

typealias AttributionListener = (
    isOrganic: Boolean,
    network: String,
    campaign: String,
    adgroup: String,
    creative: String,
    jsonResponse: String,
) -> Unit

interface LauncherSdkGateway {
    fun appShowAd(activity: Activity, position: String = "", adType: Int = -1)

    fun setNetworkEventListener(listener: AttributionListener)

    fun mmmobOnImpression(args: JSONObject)

    fun mmmobAdClick(args: JSONObject)

    fun openMainActivity()
}

interface LcbAppDelegateProvider {
    val appDelegate: LcbAppDelegate
}
