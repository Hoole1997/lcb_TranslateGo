import java.util.Properties

pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

val buildConfigFile = file("build.config.properties")
val buildConfig = Properties()
if (buildConfigFile.exists()) {
    buildConfig.load(buildConfigFile.inputStream())
}
val remaxSdkToken = System.getenv("REMAX_SDK_TOKEN")
    ?: buildConfig.getProperty("REMAX_SDK_TOKEN")

dependencyResolutionManagement {
    val localProperties = Properties().apply {
        val localPropertiesFile = rootDir.resolve("local.properties")
        if (localPropertiesFile.exists()) {
            localPropertiesFile.inputStream().use(::load)
        }
    }
    // 两个内部 Maven 地址使用相同的账户，凭据只从本机配置或环境读取。
    val repositoryUser = localProperties.getProperty("appPlatMavenUser")
        ?: System.getenv("APP_PLAT_MAVEN_USER")
    val repositoryPassword = localProperties.getProperty("appPlatMavenPassword")
        ?: System.getenv("APP_PLAT_MAVEN_PASSWORD")
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        // 可选的本地 SDK 缓存用于网络不稳定时构建，不影响其他依赖和版本。
        localProperties.getProperty("launcherLocalMavenDir")?.takeIf { it.isNotBlank() }?.let { path ->
            maven(rootDir.resolve(path)) {
                content {
                    includeVersion("com.launcher.unity", "com.leafmotivation.quizguessoncolor-TranslateGoDev", "1.0.0")
                }
            }
        }
        google()
        mavenCentral()
        maven("https://jitpack.io")
        maven("https://artifact.bytedance.com/repository/pangle/")
        maven("https://repo.itextsupport.com/android")
        // Chartboost 的 SDK 和 OM SDK 通过各自的官方仓库解析。
        maven("https://cboost.jfrog.io/artifactory/chartboost-ads") {
            content {
                includeModule("com.chartboost", "chartboost-sdk")
                includeModule("com.iab.omid.library", "chartboost-omsdk-android")
            }
        }
        maven("https://cboost.jfrog.io/artifactory/chartboost-core") {
            content { includeModule("com.chartboost", "chartboost-core-sdk") }
        }
        maven("https://cboost.jfrog.io/artifactory/chartboost-mediation") {
            content {
                includeModule("com.chartboost", "chartboost-mediation-sdk")
                includeModule("com.chartboost", "chartboost-mediation-adapter-chartboost")
            }
        }
        maven("https://repo.dgtverse.cn/repository/maven-public/") {
            if (!repositoryUser.isNullOrBlank() && !repositoryPassword.isNullOrBlank()) {
                credentials {
                    username = repositoryUser
                    password = repositoryPassword
                }
            }
            content {
                excludeGroup("com.chartboost")
                excludeModule("com.iab.omid.library", "chartboost-omsdk-android")
            }
        }
        maven("https://dl-maven-android.mintegral.com/repository/mbridge_android_sdk_oversea")
        maven("https://android-sdk.is.com/")
        maven("https://jfrog.anythinktech.com/artifactory/overseas_sdk")
        maven("https://artifacts.applovin.com/android") {
            content {
                // AppLovin 仓库对其他厂商的请求会返回 403。
                includeGroupByRegex("com\\.applovin(\\..*)?")
            }
        }
        maven {
            url = uri("https://maven.pkg.github.com/toukaRemax/remax_sdk")
            credentials {
                username = buildConfig.getProperty("github.user")
                    ?: System.getenv("GH_PACKAGES_USER")
                    ?: System.getenv("GITHUB_ACTOR")
                    ?: "toukaRemax"
                password = buildConfig.getProperty("github.token")
                    ?: System.getenv("GH_PACKAGES_TOKEN")
                    ?: System.getenv("GITHUB_TOKEN")
                    ?: remaxSdkToken
            }
        }
        maven {
            url = uri("https://maven.app-plat.com/repository/maven-public")
            // 只查询两个 Launcher SDK，以及 Local SDK 必需的定制 Firebase Config。
            content {
                includeModule("com.launcher.unity", "com.leafmotivation.quizguessoncolor-TranslateGoDev")
                includeModule("com.launcher.unity", "com.translatego.voice.tool-TranslateGoRelease")
                includeVersion("com.google.firebase", "firebase-config", "23.0.1.1-novi.6")
            }
            if (!repositoryUser.isNullOrBlank() && !repositoryPassword.isNullOrBlank()) {
                credentials {
                    username = repositoryUser
                    password = repositoryPassword
                }
            }
        }
    }
}

rootProject.name = "TranslateGo"
include(":app")
//include(":bill")
//include(":core")
include(":metrics")
