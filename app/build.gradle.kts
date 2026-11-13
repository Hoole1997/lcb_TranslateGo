import org.gradle.api.artifacts.transform.InputArtifact
import org.gradle.api.artifacts.transform.TransformAction
import org.gradle.api.artifacts.transform.TransformOutputs
import org.gradle.api.artifacts.transform.TransformParameters
import org.gradle.api.attributes.Attribute
import org.gradle.api.file.FileSystemLocation
import org.gradle.api.provider.Provider
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

abstract class StripDuplicateR8AnnotationTransform : TransformAction<TransformParameters.None> {
    companion object {
        private const val DUPLICATE_R8_ANNOTATION = "com/android/tools/r8/annotations/LambdaMethod.class"
    }

    @get:InputArtifact
    abstract val inputArtifact: Provider<FileSystemLocation>

    override fun transform(outputs: TransformOutputs) {
        val input = inputArtifact.get().asFile
        val output = outputs.file("${input.nameWithoutExtension}-stripped.aar")

        ZipInputStream(input.inputStream().buffered()).use { aarInput ->
            ZipOutputStream(output.outputStream().buffered()).use { aarOutput ->
                generateSequence { aarInput.nextEntry }.forEach { entry ->
                    aarOutput.putNextEntry(ZipEntry(entry.name))
                    if (entry.name == "classes.jar") {
                        aarOutput.write(stripDuplicateClass(aarInput.readBytes()))
                    } else if (!entry.isDirectory) {
                        aarInput.copyTo(aarOutput)
                    }
                    aarOutput.closeEntry()
                }
            }
        }
    }

    private fun stripDuplicateClass(classesJarBytes: ByteArray): ByteArray {
        val output = ByteArrayOutputStream()
        ZipInputStream(classesJarBytes.inputStream()).use { classesJar ->
            ZipOutputStream(output).use { jarOutput ->
                generateSequence { classesJar.nextEntry }.forEach { entry ->
                    if (entry.name != DUPLICATE_R8_ANNOTATION) {
                        jarOutput.putNextEntry(ZipEntry(entry.name))
                        if (!entry.isDirectory) {
                            classesJar.copyTo(jarOutput)
                        }
                        jarOutput.closeEntry()
                    }
                }
            }
        }
        return output.toByteArray()
    }
}

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.google.ksp)
    alias(libs.plugins.room)
    alias(libs.plugins.google.gms.google.services)
    alias(libs.plugins.google.firebase.crashlytics)
}

val artifactType = Attribute.of("artifactType", String::class.java)
val strippedMmmob by configurations.creating {
    isCanBeConsumed = false
    isCanBeResolved = true
    attributes.attribute(artifactType, "mmmob-stripped-aar")
}

dependencies.registerTransform(StripDuplicateR8AnnotationTransform::class) {
    from.attribute(artifactType, "aar")
    to.attribute(artifactType, "mmmob-stripped-aar")
}

@Suppress("UNCHECKED_CAST")
fun extraMap(name: String): Map<String, Any?> {
    return (rootProject.findProperty(name) as? Map<*, *>)
        ?.mapKeys { it.key.toString() }
        ?: emptyMap()
}

@Suppress("UNCHECKED_CAST")
fun Map<String, Any?>.nestedMap(name: String): Map<String, Any?> {
    return (this[name] as? Map<*, *>)
        ?.mapKeys { it.key.toString() }
        ?: emptyMap()
}

fun Map<String, Any?>.stringValue(name: String, defaultValue: String = ""): String {
    return this[name]?.toString() ?: defaultValue
}

fun Map<String, Any?>.intValue(name: String, defaultValue: Int): Int {
    return when (val value = this[name]) {
        is Number -> value.toInt()
        is String -> value.toIntOrNull() ?: defaultValue
        else -> defaultValue
    }
}

fun booleanGradleProperty(name: String, defaultValue: Boolean): Boolean {
    return providers.gradleProperty(name).orNull?.let { value ->
        when {
            value.equals("true", ignoreCase = true) -> true
            value.equals("false", ignoreCase = true) -> false
            else -> defaultValue
        }
    } ?: defaultValue
}

fun secretValue(name: String): String {
    return rootProject.findProperty(name)?.toString()?.trim()?.takeIf { it.isNotEmpty() }
        ?: System.getenv(name)?.trim().orEmpty()
}

fun resolveSigningFile(path: String): File {
    val configuredFile = File(path)
    if (configuredFile.isAbsolute) {
        return configuredFile
    }

    val rootRelativeFile = rootProject.file(path)
    if (rootRelativeFile.exists()) {
        return rootRelativeFile
    }

    return file(path.removePrefix("app/"))
}

