# 更新日志

## 0.1.5 - 2026-12-13

适配虎扑 **8.2.77.12102（versionCode 12346）**。

### 适配

- 34 个锚点全部存在，方法签名一致。
- 8.2.77 新增的开屏优惠券/圆环倒计时模板仍走 `HpSplashAd`，由 AD-01 覆盖。
- 8.2.77 新增的浮层自动关闭/Dialog 分发仍走 `HpAdFloatCore#loadFromNet`，由 AD-06 覆盖。
- 短剧奖励模板仍走已有激励视频 Manager / `AdRewardVideo.show`，由 AD-11 覆盖。
- 版本门禁更新到 8.2.77.12102（12346），同时保留 8.2.76 / 8.2.69 / 8.2.68。

### 验证

- 静态锚点体检：34/34 OK。
- 真机运行回归（8.2.77.12102 / versionCode 12346）：34 个锚点全部注册，
  0 skip，AD-01～AD-11 和 AD-13 实际命中，无 FATAL。AD-12、UI-01、PV-01
  注册成功但当次未触发对应路径。

## 0.1.4 - 2026-12-06

适配虎扑 **8.2.76.12013（versionCode 12338）**。

### 新增

- AD-13 商城广告：8.2.76 新增 `com.hupu.adver_creative.csjmall`。
  H5 的 `hupu.adver.openCsjMall` / `huputiyu://ad/csj/mall` 会走
  `HpCsjMallManager.loadCsjMall`，加载成功后打开 `CompAdCreativeCsjMallActivity`。
  在 `loadCsjMall` 断源并回调 `loadFail`，`showCsjMallPage` 兜底不展示。

### 适配

- 原有 32 个锚点全部存在，新增 AD-13 的 2 个锚点，共 34 个。
- 8.2.76 新增的开屏模板仍走 `HpSplashAd`，由 AD-01 覆盖；新增的短剧奖励模板
  （Noah feed 奖励、浏览奖励、点击延迟奖励、加速奖励）仍走已有激励视频
  Manager / `AdRewardVideo.show` 链路，由 AD-11 覆盖。
- 版本门禁更新到 8.2.76.12013（12338），同时保留 8.2.69.11122 / 8.2.68.11062。

### 验证

- 静态锚点体检：34/34 OK。
- 真机运行回归（8.2.76.12013 / versionCode 12338）：34 个锚点全部注册，
  0 个 skip，AD-01～AD-11 命中，AD-13 通过 `huputiyu://ad/csj/mall` 触发命中，
  无 FATAL。AD-12、UI-01、PV-01 注册成功但当次未触发对应路径。

## 0.1.3 - 2026-11-22

适配虎扑 **8.2.69.11122 / 8.2.68.11062（versionCode 12326）**。

### 适配

- 32 个锚点全部存在，方法签名一致；AD-12 插屏模块未变化。
- 8.2.69 新增的短剧奖励模板（Noah feed 奖励、浏览奖励、点击延迟奖励）
  仍通过已有的 `AdRewardVideoManager` / `AdDramaRewardVideoManager` 加载，
  由 AD-11 覆盖；没有新增独立广告模块。
- 版本门禁更新到 8.2.69.11122（12326）。

### 验证

- 静态锚点体检：32/32 OK。
- 真机运行回归（8.2.68.11062 / versionCode 12326）：32 个锚点全部注册，
  0 个 skip，AD-01～AD-11 实际命中，无 FATAL。

## 0.1.2 - 2026-11-06

适配虎扑 **8.2.67.10281（versionCode 12322）**。

### 新增

- AD-12 插屏广告：8.2.67 新增 `com.hupu.adver_interstitial` 模块。
  在 `HpInterstitialAdCore#loadFromNet` 断源并回调 `loadFail`；
  `HpInterstitialAd#show` 兜底不展示，回调 `onShowFail`/`onAdClose`。

### 验证

- 原有 13 项功能在 8.2.67 真机全部注册、无 skip，信息流/Banner/弹窗/开屏等继续命中。
- 新增 AD-12 锚点静态体检通过；32 个锚点全部存在。

## 0.1.1 - 2026-10-31

