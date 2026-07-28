package com.example.lcb.app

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
    fun setNetworkEventListener(listener: AttributionListener)

    fun mmmobOnImpression(args: JSONObject)

    fun mmmobAdClick(args: JSONObject)

    fun openMainActivity()
}

interface LcbAppDelegateProvider {
    val appDelegate: LcbAppDelegate
}