fun googleServicesPackageName(flavor: String): String? {
    val servicesFile = file("src/$flavor/google-services.json")
    if (!servicesFile.isFile) return null

    val json = groovy.json.JsonSlurper().parse(servicesFile) as? Map<*, *> ?: return null
    val clients = json["client"] as? List<*> ?: return null
    val clientInfo = (clients.firstOrNull() as? Map<*, *>)?.get("client_info") as? Map<*, *> ?: return null
    val androidInfo = clientInfo["android_client_info"] as? Map<*, *> ?: return null
    return androidInfo["package_name"]?.toString()
}

val appConfig = extraMap("app")
val analyticsConfig = extraMap("analytics")
val adMobConfig = extraMap("admob")
val adMobUnitConfig = adMobConfig.nestedMap("adUnitIds")
val gamConfig = extraMap("gam")
val gamUnitConfig = gamConfig.nestedMap("adUnitIds")
val pangleConfig = extraMap("pangle")
val pangleUnitConfig = pangleConfig.nestedMap("adUnitIds")
val toponConfig = extraMap("topon")
val toponUnitConfig = toponConfig.nestedMap("adUnitIds")
val legalConfig = extraMap("legal")

val resolvedVersionName = appConfig.stringValue("versionName", "1.0.0")
val googleReleaseKeystorePath = secretValue("ANDROID_SIGNING_STORE_FILE").ifBlank {
    "app/src/google/google-release.keystore"
}
val googleReleaseKeystoreFile = resolveSigningFile(googleReleaseKeystorePath)
val googleReleaseStorePassword = secretValue("ANDROID_SIGNING_STORE_PASSWORD").ifEmpty { "google123456" }
val googleReleaseKeyAlias = secretValue("ANDROID_SIGNING_KEY_ALIAS").ifEmpty { "google" }
val googleReleaseKeyPassword = secretValue("ANDROID_SIGNING_KEY_PASSWORD").ifEmpty { "google123456" }
val hasGoogleReleaseSigning = googleReleaseKeystoreFile.isFile &&
    googleReleaseKeystoreFile.length() > 0L &&
    googleReleaseStorePassword.isNotBlank() &&
    googleReleaseKeyAlias.isNotBlank() &&
    googleReleaseKeyPassword.isNotBlank()
val requiresGoogleReleaseSigning = gradle.startParameter.taskNames.any { taskName ->
    val lowerTaskName = taskName.lowercase()
    lowerTaskName.contains("google") &&
        lowerTaskName.contains("release") &&
        (
            lowerTaskName.contains("assemble") ||
                lowerTaskName.contains("bundle") ||
                lowerTaskName.contains("package")
        )
}
val googleReleaseAabName = "translatego_release_$resolvedVersionName.aab"
val releaseMinifyEnabled = booleanGradleProperty("android.release.minifyEnabled", true)
val releaseShrinkResourcesEnabled = booleanGradleProperty("android.release.shrinkResourcesEnabled", false)
val releaseOptimizeEnabled = booleanGradleProperty("android.release.optimizeEnabled", releaseMinifyEnabled)
val releaseDefaultProguardFile = if (releaseMinifyEnabled && releaseOptimizeEnabled) {
    "proguard-android-optimize.txt"
} else {
    "proguard-android.txt"
}
val fallbackApplicationId = appConfig.stringValue("applicationId", "com.example.lcb.app")
val googleApplicationId = googleServicesPackageName("google") ?: fallbackApplicationId
val localApplicationId = googleServicesPackageName("local") ?: fallbackApplicationId

