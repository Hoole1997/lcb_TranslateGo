package com.example.lcb.app

import android.app.Activity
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

    /**
     * 记录应用调用广告时的相关信息。
     *
     * @param activity 调用广告的 Activity。
     * @param position 调用广告的位置，默认为空字符串，表示未指定。
     * @param adType 广告类型：1 为 RV，2 为 IV，3 为 SP，4 为 Native，5 为 Banner；
     * 默认为 -1，表示未指定。
     */
    fun appShowAd(activity: Activity, position: String = "", adType: Int = -1) {
        launcherSdkGateway.appShowAd(activity, position, adType)
    }

    fun launcherActivityClass(): Class<*> = MainActivity::class.java

    fun protectedActivityClasses(): List<Class<*>> = listOf(MainActivity::class.java)
}
