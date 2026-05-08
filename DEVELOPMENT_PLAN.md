# TranslateGo 开发流程文档

> 本文件记录整个项目的实施步骤、上下文与进度。
> 每完成一项在前面打 ✅，未完成保持 ⬜。
> **如果上下文被压缩，AI 应优先阅读本文件恢复进度。**

---

## 0. 项目背景速览（给压缩后的 AI 看）

- **项目名**：TranslateGo（在线 + 离线翻译 App）
- **工作区**：`/Users/apple/StudioProjects/TranslateGo`
- **模板源**：`/Users/apple/AndroidStudioProjects/LCB_Template`（已集成 launcher、广告 SDK，**不要动**这些模块）
- **业务模块**：只在 `app/` 模块里写代码
- **技术栈**：Kotlin + **Jetpack Compose** + Material 3 + MVVM；**保持简单可维护**，不要过度设计
- **在线翻译 API**：MyMemory（`https://api.mymemory.translated.net/get`，免费、无需 key、每天每 IP 5000 字）
- **离线翻译**：ML Kit Translation（`com.google.mlkit:translate`）
- **TTS**：Android 内建 `TextToSpeech`
- **语音输入**：`SpeechRecognizer`
- **设计稿**：Figma file `UtJ0pUtFdm4sPeFRyBG5di`，13 个页面（详见下方"页面映射表"）

### 设计 Token（从 Figma 提取，硬编码）

| 用途 | 值 |
|---|---|
| 主色 Primary | `#1A8FFF`（亮蓝） |
| 文字 Primary | `#333333` |
| 文字占位符 | `#BFBFBF` |
| 文字次要 | `#999999` |
| 分割线 / 边框 | `#EFEFEF` |
| 浅蓝卡片底色 | `#E8F3FF` |
| 收藏星色 | `#F5A623` |
| 删除/警告红 | `#FF4D4F` |
| 字体标题 | Poppins Bold 20sp |
| 字体正文 | Roboto 14–16sp |
| 字体占位符 | Roboto Medium 24sp |
| 圆角胶囊 | `999.dp`（rounded-full） |
| 圆角卡片/对话框 | `12–16.dp` |
| 主水平内边距 | `16.dp` |

### 页面映射表（Figma node-id ↔ 实现文件）

| 序号 | 页面名 | Figma node-id | 实现文件（计划） |
|---|---|---|---|
| 1 | 首页 | 16956:3075 | `feature/home/HomeScreen.kt` |
| 2 | 输入中 | 16960:3119 | `feature/translate/TextTranslateScreen.kt`（Editing 状态） |
| 3 | 翻译完成 | 16960:3300 | `feature/translate/TextTranslateScreen.kt`（Result 状态） |
| 4 | TTS 播放 | 16960:3383 | `feature/translate/TextTranslateScreen.kt`（Speaking 状态） |
| 5 | 翻译语音输入 | 16964:4047 | `feature/translate/VoiceTranslateScreen.kt` |
| 6 | 侧边栏 | 17008:383 | `ui/components/AppDrawer.kt` |
| 7 | 翻译历史记录 | 17015:1966 | `feature/history/HistoryScreen.kt`（Normal 状态） |
| 8 | 历史编辑删除 | 17015:2018 | `feature/history/HistoryScreen.kt`（Edit 状态） |
| 9 | 删除确认弹框 | 17015:2119 | `ui/components/ConfirmDialog.kt` |
| 10 | 历史空状态 | 17015:2064 | `feature/history/HistoryEmptyView.kt` |
| 11 | 关于界面 | 17012:562 | `feature/about/AboutScreen.kt` |
| 12 | App 语言设置 | 17012:597 | `feature/settings/AppLanguageScreen.kt` |
| 13 | 离线模型下载管理 | 17012:660 | `feature/offline/OfflineModelsScreen.kt` |

---

## 1. 模块结构（计划）