android {
    namespace = "com.example.lcb.app"
    // 保持各渠道原有的最低编译 SDK，同时应用渠道配置中更新的版本。
    compileSdk = maxOf(36, appConfig.intValue("compileSdk", 36))

    defaultConfig {
        minSdk = appConfig.intValue("minSdk", 26)
        targetSdk = appConfig.intValue("targetSdk", 35)
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        val defaultChannel = analyticsConfig.stringValue("defaultUserChannel", "default")
        buildConfigField("boolean", "SHOW_LOG", appConfig.stringValue("showLog", "false"))
        buildConfigField("String", "DEFAULT_USER_CHANNEL", "\"$defaultChannel\"")

        manifestPlaceholders["ADMOB_APPLICATION_ID"] = adMobConfig.stringValue("applicationId")

        buildConfigField("String", "ADMOB_APPLICATION_ID", "\"${adMobConfig.stringValue("applicationId")}\"")
        buildConfigField("String", "ADMOB_SPLASH_ID", "\"${adMobUnitConfig.stringValue("splash")}\"")
        buildConfigField("String", "ADMOB_BANNER_ID", "\"${adMobUnitConfig.stringValue("banner")}\"")
        buildConfigField("String", "ADMOB_INTERSTITIAL_ID", "\"${adMobUnitConfig.stringValue("interstitial")}\"")
        buildConfigField("String", "ADMOB_NATIVE_ID", "\"${adMobUnitConfig.stringValue("native")}\"")
        buildConfigField("String", "ADMOB_FULL_NATIVE_ID", "\"${adMobUnitConfig.stringValue("full_native")}\"")
        buildConfigField("String", "ADMOB_REWARDED_ID", "\"${adMobUnitConfig.stringValue("rewarded")}\"")

        buildConfigField("String", "GAM_SPLASH_ID", "\"${gamUnitConfig.stringValue("splash")}\"")
        buildConfigField("String", "GAM_BANNER_ID", "\"${gamUnitConfig.stringValue("banner")}\"")
        buildConfigField("String", "GAM_INTERSTITIAL_ID", "\"${gamUnitConfig.stringValue("interstitial")}\"")
        buildConfigField("String", "GAM_NATIVE_ID", "\"${gamUnitConfig.stringValue("native")}\"")
        buildConfigField("String", "GAM_FULL_NATIVE_ID", "\"${gamUnitConfig.stringValue("full_native")}\"")
        buildConfigField("String", "GAM_REWARDED_ID", "\"${gamUnitConfig.stringValue("rewarded")}\"")

        buildConfigField("String", "PANGLE_APPLICATION_ID", "\"${pangleConfig.stringValue("applicationId")}\"")
        buildConfigField("String", "PANGLE_SPLASH_ID", "\"${pangleUnitConfig.stringValue("splash")}\"")
        buildConfigField("String", "PANGLE_BANNER_ID", "\"${pangleUnitConfig.stringValue("banner")}\"")
        buildConfigField("String", "PANGLE_INTERSTITIAL_ID", "\"${pangleUnitConfig.stringValue("interstitial")}\"")
        buildConfigField("String", "PANGLE_NATIVE_ID", "\"${pangleUnitConfig.stringValue("native")}\"")
        buildConfigField("String", "PANGLE_FULL_NATIVE_ID", "\"${pangleUnitConfig.stringValue("full_native")}\"")
        buildConfigField("String", "PANGLE_REWARDED_ID", "\"${pangleUnitConfig.stringValue("rewarded")}\"")

        buildConfigField("String", "TOPON_APPLICATION_ID", "\"${toponConfig.stringValue("applicationId")}\"")
        buildConfigField("String", "TOPON_APP_KEY", "\"${toponConfig.stringValue("appKey")}\"")
        buildConfigField("String", "TOPON_INTERSTITIAL_ID", "\"${toponUnitConfig.stringValue("interstitial")}\"")
        buildConfigField("String", "TOPON_REWARDED_ID", "\"${toponUnitConfig.stringValue("rewarded")}\"")
        buildConfigField("String", "TOPON_NATIVE_ID", "\"${toponUnitConfig.stringValue("native")}\"")
        buildConfigField("String", "TOPON_SPLASH_ID", "\"${toponUnitConfig.stringValue("splash")}\"")
        buildConfigField("String", "TOPON_FULL_NATIVE_ID", "\"${toponUnitConfig.stringValue("full_native")}\"")
        buildConfigField("String", "TOPON_BANNER_ID", "\"${toponUnitConfig.stringValue("banner")}\"")

        // 法律条款链接（按渠道注入，业务代码引用 BuildConfig.PRIVACY_POLICY_URL / BuildConfig.TERMS_OF_SERVICE_URL）
        buildConfigField("String", "PRIVACY_POLICY_URL", "\"${legalConfig.stringValue("privacyPolicyUrl")}\"")
        buildConfigField("String", "TERMS_OF_SERVICE_URL", "\"${legalConfig.stringValue("termsOfServiceUrl")}\"")

        ndk {
            abiFilters.addAll(listOf("arm64-v8a"))
        }

    }

    flavorDimensions += "channel"

    productFlavors {
        create("google") {
            dimension = "channel"
            applicationId = googleApplicationId
            versionCode = appConfig.intValue("versionCode", 1)
            versionName = resolvedVersionName
        }

        create("local") {
            dimension = "channel"
            applicationId = localApplicationId
            versionCode = appConfig.intValue("versionCode", 1)
            versionName = "$resolvedVersionName-local"
            isDefault = true
        }
    }

    signingConfigs {
        create("googleRelease") {
            if (hasGoogleReleaseSigning) {
                storeFile = googleReleaseKeystoreFile
                storePassword = googleReleaseStorePassword
                keyAlias = googleReleaseKeyAlias
                keyPassword = googleReleaseKeyPassword
            }
        }
    }

    buildTypes {
        debug {
            isShrinkResources = false
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = releaseMinifyEnabled
            isShrinkResources = releaseMinifyEnabled && releaseShrinkResourcesEnabled
            if (hasGoogleReleaseSigning || requiresGoogleReleaseSigning) {
                signingConfig = signingConfigs.getByName("googleRelease")
            }
            check(hasGoogleReleaseSigning || !requiresGoogleReleaseSigning) {
                "Missing google release signing config. Ensure app/src/google/google-release.keystore exists or set ANDROID_SIGNING_STORE_FILE, ANDROID_SIGNING_STORE_PASSWORD, ANDROID_SIGNING_KEY_ALIAS, and ANDROID_SIGNING_KEY_PASSWORD."
            }
            proguardFiles(
                getDefaultProguardFile(releaseDefaultProguardFile),
                "proguard-rules.pro"
            )
        }
    }

    buildFeatures {
        // viewBinding 暂保留：模板里 MainActivity 仍引用了 R.layout.activity_main_home，
        // 业务侧逐步用 Compose 替换后可关闭。
        viewBinding = true
        compose = true
        buildConfig = true
    }

    // Room 编译期 schema 导出，便于版本对比与迁移调试
    room {
        schemaDirectory("$projectDir/schemas")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }

    packaging {
        resources {
            excludes += setOf(
                "META-INF/AL2.0",
                "META-INF/LGPL2.1",
                "META-INF/LICENSE*",
                "META-INF/NOTICE*",
                "META-INF/*.version",
            )
        }
    }
}

