# Yuedu Reader 修改建议

- 基准代码：commit `fbc15a6a`
- 日期：2027-01-03
- 范围：基于源码静态分析，**未编译、未真机验证**。示例代码合入前需编译和测试。
- 约束：手机竖屏界面保持不变。

优先级：**P0** 修复目标与数据安全；**P1** 明显影响体验；**P2** 长期改进。

---

## 一、折叠屏与平板封面显示（P0）

**原因**：封面高度固定为 `160.dp`，宽度随网格变化。展开态双栏时列表栏较窄却强制 4 列，封面又窄又高；600–840dp 单栏时封面偏方。

**修改**（`LibraryAndDetailScreens.kt`）：在 `LibraryScreen` 开头判断大屏，高度条件用于排除横屏手机。

```kotlin
val window = LocalWindowInfo.current.containerSize
val isLargeScreen = with(LocalDensity.current) {
    window.width.toDp() >= 600.dp && window.height.toDp() >= 480.dp
}
```

在 `BoxWithConstraints` 内替换网格定义：

```kotlin
val bookGridCells = when {
    isLargeScreen -> GridCells.Adaptive(104.dp)
    maxWidth >= 480.dp -> GridCells.Adaptive(148.dp)
    else -> GridCells.Fixed(columns)
}
val coverModifier =
    if (isLargeScreen) Modifier.fillMaxWidth().aspectRatio(0.7f)
    else Modifier.fillMaxWidth().height(160.dp)
```

- `BookGridCard` 增加 `coverModifier` 参数，封面用 `Box(coverModifier.then(coverTransitionMod))`。
- 加载占位框使用同一个 `coverModifier`。
- 补充 `aspectRatio`、`LocalWindowInfo`、`LocalDensity` 的 import。

按计算，360dp 列表栏排 3 列，封面约 101×144dp。

## 二、稳定性与数据安全

### 1. 配置变化被当作退到后台（P0）

折叠、展开、旋转会重建 Activity，当前会触发存盘和同步。

```kotlin
// onCreate
if (savedInstanceState == null) CrashDiagnostics.showPreviousCrashIfPresent(this)
// onStop
if (!isChangingConfigurations) viewModel.onAppBackgrounded()
```

### 2. 加载完成前可能覆盖存档（P0）

增加 `stateLoaded` 标志，`applyRestoredState` 完成后置为 `true`；`persistNow` 和 `schedulePersist` 在此之前直接返回。

### 3. 更换同步账号后书籍可能不上传（P0）

退出同步时清空 `uploadedBookHashes` 和 `deletedRemoteBookHashes`。

### 4. 取消打开书籍可能泄漏文件句柄（P1）

`open()` 的结果在取消时会被丢弃，应在取消路径中关闭已创建的 session。

### 5. 主线程磁盘写入（P1）

`persistNow()` 在主线程序列化并写文件，书籍和摘录多时可能卡顿或 ANR。改为在应用级协程作用域的 IO 线程执行，保留现有的写入序号机制。

### 6. 崩溃诊断持续占用主线程（P1）

内存采样每 30 秒在主线程写一次文件，应用在后台时也不停止。

- 初始化移到 `Application.onCreate`。
- 写文件放到后台线程，进入后台时停止采样。

### 7. 备份范围（P1）

`backup_rules.xml` 和 `data_extraction_rules.xml` 未排除诊断日志和封面缓存。日志可能随云备份离开设备，与“仅本地”的说明不一致。

```xml
<exclude domain="file" path="crash-diagnostics/" />
<exclude domain="file" path="covers/" />
```

两个文件的每个备份节点都要添加。

### 8. 密码保存失败无提示（P1）

`CredentialStore.savePassword` 吞掉了异常。应返回成功与否，失败时提示用户。

## 三、Android 设计与适配

### 1. 状态栏图标对比度（P1）

`enableEdgeToEdge()` 默认跟随系统深浅色。应用内强制深浅色，或阅读主题与系统不同时，状态栏图标可能看不清。

在 `ReaderScreen` 中按实际背景设置：

```kotlin
val view = LocalView.current
val appDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
val barDark =
    if (uiState.controlsVisible || uiState.contentsVisible) appDark else palette.isDark
DisposableEffect(view, barDark, appDark) {
    val controller = view.context.findActivity()?.window
        ?.let { WindowCompat.getInsetsController(it, view) }
    controller?.isAppearanceLightStatusBars = !barDark
    onDispose { controller?.isAppearanceLightStatusBars = !appDark }
}
```

`YueduTheme` 中也应按应用主题设置一次。

