# EPUB 阅读器开发约定

2026年12月29日 · @Aibert

## 范围与已定事项

本项目先用 Compose 完成全部界面，再接业务逻辑；阅读引擎自研，不使用 Readium。界面以[设计画板](https://claude.ai/artifact/6G3HabuHc7pMQXUtoFRaVs)为准。本文与此前开发规范冲突时，以本文为准。

- 只做 Android，只读 EPUB，界面首发简体中文。
- Material 3 设计，适配手机、折叠屏和平板。
- 书页不出现高亮、划线等任何标记。
- 想法以原文摘录为主，个人想法可不填。
- 书库“全部、在读、未读、已读”只含本机图书；云端图书在“未下载”里，按需下载。
- 同步以 OneDrive 为主，WebDAV 暂留为“其他网盘”。

## 技术栈与版本

版本取 2026-12-29 查到的最新稳定版，只有 Kotlin 例外：最新是 2.5.0，但 [Hilt 读不了它的元数据](https://github.com/google/dagger/issues/5415)，先锁 2.4.21。“官方”指 Google 或 Jetpack 提供并推荐，见 [Android 架构建议](https://developer.android.com/topic/architecture/recommendations)。

| 用途 | 选型 | 版本 | 来源 |
| --- | --- | --- | --- |
| 语言 | Kotlin，JDK 17 | [2.4.21](https://kotlinlang.org/docs/releases.html) | 官方 |
| 构建 | Android Gradle Plugin | [9.5.3](https://developer.android.com/build/releases/agp-9-5-0-release-notes) | 官方 |
| 构建 | Gradle | [9.9.4](https://gradle.org/releases/) | 第三方 |
| 注解处理 | KSP | [2.3.16](https://github.com/google/ksp/releases/tag/2.3.16) | 官方 |
| 系统版本 | minSdk 26，compileSdk 与 targetSdk 37 | Android 17 | 官方 |
| 界面 | Compose BOM（Compose 1.13.1） | [2026.12.00](https://developer.android.com/develop/ui/compose/bom/bom-mapping) | 官方 |
| 组件 | Compose Material 3 | [1.5.0](https://developer.android.com/jetpack/androidx/releases/compose-material3) | 官方 |
| 大屏 | Material 3 Adaptive | [1.3.0](https://developer.android.com/jetpack/androidx/versions) | 官方 |
| 导航 | Navigation 3 | 1.2.2 | 官方 |
| 基础 | Activity / Lifecycle / core-ktx | 1.13.1 / 2.11.1 / 1.20.0 | 官方 |
| 依赖注入 | Hilt（Dagger）/ androidx.hilt | [2.61](https://github.com/google/dagger/releases) / 1.4.0 | 官方 |
| 数据库 | Room 3 / sqlite-bundled | 3.0.3 / 2.7.1 | 官方 |
| 设置存储 | DataStore | 1.3.0 | 官方 |
| 后台任务 | WorkManager | 2.12.0 | 官方 |
| 听书 | 系统 TextToSpeech + Media3 session | 1.11.2 | 官方 |
| 异步 | kotlinx.coroutines | [1.11.0](https://github.com/Kotlin/kotlinx.coroutines/releases) | 第三方 |
| 序列化 | kotlinx.serialization | [1.13.0](https://whatsnew.fyi/product/kotlinx-serialization) | 第三方 |
| 网络 | OkHttp | [5.5.1](https://lysine.dev/okhttp/changelogs/changelog/) | 第三方 |
| 图片 | Coil（只加载本地封面） | [3.6.3](https://github.com/coil-kt/coil/releases) | 第三方 |
| OneDrive 登录 | MSAL | [8.7.1](https://mvnrepository.com/artifact/com.microsoft.identity.client/msal) | 第三方 |

- 版本统一写在 `gradle/libs.versions.toml`，禁止 `+` 和 `latest`。
- 表外的运行时依赖，须经评审才能加入。
- AGP 9 内置 Kotlin，不再应用 `org.jetbrains.kotlin.android` 插件。
- 这套版本组合还没有实际构建过。第一步先搭空工程验证。
- Google Play 从 [2027 年 8 月起要求 target API 37](https://developer.android.com/blog/posts/google-play-adaptive-quality-standards)，2027 年 4 月起检查大屏适配。

## 架构与模块

单一 Activity，分层加单向数据流，本地数据库是唯一数据源。依赖只能从上往下。

| 模块 | 职责 | 可依赖 |
| --- | --- | --- |
| `:app` | 入口、导航、依赖装配 | 全部 |
| `:feature:library` `reader` `notes` `settings` | 界面与 ViewModel | 仅 core |
| `:core:designsystem` | 主题、通用组件 | 无 |
| `:core:model` | 纯 Kotlin 数据类型 | 无 |
| `:core:data` | 仓库接口与实现 | database、datastore、model |
| `:core:database` `:core:datastore` | Room、DataStore、凭据加密 | model |
| `:core:sync` | OneDrive、WebDAV、合并规则 | data、model |
| `:core:engine-api` | 阅读引擎接口 | model |
| `:core:engine` | 自研引擎实现 | engine-api |
| `:core:tts` | 朗读服务 | data、engine-api |

- feature 之间不互相依赖，跨功能跳转经 `:app` 传回调。
- `:core:engine` 只由 `:app` 装配，其他模块只认接口。
- ViewModel 只暴露一个 `StateFlow<UiState>`，不持有 Context 或 View。
- 界面用 `collectAsStateWithLifecycle` 收集状态。

## 自研阅读引擎接口

界面和听书只依赖 `:core:engine-api`。引擎做好之前用假实现，接入时界面不改。

```kotlin
interface ReaderEngine {
    suspend fun open(bookFile: File): OpenResult      // 成功、损坏、受 DRM 保护
}

interface BookSession : AutoCloseable {
    val toc: List<TocItem>
    val position: StateFlow<ReadingPosition>          // 位置、进度、章节名、页码
    val selection: StateFlow<TextSelection?>          // 选中文字与屏幕坐标

    fun goTo(locator: Locator)
    fun nextPage()
    fun previousPage()
    fun apply(preferences: ReaderPreferences)         // 主题、字体、字号、行距、翻页方式
    fun clearSelection()
    fun sentences(from: Locator): Flow<Sentence>      // 供听书使用

    @Composable fun Content(modifier: Modifier, onCenterTap: () -> Unit)
}
```

- `Locator` 可序列化，改字号或换设备后仍指向同一段文字。同步只存它。
- 引擎负责分页、滚动、大屏双页、翻页手势和长按选字。
- 选取工具条和面板由界面层画，引擎屏蔽系统选取菜单。
- 引擎不提供任何高亮或划线接口。
- 书内脚本不执行，远程资源不加载。

## 先写界面的规则

第一阶段只写主题、数据类型、各屏界面和导航演示，不写数据库、同步、引擎和听书服务。

1. 每屏是无状态函数 `XxxScreen(uiState, actions, modifier)`。以后只新增 `XxxRoute` 和 ViewModel。
2. `uiState` 不可变。加载、空、错误、有内容用密封类型表达。
3. 用户操作全部经回调传出。界面不做业务判断，不直接跳转。
4. 界面内部只保存面板开合、输入中文字这类状态。
5. 示例数据只放预览和 debug 源码。不用 TODO 占位。
6. 文件选择、分享、翻译、网盘登录、通知控制只留回调。
7. 颜色、字号、形状取自 `MaterialTheme`，文字放 `strings.xml`。
8. 图标按钮有 `contentDescription`，触控区域至少 48 dp。

宽度小于 600 dp 用底部导航栏，600–839 dp 用侧边导航轨，840 dp 及以上双栏，阅读为双页。

每屏完成标准：四种状态及手机、平板、深色、200% 字体的预览齐全，并与画板逐屏核对。开工顺序：主题与组件、书库与详情、阅读与面板、想法、设置与同步、听书、大屏。

## 待确认事项

- [ ] 引擎用哪种排版方式：WebView 渲染，还是自己用原生文本排版。接口对两者都适用，但工作量差别很大。
- [ ] WebDAV 是否保留。去掉可以少一套同步实现。
- [ ] OneDrive 需要先在 Microsoft Entra 注册应用，只申请应用文件夹权限 [`Files.ReadWrite.AppFolder`](https://learn.microsoft.com/en-us/graph/onedrive-sharepoint-appfolder)。谁来注册？
- [ ] 正式包名（applicationId）。
- [ ] Hilt 支持 Kotlin 2.5.0 后再升级。