真机验证修复版（OnePlus PKH110 / Android 16 / 虎扑 8.2.66.10232）。

### 修复

- 网易易盾 NIS 加固下，`onPackageReady` 时真实 `com.hupu.*` DEX 尚未解密加载，
  原实现全部 `class not found`。新增 `DeferredInstall`：hook 壳 Application 的
  `attachBaseContext/onCreate`，在原方法执行完后安装；另有 100ms 轮询
  （壳 ClassLoader / 当前 Activity ClassLoader）兜底，最多 30 秒。
- 只在主进程安装 hook；`:pushcore`、`:privileged_process0` 不再刷 ClassNotFound。
- 适配版本更新为 **8.2.66.10232（12320）**。

### 验证

- 30 个锚点全部解析并注册。
- 实测命中：AD-01（后台预加载）、AD-02（热启动开屏）、AD-03 信息流（数十次）、
  AD-04 下拉刷新、AD-05 Banner、AD-06 浮层、AD-07 弹窗、AD-08 搜索框、AD-10 摇一摇、
  AD-11 冷启动免广告弹窗；无 FATAL。
- 冷启动未再出现开屏广告。

### 界面与默认值

- 关于页删除「模块互链」，新增「参考项目：QuietBox」与「源码」链接（fengwenhua/quiethupu）及
  https://github.com/yigenhuobah/quietbox 链接。
- PV-01 剪贴板广告默认开启；AD-11 激励视频/短剧默认拦截。

### 工程

- applicationId 改为 `io.github.fengwenhua.quiethupu`，`StatusProvider` authority 同步更新。
- 版本号集中到 `version.properties`。
- 新增 GitHub Actions：`build.yml`（单测/lint/debug）与 `release.yml`
  （tag 构建、release environment secrets 签名、证书 pin、GitHub Release、
  可选同步 Xposed-Modules-Repo）。
- 签名证书 SHA-256 固定在 `release-trust.properties`。
- 清理 QuietBox 遗留资源（AB 目录、未使用图标/颜色/字符串）与 `.DS_Store`。

## 0.1.0 - 2026-10-31

首个版本，基于 QuietBox 0.9.0 的工程骨架重写为虎扑（`com.hupu.games`）去广告模块。

### 适配

- 目标：虎扑 8.2.65.10161（12318）。
- 目标 APK 为网易易盾 NIS 加固；分析使用 r0dump 还原的 20 个运行时 DEX（约 101.5MB）。
- 广告位来自 `com.hupu.adver_boot / adver_feed / adver_creative / adver_banner /
  adver_float / adver_popup / adver_dialog / adver_project` 等模块。

### 功能

- AD-01 冷启动开屏：跳过 BootPreLoadManager#preLoad，HpSplashAd#load 主动回调 onError 走官方失败分支，show/showFromCache 兜底；华为开屏不注册。
- AD-02 热启动开屏：跳过 HpAdBootLifecycle#onResume。
- AD-03 信息流：FeedPageManager#getFeedConfig 返回 null，覆盖首页/推荐/吧内/帖子/比赛等页面。
- AD-04 下拉刷新、AD-05 Banner、AD-06 浮层、AD-07 弹窗、AD-08 搜索框：
  跳过对应 loadData/loadFromNet。
- AD-09 广告预加载断源：AdFeedPreLoadManager 三个入口。
- AD-10 摇一摇：跳过 HpFeedAd#initShake。
- AD-11 激励视频/短剧：拦截游戏与短剧的 `Manager.load` / `AdRewardVideo.show`，
  并关闭冷启动“看广告免广告”弹窗；默认开启，关闭后恢复原样。
- UI-01 更新弹窗：UpdateViewModel#showUpdateDialog 返回 Unit。
- PV-01 剪贴板广告：跳过 AdClipBoardManager#configClipBoard（默认开）。

### 已知限制

- 未在真机逐项验证；13 项功能仅完成静态核对、编译与 JVM 单测。
- 易盾抽取了部分方法指令（2%–10%），相关业务流程无法静态确认；模块只依赖完整的类/方法签名。
- 仅保证 8.2.65.10161，升级后按 skip fail-open。
