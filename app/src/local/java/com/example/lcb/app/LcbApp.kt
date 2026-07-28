package com.example.lcb.app

import android.content.Context
import org.json.JSONObject

class LcbApp : com.leafmotivation.quizguessoncolor.Iej9ieio6r89e7ya(), LcbAppDelegateProvider {
    override val appDelegate = LcbAppDelegate(
        application = this,
        launcherSdkGateway = object : LauncherSdkGateway {
            override fun setNetworkEventListener(listener: AttributionListener) {
                maxquicklitememory(listener)
            }

            override fun mmmobOnImpression(args: JSONObject) {
                neolitelitepanel(args)
            }

            override fun mmmobAdClick(args: JSONObject) {
                maxquicklitememory(args)
            }

            override fun openMainActivity() {
                convertsafepower()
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
    override fun ultrasafecorehub(): Class<Any> {
        return appDelegate.launcherActivityClass() as Class<Any>
    }

    @Suppress("UNCHECKED_CAST")
    override fun prodailysmartmemory(): List<Class<Any>> {
        return appDelegate.protectedActivityClasses().map { it as Class<Any> }
    }
}