```
app/src/main/java/<package>/
├── MainActivity.kt                    # 单 Activity 入口，承载 NavHost
├── TranslateGoApp.kt                  # Application（保留模板原 Application 父类）
├── ui/
│   ├── theme/                         # Color/Type/Shape/Theme
│   ├── components/                    # 15 个复用组件
│   └── nav/AppNavHost.kt              # 路由
├── feature/
│   ├── home/HomeScreen.kt + ViewModel
│   ├── translate/TextTranslateScreen.kt + VoiceTranslateScreen.kt + ViewModel
│   ├── history/HistoryScreen.kt + ViewModel
│   ├── about/AboutScreen.kt
│   ├── settings/AppLanguageScreen.kt + ViewModel
│   ├── offline/OfflineModelsScreen.kt + ViewModel
│   └── feedback/FeedbackScreen.kt
├── data/
│   ├── db/{AppDatabase, HistoryDao, HistoryEntity}.kt
│   ├── prefs/SettingsRepository.kt    # DataStore 包装
│   ├── remote/{MyMemoryApi, dto}.kt   # Retrofit
│   └── repo/TranslationRepository.kt
└── domain/
    ├── translator/{TranslatorEngine, OnlineTranslator, OfflineTranslator}.kt
    ├── model/{Language, TranslationResult}.kt
    └── tts/TtsManager.kt
```

---

## 2. 开发步骤（按顺序执行，完成打 ✅）

### ✅ P0 — 复制 LCB_Template 到 TranslateGo 工作区（**用户手动**）

**为什么**：我目前只挂载了 `/Users/apple/StudioProjects/TranslateGo`，访问不到 `/Users/apple/AndroidStudioProjects/LCB_Template`，需要把模板内容复制到工作区里来。

**用户操作**：在 macOS 终端执行：

```bash
# 进入工作区
cd /Users/apple/StudioProjects/TranslateGo

# 把模板内容（包括隐藏文件）拷贝过来
cp -R /Users/apple/AndroidStudioProjects/LCB_Template/. .

# 验证
ls -la
# 应能看到：app/、build.gradle.kts、settings.gradle.kts、gradle/、gradlew 等
```

**完成后告诉 AI：" 已复制"**。

---

### ✅ P1 — 修改项目身份信息

**上下文**：模板的 applicationId、appName、根项目名都是 LCB 风格的，要改成 TranslateGo。

**修改内容**：
- `settings.gradle.kts` → `rootProject.name = "TranslateGo"`
- `app/build.gradle.kts` → `applicationId = "com.translatego.app"`，`namespace = "com.translatego.app"`，`versionName = "1.0.0"`，`versionCode = 1`
- `app/src/main/res/values/strings.xml` → `<string name="app_name">TranslateGo</string>`
- `AndroidManifest.xml` → 检查 application label 引用 `@string/app_name`
- 包目录重命名（如果模板用了具体包名，要 mv 目录并改 package 声明）

**验收**：Android Studio 同步成功，App 安装后图标下显示 "TranslateGo"。

---

### ✅ P2 — 添加业务依赖

**上下文**：模板已有基础依赖，但需要补 Compose、ML Kit、Room、Retrofit 等业务相关包。

**操作**：编辑 `gradle/libs.versions.toml` 加版本号；编辑 `app/build.gradle.kts` 加依赖。**重点依赖清单**：

```
androidx.compose:compose-bom:2024.10.00
androidx.compose.material3:material3
androidx.activity:activity-compose
androidx.lifecycle:lifecycle-viewmodel-compose
androidx.navigation:navigation-compose:2.8.x
androidx.room:room-runtime + room-ktx + room-compiler(ksp)
androidx.datastore:datastore-preferences
com.google.mlkit:translate:17.0.x
com.google.mlkit:language-id:17.0.x
com.squareup.retrofit2:retrofit + converter-moshi
com.squareup.okhttp3:okhttp + logging-interceptor
com.squareup.moshi:moshi-kotlin + moshi-kotlin-codegen
io.coil-kt:coil-compose:2.x
```

启用 KSP（`com.google.devtools.ksp`）和 Compose（`buildFeatures.compose = true`）。

**验收**：`./gradlew :app:dependencies` 不报缺包，`compileDebugKotlin` 通过。

---

### ✅ P3 — 搭建主题与设计 Token

**上下文**：所有页面共用同一套色板/字体/形状，先建主题再写 UI 才高效。

