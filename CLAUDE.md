# AppMarket Material 设计与开发规范

Android 应用商店客户端，包名根路径为 `top.app.market`。业务与数据层保留 Kotlin Multiplatform（`domain` / `data`），UI 全部位于 `:app:android`，基于 **Jetpack Compose + Material 3 Expressive**（不含 COUI）。

项目架构、模块边界与安装管线说明见 [ARCHITECTURE.md](ARCHITECTURE.md)。

---

## 一、模块与 UI 边界

- `:domain`、`:data`：领域模型、Repository 接口与实现、13 个应用源协议、安装与增量更新管线，均不依赖任何 UI 框架。
- `:app:shared`：全部 ViewModel、Koin 装配、Compose Resources 多语言字符串、`UiPlatform` 契约与应用壳平台实现。
- `:app:android`：`MainActivity`、`MarketApplication`、Android 安装服务与全部 Compose UI（`app/android/src/main/kotlin/top/app/market/ui/`）。
- **禁止**在 UI 代码中引入 `io.github.suqi8.coui.*` 或仅桌面可用的 Compose API。新增 UI 组件优先使用 `androidx.compose.material3.*`。
- 页面通过 Koin 获取 ViewModel，状态一律 `collectAsStateWithLifecycle()`；不要在 Composable 中直接调用 Repository 或持久化 API。
- 所有用户可见文案必须来自 `app/shared/src/commonMain/composeResources/values*/strings.xml`（`values`、`values-zh`、`values-zh-rTW`、`values-zh-rHK` 四份同步），使用 `stringResource(Res.string.xxx)`；日志英文、注释中文。

## 二、Material 3 Expressive 规范

- **主题**：统一使用 `ui/Theme.kt` 的 `MarketTheme`，基于 `MaterialExpressiveTheme`，动态取色（Android 12+ `dynamicLightColorScheme` / `dynamicDarkColorScheme`），并支持内置配色与自定义主色。不要自行创建第二套 `MaterialTheme`。
- **形状**：优先使用 `MaterialTheme.shapes` 与 M3 Expressive 形状（`extraSmall` ~ `extraLarge`）；大卡片使用 `large`，弹窗/面板使用 `extraLarge`。M3E 车削式形状（`MaterialShapes`）可用于头像、装饰与 Hero 容器。
- **Typography**：大标题使用 `displaySmall` / `headlineMedium`，页面标题 `headlineMedium`，子标题 `titleLarge` / `titleMedium`，正文 `bodyLarge` / `bodyMedium`，徽标 `labelLarge` / `labelMedium`。M3E 组件中优先使用对应的 `*Emphasized` 字体样式（如 `headlineSmallEmphasized`、`titleMediumEmphasized`、`labelLargeEmphasized`），并配合 `@OptIn(ExperimentalMaterial3ExpressiveApi::class)`。
- **组件**：
  - 顶栏：`MarketTopBar`（基于 `CenterAlignedTopAppBar` / `TopAppBar`）或沉浸式页面自定义大标题；搜索使用 Material3 `SearchBar` / `TextField`。
  - 按钮：`Button`、`FilledTonalButton`、`OutlinedButton`、`TextButton`、`FilledIconButton` / `FilledTonalIconButton`，优先 Expressive 的 `ButtonGroup` / `SplitButton` 用于多操作场景。
  - 选择：`FilterChip` / `AssistChip` / `InputChip` 用于来源筛选与快捷操作；`Switch`、`RadioButton`、`Slider` 用于设置。
  - 卡片：`Card` / `ElevatedCard` / `OutlinedCard`，圆角取自主题形状，不散写大数字。
  - 导航：窄屏使用 `ShortNavigationBar`（Material3 Expressive），宽屏使用 `WideNavigationRail`（`WideNavigationRailState`）；主 Tab 为 今日 / 应用 / 更新 / 搜索 / 设置。
  - 列表：列表项使用 `ListItem` 或统一封装的 `AppListRow`；空态、加载态使用 `Components.kt` 的 `MarketEmptyState` / `MarketLoadingBox`。
  - 弹窗：使用 `AlertDialog` / `ModalBottomSheet`，禁止再使用 COUI 的 Overlay 体系。
- **布局**：
  - 主内容使用 `MarketContentFrame` 居中并限制最大宽度（1120dp），宽屏留白由外层 `Box` 处理。
  - 页面水平边距推荐 20dp，卡片/区块间距推荐 12dp～16dp，页面底部留白 24dp～32dp。
  - 大屏使用 `LazyVerticalGrid` 自适应列数（`GridCells.Adaptive(minSize)`），窄屏使用单列 `LazyColumn`。
- **导航与过渡**：
  - 应用内页面栈统一使用 `MarketNavigation.kt` 的 `rememberMarketNavState` + `MarketNavHost`；禁止再新增 `BackHandler` / `onBackPressed` 绕过系统预测式返回。
  - 系统返回手势的进度直接由 `SeekableTransitionState` 驱动；不要在页面或根容器内自行保存进度、绘制上一层背景或覆写动画。
  - 应用详情必须在独立 `AppDetailActivity` 中打开（由 `MarketApplication` 配置 `ActivityEmbedding` 分屏）；主 Activity 内的页面跳转通过 `nav.push` / `nav.pop`。
  - 列表到详情的共享视觉元素使用 `marketSharedBounds(key)`（当前用于今日文章封面）；新增共享元素时两端必须使用同一 key，并在两端保留稳定的 `AsyncImage`。
- **动效**：优先使用 M3E 物理动效（`MaterialTheme.motionScheme`、`animateContentSize`、`AnimatedVisibility`、`Crossfade`）；避免自制高开销实时模糊。禁止引入第三方特效 UI 库替代原生组件。
- **图标**：使用 `material-icons-extended`，语义图标与 Material Symbols / M3 规范一致；返回图标注意 RTL 镜像（`Icons.AutoMirrored.Filled.ArrowBack`）。
- **AMOLED**：深色纯黑仅在主题层覆盖 `background` / `surface` / 导航栏容器颜色；卡片与弹窗保持 Material 色彩层次，禁止手动把弹窗背景改死黑。

## 三、状态、交互与质量

- 轻量反馈统一通过 `uiPlatform.showToast(message)`；下载/安装操作复用 ViewModel 的 Action 入口，禁止在 UI 中直接启动安装器。
- 详情页加载通过 `AppDetailViewModel`；列表预加载由 `AppDetailPreloadManager` 驱动，不要自行发起网络请求。
- 安装进度、下载阶段以 `DownloadState` / `DownloadPhase` 为准；UI 展示必须覆盖 Idle、Queued、Running（带进度）、Paused、Verifying、Completed、Failed 等状态。
- 所有可点击元素需要可读的 `contentDescription` 或文本标签；大屏触控目标不小于 48dp。
- 新增/修改 UI 后至少运行：

```bash
./gradlew :app:shared:compileAndroidMain :app:android:compileDebugKotlin :app:android:assembleDebug
```

Windows 使用 `gradlew.bat`；产物位于 `app/android/build/outputs/apk/debug/`。发布前再执行 `:app:android:assembleRelease` 并在真机验证。

## 四、已知约定

- 包名 `top.nkbe.appmarket`，`compileSdk = 37`，`minSdk = 28`，字节码目标 Java 21。
- 版本名/版本码来自 Git（`buildSrc`），发布前确保 tag 与版本规则匹配。
- 上游为 [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket)；本仓库为 Material 3 Expressive 重制分支。
