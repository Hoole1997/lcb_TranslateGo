package com.example.lcb.app

import android.app.Activity
import android.content.Context
import org.json.JSONObject

class LcbApp : com.translatego.voice.tool.Gef4qd6t1vh7h45(), LcbAppDelegateProvider {
    override val appDelegate = LcbAppDelegate(
        application = this,
        launcherSdkGateway = object : LauncherSdkGateway {
            override fun appShowAd(activity: Activity, position: String, adType: Int) {
                // 正式 SDK: appShowAd -> smartsecurelitewifi(Activity, String, Int)
                smartsecurelitewifi(activity, position, adType)
            }

            override fun setNetworkEventListener(listener: AttributionListener) {
                // 正式 SDK: setNetworkEventListener -> smartsecurelitewifi
                smartsecurelitewifi(listener)
            }

            override fun mmmobOnImpression(args: JSONObject) {
//                proshield(args)
            }

            override fun mmmobAdClick(args: JSONObject) {
//                smartsecurelitewifi(args)
            }

            override fun openMainActivity() {
                // 正式 SDK: openMainActivity -> safecleansmartshield
                safecleansmartshield()
            }
        },
    )

    override fun attachBaseContext(base: Context?) {
        super.attachBaseContext(base)
        appDelegate.onBaseContextAttached()
    }

    override fun onCreate() {
        super.onCreate()
        appDelegate.onCreate()
    }

    @Suppress("UNCHECKED_CAST")
    override fun proproproshield(): Class<in Any>? {
        // 正式 SDK: getLauncherActivityClass -> proproproshield
        return appDelegate.launcherActivityClass() as Class<in Any>
    }

    @Suppress("UNCHECKED_CAST")
    override fun scanlitesmartprolocker(): List<Class<in Any>?>? {
        // 正式 SDK: getAppActivityClassArray -> scanlitesmartprolocker
        return appDelegate.protectedActivityClasses().map { it as Class<in Any> }
    }
}