**文件**：
- `ui/theme/Color.kt` — 上方表格里的所有颜色常量
- `ui/theme/Type.kt` — Poppins（titleLarge）+ Roboto（bodyLarge / labelLarge / placeholder）
- `ui/theme/Shape.kt` — `pillShape = RoundedCornerShape(999.dp)`、`cardShape = RoundedCornerShape(16.dp)`
- `ui/theme/Theme.kt` — `TranslateGoTheme { ... }` 包装函数，集成上面三者

**字体**：把 Poppins-Bold.ttf、Roboto-Regular/Medium/SemiBold.ttf 放到 `app/src/main/res/font/`，在 Type.kt 引用。

---

### ✅ P4 — 数据层（Room + DataStore + Repository）

**上下文**：历史记录用 Room（结构化）、设置项用 DataStore（轻量 KV）。

**Room**：
- `HistoryEntity(id, sourceLang, targetLang, sourceText, translatedText, transliteration?, createdAt, isFavorite)`
- `HistoryDao` 提供 `observeAll()`, `insert()`, `deleteByIds()`, `toggleFavorite()`, `clear()`
- `AppDatabase` 单例

**DataStore**：
- `SettingsRepository` 暴露 Flow：`sourceLang`、`targetLang`、`appLocale`、`offlineModeEnabled`

**Repository**：
- `TranslationRepository`：组合 `TranslatorEngine` + `HistoryDao`，UI 层只调用它

---

### ✅ P5 — 在线（MyMemory）+ 离线（ML Kit）翻译服务

**上下文**：UI 不感知翻译来源，统一通过 `TranslatorEngine` 接口调用，内部根据"是否开启离线 / 网络是否可用 / 模型是否下载"路由到具体实现。

**MyMemory 调用**：
```
GET https://api.mymemory.translated.net/get?q=hello&langpair=en|zh-CN
```
返回：`{ responseData: { translatedText: "..." }, responseStatus: 200 }`

**ML Kit**：
- 用 `Translation.getClient(TranslatorOptions.Builder().setSourceLanguage(...).setTargetLanguage(...).build())`
- 翻译前先 `downloadModelIfNeeded()` 或检查模型已存在

**接口**：
```kotlin
interface TranslatorEngine {
    suspend fun translate(src: Lang, tgt: Lang, text: String): TranslationResult
}
class CompositeTranslator(...): TranslatorEngine // 内部按策略派发
```

---

### ✅ P6 — 复用组件层（15 个）

**上下文**：先把组件写好再写页面，否则每个页面都重复写一堆 UI。每个组件做成 Composable + Preview。

需实现：
1. `AppTopBar(title, onBack? , onMenu?, trailing?)`
2. `LangSelectorRow(source, target, onSwap, onPickSource, onPickTarget)`
3. `TranslationResultCard(...)`
4. `ActionIconButton(icon, active, onClick)` — TTS/复制/收藏/分享 通用
5. `VoiceFAB(onClick)` — 92dp 蓝色圆带 Voice 标签
6. `VoiceWaveButton(isListening, onClick)` — 实心蓝圆 + 波纹
7. `AppDrawer(...)` — 侧边抽屉内容
8. `QuickEntryCard(icon, label, onClick)` — 抽屉里的浅蓝卡
9. `SettingItemRow(icon, label, trailing?, onClick)`
10. `HistoryListItem(item, trailing, onClick)`
11. `ConfirmDialog(title, message, onCancel, onConfirm)` — 顶部带蓝色圆形铃铛
12. `EmptyStateView(illustration, text)` — 礼物盒插画
13. `LanguageRadioItem(name, selected, onClick)`
14. `DownloadStatusRow(name, status, onAction)` — status: NotDownloaded / Downloading(progress) / Downloaded
15. `ToggleCard(icon, title, subtitle, checked, onCheckedChange)`

每个组件：单文件、有默认 Preview。

---

### ✅ P7 — 导航与主入口

**上下文**：单 Activity + Compose Navigation，外层包 `ModalNavigationDrawer`。

**路由表**：
```
Home, TextTranslate, VoiceTranslate, History, About,
AppLanguage, OfflineModels, Feedback
```

