// 顶级 build 文件：在这里登记所有子模块会用到的插件（apply false）。
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.room) apply false
    alias(libs.plugins.google.ksp) apply false
    alias(libs.plugins.google.gms.google.services) apply false
    alias(libs.plugins.google.firebase.crashlytics) apply false
}

val taskNames = gradle.startParameter.taskNames
val configFile = when {
    taskNames.any { it.lowercase().contains("google") } -> file("scripts/official.gradle")
    taskNames.any { it.lowercase().contains("local") } -> file("scripts/internal.gradle")
    else -> file("scripts/internal.gradle")
}
apply(from = configFile)