### 2. 无障碍（P1）

- 正文用 Canvas 绘制，没有语义信息，TalkBack 读不到内容。给当前页添加 `semantics { text = ... }`，并提供“上一页”“下一页”自定义操作。
- 目录展开按钮从 32dp 增大到至少 48dp。
- 阅读主题圆形选项改用 `selectable`，让读屏能报出选中状态。
- 用系统最大字体检查底部按钮、筛选条和选区菜单。

### 3. 小高度窗口（P1）

详情页头部不可滚动，且包含 240dp 高的封面。横屏手机或分屏时，简介和按钮可能被挤出屏幕。仅在窗口高度小于 480dp 时，让头部与简介一起滚动，按钮固定在底部。

### 4. 系统栏与键盘（P1）

- 平板详情栏为 `isWideCard` 分支添加 `statusBarsPadding()`。
- WebDAV 表单和摘录编辑页添加 `verticalScroll` 与 `imePadding()`。

### 5. 大屏与折叠屏（P2）

- `ListDetailPaneScaffold` 不要写死两栏展开，改由 `rememberListDetailPaneScaffoldNavigator` 和 `directive` 决定，便于避让铰链。
- 阅读双页模式用折叠特征信息把页间距对齐铰链。
- 导航栏与侧边栏可改用 `NavigationSuiteScaffold`；需确认手机外观不变。
- 设置、字体、表单页在宽屏上限制内容宽度并居中。

### 6. 键盘、鼠标与多窗口（P2）

- 支持方向键、PageUp/PageDown、空格翻页，Esc 返回。
- 支持拖放 EPUB 到书库导入。
- 检查焦点顺序和鼠标悬停反馈。

### 7. 用其他应用打开 EPUB（P2）

当前只能在应用内选文件。可在 `MainActivity` 添加：

```xml
<intent-filter>
    <action android:name="android.intent.action.VIEW" />
    <category android:name="android.intent.category.DEFAULT" />
    <data android:scheme="content" android:mimeType="application/epub+zip" />
</intent-filter>
```

同时处理 `onCreate`（仅首次）和 `onNewIntent`，复用现有导入流程，并等状态加载完成后再导入（见第二节第 2 项）。

### 8. 其他界面细节（P2）

- 自定义 Snackbar 计时改为 `SnackbarHost`。
- 硬编码的中文提示移入 `strings.xml`。
- 字号和样式尽量使用 `MaterialTheme.typography`。
- Android 12 及以上可提供动态配色开关，默认保持现有配色。

## 四、可维护性（P2）

- 按书库、阅读、摘录、同步拆分 `ReaderViewModel`。
- 拆分 `ReaderUiState`，缩小重组范围。
- 用 `SavedStateHandle` 保存当前页面和选中书籍。
- 将 `EpubLayoutEngine` 按文本、表格、图片拆分，拆分前先补排版回归测试。
- 需要在退出应用后继续完成的同步和下载改用 WorkManager。
- CI 中运行单元测试、lint 和多尺寸截图测试。
- 用 Macrobenchmark 生成 Baseline Profile，替代手写规则。

## 五、目标版本

- 当前 `targetSdk = 36`，符合 Google Play 自 2026-08-31 起的手机应用要求。
- 升级到 37 后，最小宽度 600dp 以上的屏幕不再允许通过旧开关回避方向和尺寸适配。当前清单未锁定方向，但仍应在升级前完成上述大屏测试。

## 六、建议顺序与验收

1. 第一节封面修复，第二节 1–3 项。
2. 其余 P1。
3. P2，按需分批。

| 场景 | 检查点 |
|---|---|
| 手机竖屏 | 界面与修改前一致 |
| 手机横屏、分屏 | 详情页按钮可见 |
| 折叠屏开合 | 页面和阅读位置保留，不触发多余同步 |
| 600dp、840dp 宽 | 封面比例正常 |
| 平板横屏 | 双栏布局、状态栏避让 |
| 深浅色组合 | 状态栏图标清晰 |
| TalkBack、大字体、外接键盘 | 主要流程可完成 |

## 参考

- [Android 17 忽略方向和尺寸限制](https://developer.android.com/about/versions/17/changes/ff-restrictions-ignored)
- [Google Play 目标 API 级别要求](https://support.google.com/googleplay/android-developer/answer/11926878?hl=en)
- [自适应应用质量指南](https://developer.android.com/docs/quality-guidelines/adaptive-app-quality)
- [使用 Compose 构建自适应应用](https://developer.android.com/develop/ui/compose/build-adaptive-apps)