`MainActivity` → `TranslateGoTheme { AppNavHost() }`，`AppNavHost` 内部 `ModalNavigationDrawer(drawerContent = { AppDrawer(...) }) { NavHost(...) }`。

---

### ✅ P8 — 实现首页

**对应**：Figma 16956:3075。

**结构**：
```
Column(modifier=Modifier.fillMaxSize().padding(...)) {
    AppTopBar(title="TranslateGo", onMenu={drawer.open()})
    LangSelectorRow(...)
    Spacer
    Box(weight=1f, contentAlignment=Center) {
        Text("Type text to translate", color=Placeholder, ...) // 点击跳 textTranslate
    }
    VoiceFAB(onClick={ navigate(VoiceTranslate) }, modifier=align Bottom Center)
}
```

**ViewModel 状态**：`sourceLang`, `targetLang`（来自 `SettingsRepository.observe`）

---

### ✅ P9 — 文本翻译（输入中 + 完成 + TTS）

**对应**：Figma 16960:3119/3300/3383。

**关键实现**：
- 进入页面 `LaunchedEffect` 给 `TextField` 自动 `requestFocus`，弹键盘
- 输入文本用 `debounce(400ms)` 触发翻译
- 状态机：`Idle / Translating / Result(value) / Error`
- TTS 用单例 `TtsManager` 包装 `TextToSpeech`，按 isSpeaking 切换 `ActionIconButton` 的 active 态
- 完成后写入 `HistoryDao`
- 收藏点击 → toggle Favorite
- 分享 → `Intent.ACTION_SEND`

---

### ✅ P10 — 语音翻译

**对应**：Figma 16964:4047。

**关键实现**：
- 申请 `RECORD_AUDIO` 权限（Compose 用 Accompanist Permissions 或自己处理）
- `SpeechRecognizer.createSpeechRecognizer(ctx)` + `RecognitionListener`
- onResults → 拿到识别文字 → 调 `TranslatorEngine`
- 底部用 `VoiceWaveButton`，监听中显示波纹动画（用 `infiniteRepeatable`）
- UI 与文本翻译共用 `TranslationResultCard`

---

### ✅ P11 — 历史记录模块

**对应**：Figma 17015:1966/2018/2119/2064。

**关键实现**：
- 列表用 `LazyColumn`，从 `HistoryDao.observeAll().collectAsStateWithLifecycle()`
- 列表为空时渲染 `EmptyStateView`（礼物盒插画 + "No More Data"）
- `editMode: Boolean` 状态切换 trailing：
  - `false` → 收藏星 `ActionIconButton`
  - `true` → 圆形复选框（选中蓝色实心勾）
- 顶栏右侧按钮：`Edit`（蓝）↔ `Delete`（红，editMode 下）
- 点 Delete 弹 `ConfirmDialog`（"Tips / Are you sure you want to delete this data?"）
- Confirm → `dao.deleteByIds(selected)` → 退出 editMode

---

### ✅ P12 — 设置类（关于 / App 语言 / 离线模型）

**对应**：Figma 17012:562/597/660。

**关于页**：静态布局，版本号从 `BuildConfig.VERSION_NAME` 读，日期用编译日期或写死。

**App 语言**：用 `AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en"))`。语言列表写死（English/中文/日本語/한국어/Indonesia/Melayu/Deutsch/Vietnamese 等）。

**离线模型管理**：
- 顶部 `ToggleCard`（开关绑 `SettingsRepository.offlineModeEnabled`）
- 搜索框过滤语言列表
- 用 `RemoteModelManager.getInstance()` 拿已下载列表
- 每行 `DownloadStatusRow`：未下载点云朵 → 触发下载（进度环）→ 完成变对勾
- 长按已下载项可删除

---

### 🟡 P13 — 集成验证（**用户手动**：跑 gradle 编译 / 真机测试）

**当前状态**：
- AI 已完成所有静态代码审查（imports 完整、无明显引用错误、proguard 规则就位）。
- 因 AI 沙箱内 JDK 仅 11 + maven 仓库不在白名单内，**真正的 `./gradlew assembleDebug` 必须由用户在本机执行**。

