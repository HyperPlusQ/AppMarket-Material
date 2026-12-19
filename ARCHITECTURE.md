# AppMarket Material 架构设计文档

AppMarket Material 采用 **Clean Architecture + Kotlin Multiplatform 数据/业务层 + Android 原生 UI** 分层架构，依赖方向严格单向收敛至 `domain`：

```text
app:android ---> app:shared ---> domain
     \---------> data ---------> domain
```

---

## 1. 模块划分

| 模块 | 职责与边界 |
| :--- | :--- |
| `:domain` | 纯平台无关的领域模型（`AppSource`、`SourceCapabilities`、`MarketAppInfo`、`AppDetail`、`MarketLink`、`InstallerMode`、`InstallerFallbackMode`、`InstallerAttributionMode`、`ThemeColor*` 等）、策略解析器（如 `InstallerFallbackResolver`）与 Repository 契约。不依赖 Android、Compose、Ktor、DataStore 或 Koin。 |
| `:data` | Repository 实现、本地持久化（DataStore Preferences + 文件缓存）、13 个应用源协议适配、纯客户端增量补丁合成引擎，以及 Android / Desktop 平台实现。通过 `dataModules` 暴露 Koin 装配图。 |
| `:app:shared` | 全部 ViewModel、Koin 装配、Compose Resources 多语言资源、图片/分享/权限等 `UiPlatform` 契约，以及 Android/JVM 平台实现；不包含业务 UI。 |
| `:app:android` | Android `Application` / `MainActivity`、Manifest 商店链接 Intent Filter、前台安装服务（`InstallForegroundService`）、安装结果广播接收器、Android Koin 组合根，以及全部 Jetpack Compose + Material 3 Expressive UI（`ui/` 包）。 |

---

## 2. 依赖注入（Koin）

- 所有有状态服务与 Repository 均通过构造器注入由 Koin 管理。
- 应用入口（`app:android`）仅注册平台原生依赖（如 Android `Context`），再依次加载 `dataModules`、`uiPlatformModule` 与 `viewModelModule`。
- 跨页面共享的状态（如 `AppUpdateViewModel`、主标签页各 ViewModel）由根组合层（`ui/MarketApp.kt`）统一持有并向下透传，子页面通过导航回调切换，避免重复创建独立实例。

---

## 3. 多应用源体系（13 源）

`AppSource` 配合 `SourceCapabilities` 声明每个来源的能力矩阵（搜索/详情、更新检查、增量补丁、今日精选、原生分区、评论、同开发者应用、过滤净化、后台预加载）：

- **国内厂商与综合源**：Xiaomi、vivo、OPPO、Huawei、Honor、Samsung、Tencent（应用宝）、Wandoujia（豌豆荚）、TapTap、7723、CoolApk（酷安）。
- **开源与海外源**：F-Droid（支持 NJU / TUNA / Official 镜像切换与索引 SHA-256 校验）、Google Play（实验性，通过 Aurora 镜像 API 获取匿名会话并支持 Split APK 下载）。
- **通用能力聚合**：
  - **历史版本**：全来源详情页统一提供「历史版本」入口，非豌豆荚来源按包名自动匹配豌豆荚历史版本库。
  - **商店链接识别**：`MarketLinkParser` 统一解析 `appmarket://`、`coolmarket://`、`mimarket://`、`taptap://` 等 Scheme 及主流商店网页链接，并联网展开华为短链（`url.cloud.huawei.com`）。
  - **详情预加载**：列表可见项通过 `AppDetailPreloadManager` 做有界后台预取，结合列表占位数据即时进入详情页。
  - **应用内更新**：`AppUpdateRepository` 请求本仓库 `HyperPlusQ/AppMarket-Material` 的 GitHub Releases API 比较版本，区分网络/限流异常与「已是最新」；设置页手动检查，发现新版本后弹窗展示更新说明，并通过浏览器下载 Release 中的 APK。

---

## 4. 更新发现机制

- 默认更新源（小米）在一次 `/apm/updateinfo/v2` 批量请求中携带所有真实已安装应用及 `com.miui.core` 标记；若设备本身暴露该包则保留真实元数据，否则附加 `com.miui.core@0` 以触发服务端 `miuiApp` 匹配而不伪造已装版本，并保证所有并行字段索引严格对齐。
- 响应回传后会与本机真实已安装应用映射表对账，合成标记或未安装应用绝不会出现在更新列表中；`listApp` 与 `miuiApp` 一并解析，系统应用显隐交由 UI 偏好控制。
- F-Droid 与应用宝在本地索引或签名维度校验更新，仅推荐与本机已装包签名一致的版本。

---

## 5. Android 安装与增量补丁管线

