# AppMarket Material

基于 **Kotlin Multiplatform** 的 Android 应用商店客户端。UI 完全由 **Android 原生 Jetpack Compose + Material 3 Expressive** 组件实现，聚合多家主流应用源。

> 本项目 fork 自 [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket)，并将原 COUI / ColorOS 17 界面替换为 Android 原生 Material 3 Expressive 界面。

[![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-blue.svg?logo=kotlin)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-1.12.0-blue?logo=jetpackcompose)](https://developer.android.com/compose)
[![Material 3 Expressive](https://img.shields.io/badge/UI-Material%203%20Expressive-6750A4.svg)](https://m3.material.io/)
[![Platform](https://img.shields.io/badge/Platform-Android-green.svg)](https://github.com/HSSkyBoy/AppMarket)
[![Android Min SDK](<https://img.shields.io/badge/Android-9.0%2B%20(API%2028%2B)-brightgreen.svg?logo=android>)](https://android.com)
[![JDK](https://img.shields.io/badge/JDK-21--25-orange.svg?logo=openjdk)](https://openjdk.org)

---

> [!IMPORTANT]
>
> ### 免责与分发来源声明
>
> 1. **零中转服务器**：本应用是一个**纯客户端工具**，本项目**不设立、不运营、不持有任何用于存储、托管或分发第三方应用安装包的服务器**。
> 2. **数据源直连**：应用内展示的所有应用信息、元数据、图标截图、评论以及 APK 安装包 / 增量差分补丁，**全部直接源自对应应用源**。
> 3. **原包与安全**：客户端不对提供的任何应用进行二次打包、注入或篡改；增量更新（差分补丁）均在用户本地与已安装的原版 APK 完成合成。
> 4. **版权与合规**：所有应用、图标、商标等的版权均归各自原厂商/开发者所有。用户需自行判断应用的合法性，并遵守应用源的服务条款与版权规范。

---

## 界面预览

| 今日 | 应用中心 | 设置 |
| :---: | :---: | :---: |
| ![今日](docs/screenshots/home.webp) | ![应用](docs/screenshots/apps.webp) | ![设置](docs/screenshots/settings.webp) |

界面基于 Android 原生 Jetpack Compose 与 Material 3 Expressive：宽屏使用 `WideNavigationRail`，窄屏使用 `ShortNavigationBar`，并支持动态配色、自定义主色与 AMOLED 纯黑。

---

## 目录

- [AppMarket Material](#appmarket-material)
  - [目录](#目录)
  - [界面预览](#界面预览)
  - [特性概览](#特性概览)
  - [支持的应用源](#支持的应用源)
  - [商店链接识别](#商店链接识别)
  - [安装方式与安装器](#安装方式与安装器)
    - [系统特权静默安装适配](#系统特权静默安装适配)
  - [编译与开发](#编译与开发)
    - [环境要求](#环境要求)
    - [常用命令](#常用命令)
      - [Android 端](#android-端)
  - [运行要求](#运行要求)
  - [更新日志](#更新日志)
  - [开源引用](#开源引用)
  - [免责声明](#免责声明)

---

## 特性概览

- **多源聚合与自由定制**：聚合 13 个应用源（含酷安 CoolApk），支持独立为「搜索来源」、「更新来源」、「今日来源」以及「分区来源」指定不同的商店源，各取所长。
- **游戏 / 应用分区浏览**：支持小米官方细分类、TapTap 榜单（热门 / 新品 / 热卖）、华为应用榜与游戏榜、OPPO 服务端动态分类、酷安应用/游戏榜，支持下拉刷新。
- **Material 3 Expressive 视觉体系**：采用 Android 原生 Jetpack Compose 组件与 Material 3 Expressive 设计语言，包含大标题、动态配色、Expressive 形状与字体、自适应导航栏 / 导航轨、分组与筛选 Chip；支持深浅色模式与 AMOLED 纯黑。
- **Google Play 风格浏览体验**：今日页采用横向精选轮播与推荐列表，搜索、更新页使用紧凑列表，应用页提供游戏 / 应用分组入口与推荐应用列表；宽屏使用图标加文字的侧边导航轨，详情页在支持的设备上通过 AndroidX WindowManager 以 60/40 平行视界呈现。
- **现代系统特性适配**：启用预测性返回手势动画，适配 Android 15+ 边到边显示与自适应布局规范，并支持 Android 16+ 的 Activity Embedding。
- **纯客户端增量更新**：内置多套差分算法还原引擎，可用时下载补丁包并于本地合成为完整 APK，节省 70%~90% 流量。
- **全场景安装器支持**：支持系统标准 PackageInstaller、系统特权静默安装（预置为系统应用）、Shizuku 免 Root 静默安装、Root 极速静默安装及第三方安装器交接；内置 **Shizuku / Root / 系统特权权限不可用时自动回退**（临时切换系统安装器或指定第三方安装器且不覆盖主设置）与**安装器来源归因伪装**。
- **已安装应用管理**：支持在本地已安装应用列表中按应用名 / 包名搜索、切换显示系统应用，直达对应来源详情页或一键启动、复制包名与卸载。
- **纯净体验与结果净化**：
  - **去除推广应用**：自动隐藏搜索结果中的广告推广。
  - **过滤快应用**：一键隐藏免安装快应用结果。
  - **过滤预约应用**：过滤尚未上线的预注册应用。
  - **优化应用名称**：智能裁剪应用名称后携带的营销副标题与推广宣传语。
- **商店链接识别**：认得各家应用商店的链接（含分享文案中的链接），进入应用时可识别剪贴板并询问是否打开；Android 上可被选为这些链接的打开方式，详见 [商店链接识别](#商店链接识别)。
- **历史版本与详情页增强**：详情页支持可收合「更新内容（ChangeLog）」卡片与列表后台详情预加载，且全来源详情页均通用接入「历史版本」入口（支持按包名自动匹配豌豆荚海量历史版本库）。
- **应用内检查更新**：可在「设置 - 关于」卡片手动检查本仓库最新 GitHub Release；发现新版本后展示更新说明，并通过浏览器下载 Release 中的 APK。
- **设备指纹与机型模拟**：内置预设及自定义 `MarketProfile`（机型、Android 版本、SDK、分辨率、区域等），解决特定厂商或生态专属应用不可见问题。
- **系统生态深度优化**：支持小米 HyperOS 超级岛优化、焦点通知优化等。
- **多语言**：简体中文、繁体中文（台湾 / 香港）、English，应用内可独立切换语言，不受系统语言限制。
- **Android 原生体验**：UI 层仅使用 Android 原生 Jetpack Compose 与 Material 3 组件，不再依赖 COUI / Compose Multiplatform 桌面 UI。

---

## 支持的应用源

| 应用源                     |    标识     | 搜索 / 详情 | 更新检查 | 增量更新 | 历史版本 |  今日精选   | 分区浏览  | 真实评论 | 过滤净化 |
| :------------------------- | :---------: | :---------: | :------: | :------: | :------: | :---------: | :-------: | :------: | :------: |
| **小米应用商店** (Xiaomi)  |  `xiaomi`   |     ✅      |    ✅    |    ✅    |    ❌    | ✅ (金米奖) | ✅ (细分类) |    ✅    |    ✅    |
| **vivo 应用商店** (vivo)   |   `vivo`    |     ✅      |    ✅    |    ✅    |    ❌    | ✅ (极光奖) |    ❌     |    ❌    |    ✅    |
| **OPPO 软件商店** (OPPO)   |   `oppo`    |     ✅      |    ✅    |    ✅    |    ❌    | ✅ (至美奖) | ✅ (动态大类) |    ✅    |    ✅    |
| **TapTap**                 |  `taptap`   |     ✅      |    ✅    |    ✅    |    ❌    | ✅ (推荐流) | ✅ (仅游戏榜) |    ❌    |    —     |
| **华为应用市场** (Huawei)  |  `huawei`   |     ✅      |    ✅    |    ❌    |    ❌    |     ❌      | ✅ (应用/游戏榜) |    ❌    |    ✅    |
| **荣耀应用市场** (Honor)   |   `honor`   |     ✅      |    ✅    |    ✅    |    ❌    |     ❌      |    ❌     |    ❌    |    ✅    |
| **三星应用商店** (Samsung) |  `samsung`  |     ✅      |    ✅    |    ❌    |    ❌    |     ❌      |    ❌     |    ❌    |    —     |
| **豌豆荚** (Wandoujia)     | `wandoujia` |     ✅      |   ✅\*   |    ❌    |    ✅    |     ❌      |    ❌     |    ❌    |    —     |
| **7723 游戏盒** (7723)      |   `7723`    |     ✅      |   ✅\*   |    ❌    |    ❌    |     ❌      |    ❌     |    ❌    |    —     |
| **F-Droid** (开源镜像源)    |  `fdroid`   |     ✅      |    ✅    |    ❌    |    ❌    |     ❌      |    ❌     |    ❌    |    —     |
| **应用宝** (Tencent)       |  `tencent`  |     ✅      |    ✅    |    ❌    |    ❌    |     ❌      |    ❌     |    ❌    |    —     |
| **Google Play** (实验性)   | `googleplay` |     ✅      |    ✅    |    ❌    |    ❌    |     ❌      |    ❌     |    ❌    |    —     |
| **酷安** (CoolApk)         |  `coolapk`  |     ✅      |    ❌    |    ❌    |    ❌    |     ❌      | ✅ (应用/游戏榜) |    ❌    |    —     |

> _\* 注：豌豆荚 / 7723 无原生批量更新元数据协议，更新检查时目前转发到小米源处理。_
> _全来源详情页均提供通用「历史版本」入口（通过豌豆荚按包名匹配历史版本）。_
> _F-Droid 与应用宝的更新检查在本地或按签名比对，仅推荐签名与本机已装版本一致的更新（F-Droid 会给 APK 重新签名）。_
> _分区浏览（「游戏」「应用」页）无原生接口的来源会自动回退到小米官方分类。_

### Google Play 与 Aurora 镜像 API

Google Play 来源**不登录任何 Google 账号**，而是通过 **Aurora（极光）提供的镜像 API**（[auroraoss.com](https://auroraoss.com)）匿名换取会话令牌，再用该令牌访问 Google Play 的搜索、详情与下载接口：

- 令牌发放服务由 Aurora 运营，本项目与 Aurora、Google 均无关联；应用内「关于」页同样标注了这一点。
- 该服务不可用或被限制时，Google Play 来源会随之不可用，这是预期行为。
- 匿名会话无法下载付费应用，也不支持评论、历史版本与分区浏览。
- 设备资料默认模拟 Pixel 10 Pro（arm64，Android 16）。
- 该来源为实验性功能，协议部分为独立实现，尚未经过充分的真实环境验证。

### F-Droid 镜像源与自建配置

为了解决国内网络访问官方 F-Droid 缓慢或受限的问题，AppMarket 的 F-Droid 来源**默认使用国内优质镜像源**下载 APK 与中继数据，并在客户端「设置 - 搜索来源 - F-Droid 镜像源」中提供可视化切换：

- **南京大学开源镜像站 (NJU)**：`https://mirror.nju.edu.cn/fdroid/repo`（默认推荐，CDN 加速支持）
- **清华大学开源软件镜像站 (TUNA)**：`https://mirrors.tuna.tsinghua.edu.cn/fdroid/repo`（权威稳定同步源）
- **F-Droid 官方源**：`https://f-droid.org/repo`（需可直连官网）

下载的 APK 会按索引中的 SHA-256 校验。

#### 自行增加或修改镜像源

开发者或自建内网 F-Droid 仓库的用户，可以通过修改枚举非常简单地增加或替换镜像源：

1. 打开 [FDroidMirror.kt](domain/src/commonMain/kotlin/top/app/market/domain/model/preference/FDroidMirror.kt)。
2. 在 `FDroidMirror` 枚举中添加新节点，填入标识 `token`、显示名称 `displayName` 以及仓库路径 `repoBaseUrl`（需以 `/fdroid/repo` 结尾）：

```kotlin
enum class FDroidMirror(
    val token: String,
    val displayName: String,
    val repoBaseUrl: String,
) {
    NJU(
        token = "nju",
        displayName = "南京大学镜像源 (NJU)",
        repoBaseUrl = "https://mirror.nju.edu.cn/fdroid/repo",
    ),
    TUNA(
        token = "tuna",
        displayName = "清华大学开源软件镜像站 (TUNA)",
        repoBaseUrl = "https://mirrors.tuna.tsinghua.edu.cn/fdroid/repo",
    ),
    OFFICIAL(
        token = "official",
        displayName = "F-Droid 官方源",
        repoBaseUrl = "https://f-droid.org/repo",
    ),
    // 示例：自行添加北京外国语大学或自建局域网源
    BFSU(
        token = "bfsu",
        displayName = "北京外国语大学 (BFSU)",
        repoBaseUrl = "https://mirrors.bfsu.edu.cn/fdroid/repo",
    );
}
```

3. 在 [SettingsScreen.kt](app/shared/src/commonMain/kotlin/top/app/market/ui/screen/SettingsScreen.kt) 对应的字符串资源（或直接引用 `mirror.displayName`）中加入显示，编译后即可在设置界面中选择新源。

---

## 商店链接识别

AppMarket 能解析各家应用商店的应用详情链接，并在应用内打开对应详情页，有三个入口：

- **系统链接**（Android）：在浏览器、聊天软件中点击商店链接，可选择用 AppMarket 打开。
- **剪贴板识别**：进入应用（窗口获得焦点）时读取剪贴板，识别到商店链接就弹窗询问是否打开；同一链接只询问一次，可在 设置 中关闭「识别剪贴板中的商店链接」。Android 12 及以上读取剪贴板内容时系统会提示，因此仅在剪贴板内容变化时才读取。
- **分享文案**：剪贴板里的整段文字（如「【微信】快来下载吧！https://app.mi.com/details?id=…」）也会被识别，取第一个可识别的链接。
- **短链接**：华为应用市场「复制链接」得到的短链接（`url.cloud.huawei.com/xxxx`）会联网展开（跟随 302 跳转）后再识别。只会展开这个已知短链域名，不会去访问剪贴板里的其他网址。
- **分享**：应用详情页右上角 ⋮ 菜单的「分享」，内容为「应用名 + 统一格式链接」；Android 拉起系统分享面板。

**统一格式**：`appmarket://details?id=<包名>&source=<来源标识>`，来源标识见上表。华为应用市场本身使用 `appmarket://details?id=`，因此不带 `source` 时按华为处理，两者相容。

### 可识别的链接

包名取自查询参数（`id`、`packageName`、`pkgName`、`pname`、`package`、`pkg` 等，含 `#` 之后的参数）或路径段（如三星 `/detail/<包名>`、豌豆荚 `/apps/<包名>`）。TapTap 只带站内 id 的链接（`/app/<id>`）也可打开。

| 来源              | scheme                                    | 网页域名                                                  |
| :---------------- | :---------------------------------------- | :-------------------------------------------------------- |
| 统一格式          | `appmarket://`                            | —                                                         |
| 小米              | `mimarket://`                             | `app.mi.com`、`app.xiaomi.com`                            |
| 华为              | `hiapp://`、`hwmarket://`                 | `appgallery.huawei.com`、`appgallery.cloud.huawei.com`、`appstore.huawei.com` |
| vivo              | `vivomarket://`                           | `vivo.com.cn`、`vivo.com`                                 |
| OPPO              | `oppomarket://`、`heytapmarket://`、`oaps://` | `heytap.com`、`oppomobile.com`、`heytapmobi.com`      |
| 荣耀              | `honormarket://`、`hnappmarket://`        | `hihonor.com`、`honor.com`                                |
| 三星              | `samsungapps://`                          | `galaxystore.samsung.com`、`apps.samsung.com`             |
| TapTap            | `taptap://`                               | `taptap.cn`、`taptap.com`、`taptap.io`                    |
| 豌豆荚            | `wandoujia://`                            | `wandoujia.com`                                           |
| **酷安**          | `coolmarket://`                           | `coolapk.com`                                             |
| 其他（无对应来源） | `market://`                               | `play.google.com`、`market.android.com`                   |

华为分享链接常只带 `C` 开头的应用 id（如 `appgallery.huawei.com/app/C100404489`），同样可以识别，打开时通过华为网页版的应用信息接口换出包名再加载详情。只有域名匹配、但链接里既没有包名也取不到站内 id 的链接不会被识别。

### 打开到哪个来源

- 小米、华为、荣耀、TapTap、酷安：仅凭包名即可加载详情，在链接指明的来源中打开；华为、TapTap 只带站内 id 时也可打开。
- vivo、OPPO、三星、豌豆荚：仅凭包名查不到详情，改由小米打开（TapTap 带站内 id 时除外）。
- Google Play、通用 `market://`：无对应来源，由小米打开。

### 系统打开方式（Android）

`AndroidManifest.xml` 声明的范围是上表的子集：

- **scheme**：`market`、`mimarket`（详情 / 搜索）；`appmarket`、`hiapp`、`hwmarket`、`vivomarket`、`oppomarket`、`heytapmarket`、`oaps`、`honormarket`、`hnappmarket`、`samsungapps`、`taptap`、`wandoujia`（不限 host）。
- **网页**（按路径前缀限定，不接管整站）：

  | 域名                                                   | 路径前缀              |
  | :----------------------------------------------------- | :-------------------- |
  | `m.app.mi.com`                                         | `/details`            |
  | `app.xiaomi.com`                                       | `/`                   |
  | `appgallery.huawei.com`、`appgallery.cloud.huawei.com` | `/appDetail`          |
  | `h5.appstore.vivo.com.cn`                              | `/`                   |
  | `galaxystore.samsung.com`                              | `/detail`             |
  | `www.wandoujia.com`                                    | `/apps`               |
  | `www.taptap.cn`、`www.taptap.com`                      | `/app`                |
  | `play.google.com`                                      | `/store/apps/details` |
  | `www.coolapk.com`                                      | `/apk`                |

- 解析器认得、但 Manifest 未声明的网页链接（OPPO、荣耀的全部网页，以及 `appstore.huawei.com`、`apps.samsung.com`、`taptap.io`、`market.android.com`）：复制到剪贴板仍会被识别，但在浏览器中点击不会跳转到 AppMarket。
- 网页链接未做域名验证，系统通常会弹出选择器，而不是直接用 AppMarket 打开。

---

## 安装方式与安装器

1. **标准安装 (Standard)**：
   - 调用系统原生 `PackageInstaller` 确认界面。
   - 兼容性最佳，无需任何特殊权限，开箱即用。
2. **Shizuku 静默安装 (Shizuku)**：
   - 借助 [Shizuku](https://github.com/HSSkyBoy/Shizuku) 服务在免 Root 情况下获取系统级安装权限。
   - 无需手动点击系统安装弹窗，后台静默无感完成更新与安装。
3. **Root 静默安装 (Root)**：
   - 适用于已获取 Root 权限（KernelSU / Magisk / APatch）的设备。
   - 直接通过底层特权指令高速完成静默安装。
4. **系统特权静默安装 (System privileged)**：
   - 适用于把 AppMarket 预置进系统镜像的 ROM；应用以系统应用身份直接调用系统 `PackageInstaller` 完成无弹窗安装，不依赖 Shizuku 服务或 Root `su`。
   - 需要 Android 12 及以上，且应用被识别为系统应用并获授 `INSTALL_PACKAGES`、`UPDATE_PACKAGES_WITHOUT_USER_ACTION` 两项特权权限；适配步骤、权限白名单与签名要求见 [系统特权静默安装适配](#系统特权静默安装适配)。
5. **第三方包安装器 (Third-party)**：
   - 支持自定义交接给系统内其他第三方安装器或分发应用处理。
- **附加能力**：
   - **特权安装器自动回退**：启用 Shizuku 或 Root 安装模式时，若服务未连接、授权被拒或 Root 权限失效，可自动临时回退至系统安装器或指定第三方安装器完成安装（不覆盖原本设置）。
   - **安装器来源归因伪装**：支持在安装 APK 时向系统声明来源安装器包名（根据来源自动判断 / Google Play / 自定义包名 / 无）。

### 系统特权静默安装适配

「设置 → 安装器 → 系统特权」让 AppMarket 以**系统应用**身份直接调用 Android `PackageInstaller`，无需系统确认弹窗即可安装/更新应用，也不依赖 Shizuku 服务或 `su`。实现见 [PrivilegedInstallerBackend.kt](data/src/androidMain/kotlin/top/app/market/data/install/backend/PrivilegedInstallerBackend.kt)。

#### 生效条件

只有同时满足以下条件，设置页才会启用「系统特权」选项：

1. **Android 12（API 31）及以上**：`UPDATE_PACKAGES_WITHOUT_USER_ACTION` 从 API 31 开始提供。
2. **AppMarket 被识别为系统应用**：APK 预置在 `/system/priv-app` 或 `/system_ext/priv-app`；作为已预置应用的数据分区更新安装时，系统会以 `FLAG_UPDATED_SYSTEM_APP` 保留系统应用身份。`ApplicationInfo.flags` 必须带 `FLAG_SYSTEM` 或 `FLAG_UPDATED_SYSTEM_APP`。
3. **两项权限均已获授**：`android.permission.INSTALL_PACKAGES` 和 `android.permission.UPDATE_PACKAGES_WITHOUT_USER_ACTION`。Manifest 已声明这两个权限，但特权应用还必须通过系统的 privileged 权限白名单放行。
4. **系统包与后续 Release 使用同一签名**：否则无法覆盖升级，安装时会报 `INSTALL_FAILED_UPDATE_INCOMPATIBLE`；系统特权状态也不会在签名不一致的新包上生效。

#### 方式一：集成进 ROM / system_ext（推荐）

1. **先统一发布签名**。在 GitHub 仓库的 Actions secrets 中配置 `SIGNING_KEY`（keystore 的 base64）、`KEY_PASSWORD`、`ALIAS`，`.github/workflows/build.yml` 会用它们签名 release APK。不要把 keystore 或密码提交到仓库；未配置 secrets 时 release 构建会回退到 debug 签名，不适合作为预置系统包。
2. 将统一签名的 APK 放入系统镜像，例如：

   ```text
   /system_ext/priv-app/AppMarket/AppMarket.apk
   ```

3. 在对应分区的 `etc/permissions/` 下添加特权权限白名单（文件名可自定义，以下为示例），例如 `/system_ext/etc/permissions/privapp-permissions-appmarket.xml`：

   ```xml
   <?xml version="1.0" encoding="utf-8"?>
   <permissions>
       <privapp-permissions package="top.nkbe.appmarket">
           <permission name="android.permission.INSTALL_PACKAGES" />
           <permission name="android.permission.UPDATE_PACKAGES_WITHOUT_USER_ACTION" />
       </privapp-permissions>
   </permissions>
   ```

   APK 与 XML 的文件权限应为 `0644`，SELinux 上下文应与所在系统分区的同类文件一致；使用 ROM 构建系统集成时通常会自动处理。
4. 重新编译并刷入 `system_ext`（或 `system`）镜像。若设备中已存在**不同签名**的旧 AppMarket，需要同时替换旧系统 APK 并清理 `/data/app` 中的冲突更新包与旧数据；仅覆盖安装无法解决签名冲突。

#### 方式二：Root 模块持久挂载（无自编 ROM 时）

已 Root 的设备可以用 Magisk / KernelSU / APatch 模块，把统一签名的 APK 与上述权限白名单分别挂载到 `priv-app` 和 `etc/permissions` 路径，并保证模块内文件权限、SELinux 上下文正确。模块方式属于持久挂载，重启后仍会生效。

不要使用 `adb root` + `adb remount` 作为长期安装方式：overlayfs 只对当前开机周期有效，重启后会恢复系统镜像中的旧应用。该方式仅适合临时调试。

#### 验证

- 确认版本与系统应用标记：

  ```bash
  adb shell dumpsys package top.nkbe.appmarket | grep -E "versionName|versionCode|flags=|INSTALL_PACKAGES|UPDATE_PACKAGES_WITHOUT_USER_ACTION"
  ```

  输出中的 `flags` 应包含 `SYSTEM` 或 `UPDATED_SYSTEM_APP`，并且两项权限显示 `granted=true`。
- 打开 AppMarket → **设置 → 安装器**：「系统特权」应可选中。若选项被禁用并显示“当前设备不可用：需要系统应用并具备静默安装权限”，请依次检查 Android 版本、APK 所在分区、系统应用标记、权限白名单位置与权限名。
- 选中「系统特权」后安装一个测试 APK，不应出现系统安装确认弹窗；也可以观察设置中的安装器模式是否在重启后仍保持可用。
- 该模式同样受「安装器自动回退」设置约束：当系统特权不可用（`UNKNOWN_SOURCES_PERMISSION`）时，会按回退设置临时切换至系统安装器或指定的第三方安装器，不会覆盖原本选择的安装器。

---

## 编译与开发

### 环境要求

- **JDK 21 ～ 25**（支持直接使用 **Microsoft Build of OpenJDK 25** 等 JDK 25 进行本机开发与 CI 构建；产物字节码目标固定为 **Java 21**）
- **Android SDK**（编译 Android 客户端需要，`compileSdk = 37`, `minSdk = 28`）
- **Gradle**（推荐使用项目自带的 Gradle Wrapper）

### 常用命令

#### Android 端

```bash
# 编译 Android 共享模块
./gradlew :app:shared:compileAndroidMain

# 构建 Android Debug APK
./gradlew :app:android:assembleDebug

# 构建 Android Release APK
./gradlew :app:android:assembleRelease
```

---

## 运行要求

| 平台        | 最低要求                                   | 推荐配置                                     |
| :---------- | :----------------------------------------- | :------------------------------------------- |
| **Android** | Android 9.0 (API 28) 以上                  | Android 12+，已授权 Shizuku 或具备 Root 权限 |

---

## 更新日志

各版本的详细更新说明与功能演进记录，请参阅 [CHANGELOG.md](CHANGELOG.md)。

---

## 开源引用

- [Jetpack Compose](https://developer.android.com/compose) - Android 原生声明式 UI 工具包
- [Material 3 Expressive](https://m3.material.io/) - Material Design 3 Expressive 设计体系
- [AppMarket](https://github.com/HSSkyBoy/AppMarket) - 上游项目
- [Ktor](https://github.com/ktorio/ktor) - 现代化异步多平台 HTTP 客户端
- [Koin](https://github.com/InsertKoinIO/koin) - 轻量级依赖注入框架
- [Coil](https://github.com/coil-kt/coil) - Kotlin Multiplatform 异步图片加载库
- [Shizuku](https://github.com/HSSkyBoy/Shizuku) - Android 系统级 API 免 Root 调用框架（维护分支）
- [HiddenApiBypass](https://github.com/LSPosed/AndroidHiddenApiBypass) - Android 非公开 API 限制绕过方案
- [HDiffPatch](https://github.com/sisong/HDiffPatch) - 高性能差分与补丁还原库
- [Aurora Store](https://auroraoss.com) - Google Play 匿名会话令牌由其提供的镜像 API 发放
- [HyperNotification](https://github.com/xzakota/HyperNotification) - 小米澎湃焦点通知与超级岛适配支持

---

## 免责声明

1. **用途限制**：本项目仅供技术研究学习及交流使用，严禁用于任何商业用途或非法牟利行为。
2. **商标与版权**：文中提及的 Xiaomi、vivo、OPPO、Honor、Huawei、Samsung、TapTap、豌豆荚、应用宝、酷安（CoolApk）等商标及产品名称，其商标权与著作权均归其合法所有者所有。

---

## 开源许可

本项目基于 [Apache License 2.0](LICENSE) 许可证开源与分发。
Copyright (c) 2026 Neko Beillc (HSSkyBoy) & AppMarket contributors.

本仓库 fork 自 [HSSkyBoy/AppMarket](https://github.com/HSSkyBoy/AppMarket)，主要修改包括移除 COUI / ColorOS 17 界面并替换为 Android 原生 Jetpack Compose + Material 3 Expressive 实现、重构预测式返回与共享元素导航、调整设置/今日/应用页面布局、新增系统特权静默安装方式等。上述修改同样以 Apache License 2.0 许可；完整版权归属与修改声明见 [NOTICE](NOTICE)。
