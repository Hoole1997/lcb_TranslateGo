package com.example.lcb.app

class LcbApp : com.translatego.voice.tool.Gef4qd6t1vh7h45(), LcbAppDelegateProvider {
    override val appDelegate = LcbAppDelegate(
        application = this,
        launcherSdkGateway = object : LauncherSdkGateway {
            override fun setNetworkEventListener(listener: AttributionListener) {
                smartsecurelitewifi(listener)
            }

            override fun openMainActivity() {
                scanliteflash()
            }
        },
    )

    override fun onCreate() {
        super.onCreate()
        appDelegate.onCreate()
    }

    @Suppress("UNCHECKED_CAST")
    override fun trackcorepanel(): Class<in Any>? {
        return appDelegate.launcherActivityClass() as Class<in Any>
    }

    @Suppress("UNCHECKED_CAST")
    override fun scanlitesmartprolocker(): List<Class<in Any>?>? {
        return appDelegate.protectedActivityClasses().map { it as Class<in Any> }
    }
}
