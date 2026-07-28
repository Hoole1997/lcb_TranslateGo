package com.example.lcb.app

import android.app.Application
import com.android.common.bill.ads.log.AdLogger
import com.blankj.utilcode.util.LogUtils
import com.example.lcb.app.ad.LcbAdInitializer
import net.corekit.core.log.CoreLogger
import net.corekit.metrics.adjust.AdjustTracker
import net.corekit.metrics.log.MetricsLogger

class LcbAppDelegate(
    private val application: Application,
    private val launcherSdkGateway: LauncherSdkGateway,
) {
    fun onBaseContextAttached() {
        CoreLogger.setLogEnabled(BuildConfig.SHOW_LOG)
        AdLogger.setLogEnabled(BuildConfig.SHOW_LOG)
        MetricsLogger.enableLog(BuildConfig.SHOW_LOG)
    }

    fun onCreate() {
        LcbAdInitializer.initialize(application, launcherSdkGateway)
        launcherSdkGateway.setNetworkEventListener { isOrganic, network, campaign, adgroup, creative, jsonResponse ->
            AdjustTracker.init(
                context = application.applicationContext,
                network = network,
                campaign = campaign,
                adgroup = adgroup,
                creative = creative,
                jsonResponse = jsonResponse,
            )
            LogUtils.i(
                "onCreate: isOrganic = $isOrganic , network = $network , campaign = $campaign , " +
                    "adgroup = $adgroup , creative = $creative , jsonResponse = $jsonResponse",
            )
        }
    }

    fun openMainActivity() {
        launcherSdkGateway.openMainActivity()
    }

    fun launcherActivityClass(): Class<*> = MainActivity::class.java

    fun protectedActivityClasses(): List<Class<*>> = listOf(MainActivity::class.java)
}
