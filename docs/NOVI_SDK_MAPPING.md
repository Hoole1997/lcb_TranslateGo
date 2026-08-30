# Novi Launcher SDK 接入信息

> 本文档由 `novi-sdk-tool` 自动生成。AI 修改代码时应优先读取同目录的 `novi-sdk.lock.json`。

## 构建信息

- 包名：`com.translatego.voice.tool`
- SDK 分支：`v2.0.3.1`
- SDK 标识：`release`
- Jenkins Build：#1836
- 正式依赖：`com.launcher.unity:com.translatego.voice.tool-release:1.0.6`
- AAR SHA-256：`a1867d8d67e6858e194862dd024674f40df27f0542d0c0f906e9a6fb636ed9b3`
- 映射源码：`app/src/google/java/com/example/lcb/app/LcbApp.kt` (`google`)

## 类映射

| 原类 | 正式 SDK 类 |
|---|---|
| `org.oksp.launcher.App` | `com.translatego.voice.tool.Gef4qd6t1vh7h45` |

## 核心方法映射

| SDK 方法 | 正式 SDK 方法 | AAR 字节码验证 |
|---|---|---|
| `appShowAd` | `smartsecurelitewifi` | 通过 |
| `setNetworkEventListener` | `smartsecurelitewifi` | 通过 |
| `openMainActivity` | `safecleansmartshield` | 通过 |
| `getLauncherActivityClass` | `proproproshield` | 通过 |
| `getAppActivityClassArray` | `scanlitesmartprolocker` | 通过 |

## AI 修改约束

1. 只修改配置指定渠道中的 Launcher Application。
2. `appShowAd` 必须保留 `(Activity, String, Int)` 参数。
3. `setNetworkEventListener` 与 `appShowAd` 可能映射为同名重载，不得合并调用。
4. 修改后必须通过 Local 标识的正式源码编译验证。
5. 编译验证后必须恢复 Google/Official 配置。