安装管线仅存在于 Android 端；`domain.repository.InstallRepository` 定义平台无关的请求与事件契约，`data/androidMain` 负责完整执行链路，Desktop 端不注册安装器实现：

- **安装后端**：
  - `STANDARD`：系统原生 `PackageInstaller` 会话与确认界面（支持配置 `requireUserAction` 与自动拉起确认页）。
  - `SHIZUKU`：通过 [Shizuku](https://github.com/HSSkyBoy/Shizuku) Binder 免 Root 静默安装。
  - `ROOT`：通过 `RootBinderBridge` 调用 `su` 特权静默安装；检测 `su` 提前退出时立即快速失败，避免阻塞等待超时。
  - `THIRD_PARTY`：将安装包发布至系统 `Download`（MediaStore）后显式交接给指定第三方安装器。
- **特权安装器自动回退**：由领域层 `InstallerFallbackResolver` 决策；当 Shizuku 未连接/授权被拒或 Root 权限失效时，按用户策略（`STANDARD` / `THIRD_PARTY` / `NONE`）临时回退执行，不覆盖已保存的主安装方式；回退第三方安装器时直接复用已暂存 APK，且确认超时时间随实际生效模式动态切换。
- **安装器来源归因伪装**：特权模式支持向系统声明来源包名（`AUTO_BY_SOURCE` / `GOOGLE_PLAY` / `CUSTOM` / `NONE`）。
- **纯客户端增量更新**：`data/jvmMain/kotlin/top/app/market/patch/` 内置 `HDiffCore`、`OppoDeltaPatchEngine`、`VcdiffPatchEngine`、`JojoPatchEngine` 与 `ZstdPure` 还原引擎。单 APK 增量请求携带补丁元数据与完整包回退地址；补丁在临时工作区校验并本地合成为完整 APK 后，复用与全量包完全一致的安装与保存输出通道；任一环节失败则自动回退完整包下载并经 `DeltaFallbackBus` 提示用户。Split APK 始终使用完整分发包。
- **状态与通知边界**：任务阶段持久化保存，失败详情、弹窗与权限引导仅保留在进程内瞬态状态，由 Compose 根组件展示可复制/可滚动弹窗并经 `UiPlatform` 跳转系统设置；前台服务通知仅展示下载与安装进度，不承载错误弹窗或权限动作。

---

## 6. UI 架构

- **设计体系**：全部 UI 位于 `app/android/src/main/kotlin/top/app/market/ui/`，基于 **Jetpack Compose + Material 3 Expressive**（`MaterialExpressiveTheme`、`WideNavigationRail`、`ShortNavigationBar`、Expressive 字体与形状），不再使用 COUI 或 Compose Multiplatform 桌面 UI。详细规范见 [CLAUDE.md](CLAUDE.md)。
- **主题**：`Theme.kt` 提供 `MarketTheme`，支持系统动态取色、内置配色、自定义主色、深浅色与 AMOLED 纯黑；`ThemeSettingsViewModel` 持久化用户选择。
- **导航**：`MarketNavigation.kt` 提供以 `SeekableTransitionState` 为唯一进度来源的 `MarketNavHost`：系统预测式返回手势只更新过渡进度，提交后从当前进度继续完成动画，取消则从当前进度回退；页面栈不保存自定义动画进度。`MarketApp.kt` 管理主 Tab（今日 / 应用 / 更新 / 搜索 / 设置）及二级页面（分类浏览、今日文章、已安装/可更新/已保存/下载中、更新历史、忽略列表、关于等），侧边栏目的地组垂直居中；窄屏底部使用 `ShortNavigationBar`，宽屏使用 `WideNavigationRail`。应用详情由独立 `AppDetailActivity` 承载，平板上通过 `ActivityEmbedding` 与主界面并排显示，其内部页面栈同样复用 `MarketNavHost`。
- **过渡**：`MarketNavHost` 在 `SharedTransitionLayout` 中组合 `transition.AnimatedContent`，今日文章列表与文章头图通过共享元素 `marketSharedBounds` 平滑衔接；不再为页面返回编写自定义背景预览或手动位移/透明度动画。
- **页面组件**：`Components.kt` 提供 `MarketContentFrame`（宽屏最大宽度 1120dp 居中）、`MarketTopBar`、`MarketPageHeader`、`AppIcon`、`AppListRow`、`MarketCard`、空态与加载态；各业务页（`HomeScreen.kt`、`CategoryScreen.kt`、`DetailScreen.kt`、`LibraryScreens.kt`、`SettingsScreen.kt`）组合这些组件实现 M3E 页面。
- **状态**：UI 只订阅 ViewModel 暴露的 `StateFlow`（`collectAsStateWithLifecycle`），并调用其 Action 方法；下载、安装、更新与持久化逻辑仍由现有 ViewModel / Repository 层完成。
