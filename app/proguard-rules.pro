# —— TranslateGo 业务代码相关 ProGuard 规则 ——

# 保留行号信息便于排查崩溃
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Kotlinx Serialization：保留所有 @Serializable 标记的类的字段
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keep,includedescriptorclasses class com.example.lcb.app.**$$serializer { *; }
-keepclassmembers class com.example.lcb.app.** {
    *** Companion;
}
-keepclasseswithmembers class com.example.lcb.app.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Retrofit + OkHttp
-keepattributes Signature,Exceptions
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement
-dontwarn org.conscrypt.ConscryptHostnameVerifier

# PGL native code resolves gRPC classes and member descriptors through JNI.
-keep class io.grpc.** { *; }

# Room：编译期已生成实现，保留实体即可
-keep class com.example.lcb.app.data.db.** { *; }

# ML Kit Translation
-keep class com.google.mlkit.** { *; }
-keep class com.google.android.gms.tasks.** { *; }

# Compose 已被 Android Gradle Plugin 自动配置；保留默认即可