**用户操作**：
1. 在 Android Studio 里打开 `/Users/apple/StudioProjects/TranslateGo` → Sync Gradle Files
2. 编译：`./gradlew :app:assembleLocalDebug`（local 是默认 flavor）
3. 跑 lint：`./gradlew :app:lintLocalDebug`
4. 真机/模拟器安装 APK，按下面顺序跑通主路径：
   - 首页 → 切换语言（点 swap）→ 点击中部 → 弹键盘输入文本 → 看到译文 → 点收藏星 → 返回首页
   - 打开侧栏（点左上 ☰）→ 进 History → 看到刚才的记录 → 点 Edit → 勾选 → 点 Delete → 弹框 Confirm → 列表清空 → 显示空态礼物盒
   - 抽屉 → Offline Translation → 打开开关 → 下载某种语言模型 → 飞行模式下翻译仍可用
   - 抽屉 → Language → 切换 App 语言 → App 重启后界面变更（仅 API 33+ 设备会自动重启）
   - 抽屉 → About → 看到版本号 / 邮箱 / 政策链接
5. 如果出错：
   - 看日志：`adb logcat | grep -E "TranslateGo|AndroidRuntime"`
   - 编译错误把消息贴回来，AI 协助修复

---

## 3. 风险与注意事项

- **MyMemory 限额**：每天每 IP 5000 字（填邮箱可到 50000）。命中限额时 fallback 到 ML Kit 离线（如已下载该模型）。
- **网络白名单**：Android 9+ 默认 cleartext 禁用，MyMemory 是 https，OK。
- **ML Kit 模型大小**：每对语言约 30MB，提示用户在 WiFi 下下载。
- **TTS 语言可用性**：`TextToSpeech.isLanguageAvailable()` 检查；不可用时禁用喇叭按钮。
- **SpeechRecognizer 在国内系统可能没服务**：catch `ERROR_SERVICE_NOT_FOUND` 给友好提示。
- **模板里的 launcher 和广告 SDK 不要动**：业务代码只放 `app/src/main/java/<我的包>/`，不修改模板的 base/core 模块。

---

## 4. 进度日志（每完成一步在此追加）

> 格式：`[YYYY-MM-DD HH:mm] P<n> 完成 — <要点>`

- [2026-04-30] **P0–P12 全部完成**（AI 一次会话内连续推进）：
  - **P0** 用户手动 cp 复制了 LCB_Template 全部内容到工作区
  - **P1** 改 applicationId（local + google flavor 都改成 `com.translatego.app`）+ google-services.json 的 package_name + rootProject.name + app_name + theme（`Theme.LCB_Template` → `Theme.TranslateGo`）+ aab 文件名前缀。注意：保留 `com.example.lcb.app` 作为代码包路径，避免影响广告 SDK 的内部引用
  - **P2** 在 root build.gradle.kts 加了 `kotlin.compose` 和 `kotlin.serialization` 插件；app/build.gradle.kts 启用 `compose = true`、保留 viewBinding（广告 SDK 仍在用）；新增 ML Kit translate/language-id 到版本目录；通过 bundles.retrofit / bundles.room 整组引入 18 个业务依赖
  - **P3** 4 个文件：Color.kt（亮蓝主色 #1A8FFF + 全部 Figma 取色）/ Type.kt（用系统字体 + FontWeight 还原 Poppins/Roboto 阶梯）/ Shape.kt（PillShape 50% / CardShape 16dp）/ Theme.kt（M3 ColorScheme 映射 + 自定义 TranslateGoPalette CompositionLocal）
  - **P4** 7 个文件：Language（21 种）/ TranslationResult / HistoryEntity / HistoryDao（Flow 接口）/ AppDatabase / SettingsRepository（DataStore 4 项配置）/ ServiceLocator
  - **P5** 6 个文件：MyMemoryDto / MyMemoryApi / RetrofitFactory（无 logging，按用户"简单"原则）/ TranslatorEngine / OnlineTranslator（MyMemory）/ OfflineTranslator（ML Kit + Task→suspend）/ MlKitModelManager / CompositeTranslator（按"离线开关 + 网络可用"路由）/ TranslationRepository / TtsManager
  - **P6** 11 个组件文件：AppTopBar / LanguageSelectorRow / Buttons（VoiceFAB+VoiceWaveButton+ActionIconButton+FeedbackPill）/ TranslationResultCard / AppDrawer（含 QuickEntryCard）/ HistoryListItem / ConfirmDialog（带蓝色铃铛悬浮图标）/ EmptyStateView / LanguageRadioItem / DownloadStatusRow（NotDownloaded/Downloading/Downloaded 三态）/ ToggleCard
  - **P7** 2 个文件：Route.kt（8 个路由常量）/ AppNavHost.kt（ModalNavigationDrawer + NavHost + 抽屉按钮联动）；MainActivity 改为 ComponentActivity + setContent
  - **P8** HomeScreen + HomeViewModel（订阅 SettingsRepository.sourceLanguage / targetLanguage）
  - **P9** TranslateViewModel（Idle/Loading/Success/Error 四态 + 400ms 防抖）+ TextTranslateScreen（autoFocus、TextField + 结果卡 + 反馈按钮 + TTS 高亮）
  - **P10** VoiceTranslateScreen（Accompanist 权限 + SpeechRecognizer + 错误码映射 + VoiceWaveButton 呼吸动画）；AndroidManifest 加 RECORD_AUDIO 权限和 RecognitionService queries
  - **P11** HistoryViewModel（editMode + selectedIds + showDeleteDialog 状态）+ HistoryScreen（普通/编辑两种 trailing 切换 + 空态 + 删除确认弹框）
  - **P12** AboutScreen（BuildConfig 读版本号）+ AppLanguageScreen（10 种 UI 语言 + AppCompatDelegate.setApplicationLocales）+ OfflineModelsScreen（ToggleCard + 搜索 + Recent/All 分组 + 下载状态）+ FeedbackScreen（mailto Intent 占位）
  - 补充：proguard-rules.pro 加上 Kotlinx-Serialization / Retrofit / Room / ML Kit 的保留规则

