package com.example.lcb.app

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

    fun openMainActivity()
}

interface LcbAppDelegateProvider {
    val appDelegate: LcbAppDelegate
}
