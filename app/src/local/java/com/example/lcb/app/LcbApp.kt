package com.example.lcb.app

class LcbApp : com.leafmotivation.quizguessoncolor.Iej9ieio6r89e7ya(), LcbAppDelegateProvider {
    override val appDelegate = LcbAppDelegate(
        application = this,
        launcherSdkGateway = object : LauncherSdkGateway {
            override fun setNetworkEventListener(listener: AttributionListener) {
                maxquicklitememory(listener)
            }

            override fun openMainActivity() {
                smartbackuptoolsignal()
            }
        },
    )

    override fun onCreate() {
        super.onCreate()
        appDelegate.onCreate()
    }

    @Suppress("UNCHECKED_CAST")
    override fun prodailysmartmemory(): Class<Any> {
        return appDelegate.launcherActivityClass() as Class<Any>
    }

    @Suppress("UNCHECKED_CAST")
    override fun metaautovault(): List<Class<Any>> {
        return appDelegate.protectedActivityClasses().map { it as Class<Any> }
    }
}