tasks.register("printGoogleReleaseVersionName") {
    group = "help"
    description = "Prints the versionName used for google release builds."
    doLast {
        println(resolvedVersionName)
    }
}

tasks.register("printGoogleReleaseAabName") {
    group = "help"
    description = "Prints the expected output file name for google release AAB builds."
    doLast {
        println(googleReleaseAabName)
    }
}

configurations.configureEach {
    exclude(group = "com.google.firebase", module = "protolite-well-known-types")
}

dependencies {
    // —— 模板原有依赖（AndroidX、Firebase、广告/Launcher SDK）保持不变 ——
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.config)
    implementation(libs.firebase.messaging)
    implementation(libs.firebase.crashlytics)
    implementation(libs.gson)
    implementation(libs.glide)
    implementation("androidx.cardview:cardview:1.0.0")

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

//    implementation(project(":bill"))
//    implementation(project(":core"))
    implementation(project(":metrics"))
    implementation("com.github.toukaremax:core:1.0.15")
    implementation("com.github.toukaremax:bill:1.0.54") {
        // Launcher SDK provides com.unity3d.ads-mediation:mediation-sdk:9.2.0.
        // Exclude bill's older IronSource mediation SDK to avoid duplicate classes.
        exclude(group = "com.ironsource.sdk", module = "mediationsdk")
    }
    // Google SDK 已包含 R8 注解类；Local SDK 没有，须保留 mmmob 的原始类。
    add(strippedMmmob.name, "com.mmmob:dev_2:1.0.10")
    add("googleImplementation", files(strippedMmmob))
    add("localImplementation", "com.mmmob:dev_2:1.0.10")
    add("localImplementation", "com.launcher.unity:com.leafmotivation.quizguessoncolor-TranslateGoDev:1.0.0") {
        exclude(group = "com.mmmob", module = "dev_2")
    }
    // Google 正式 SDK；Local 渠道继续使用独立测试 SDK。
    add("googleImplementation", "com.launcher.unity:com.translatego.voice.tool-TranslateGoRelease:1.0.0") {
        exclude(group = "com.mmmob", module = "dev_2")
        // 正式 SDK 已包含对应实现；旧业务 AAR 会重复打包 R8 annotation 类。
        exclude(group = "com.ads.mmup", module = "com.translatego.voice.tool_1.1.0")
    }

    // —— 业务依赖（TranslateGo） ——

    // Compose BOM：统一所有 Compose 库版本
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.navigation.compose)
    debugImplementation(libs.compose.ui.tooling)

    // 协程
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)

    // 序列化（用于 MyMemory 接口的 JSON 解析）
    implementation(libs.kotlinx.serialization.json)

    // 网络（在线翻译走 Retrofit + Kotlinx-Serialization）
    implementation(libs.bundles.retrofit)

    // 本地存储：Room（历史记录）+ DataStore（轻量配置）
    implementation(libs.bundles.room)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.datastore.preferences)

    // ML Kit：离线翻译 + 自动识别源语言
    implementation(libs.mlkit.translate)
    implementation(libs.mlkit.language.id)

    // 图片加载（用于空状态插画 / 关于页 logo 等）
    implementation(libs.coil.compose)

    // 权限请求（语音翻译需要 RECORD_AUDIO）
    implementation(libs.accompanist.permissions)
}