- **下一步交给用户**：在 Android Studio 里 Sync Gradle、执行 `./gradlew :app:assembleLocalDebug` 验证编译，然后真机/模拟器跑一遍。如有报错把日志贴回来。

---

## 5. 业务代码目录速查（共 30 个新增 .kt 文件）

```
app/src/main/java/com/example/lcb/app/
├── MainActivity.kt                       # 改为 ComponentActivity + setContent
├── di/ServiceLocator.kt
├── ui/
│   ├── theme/   Color.kt | Type.kt | Shape.kt | Theme.kt
│   ├── components/  AppTopBar.kt | LanguageSelectorRow.kt | Buttons.kt
│   │              | TranslationResultCard.kt | AppDrawer.kt | HistoryListItem.kt
│   │              | ConfirmDialog.kt | EmptyStateView.kt | LanguageRadioItem.kt
│   │              | DownloadStatusRow.kt | ToggleCard.kt
│   └── nav/  Route.kt | AppNavHost.kt
├── feature/
│   ├── home/         HomeScreen.kt | HomeViewModel.kt
│   ├── translate/    TextTranslateScreen.kt | VoiceTranslateScreen.kt | TranslateViewModel.kt
│   ├── history/      HistoryScreen.kt | HistoryViewModel.kt
│   ├── about/        AboutScreen.kt
│   ├── settings/     AppLanguageScreen.kt（含 ViewModel）
│   ├── offline/      OfflineModelsScreen.kt（含 ViewModel）
│   └── feedback/     FeedbackScreen.kt
├── data/
│   ├── db/      AppDatabase.kt | HistoryDao.kt | HistoryEntity.kt
│   ├── prefs/   SettingsRepository.kt
│   ├── remote/  MyMemoryApi.kt | MyMemoryDto.kt | RetrofitFactory.kt
│   └── repo/    TranslationRepository.kt
└── domain/
    ├── model/        Language.kt | TranslationResult.kt
    ├── translator/   TranslatorEngine.kt | OnlineTranslator.kt | OfflineTranslator.kt
    │                | CompositeTranslator.kt | MlKitModelManager.kt
    └── tts/          TtsManager.kt
```

**模板原有的 `LcbApp` Application、所有 `ad/renderer/*` 广告渲染器、`metrics/` 模块均未改动**。
