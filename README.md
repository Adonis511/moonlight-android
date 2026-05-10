# Moonlight Android

[![AppVeyor Build Status](https://ci.appveyor.com/api/projects/status/232a8tadrrn8jv0k/branch/master?svg=true)](https://ci.appveyor.com/project/cgutman/moonlight-android/branch/master)
[![Translation Status](https://hosted.weblate.org/widgets/moonlight/-/moonlight-android/svg-badge.svg)](https://hosted.weblate.org/projects/moonlight/moonlight-android/)

[Moonlight for Android](https://moonlight-stream.org) is an open source client for NVIDIA GameStream and [Sunshine](https://github.com/LizardByte/Sunshine).

Moonlight for Android will allow you to stream your full collection of games from your Windows PC to your Android device,
whether in your own home or over the internet.

Moonlight also has a [PC client](https://github.com/moonlight-stream/moonlight-qt) and [iOS/tvOS client](https://github.com/moonlight-stream/moonlight-ios).

You can follow development on our [Discord server](https://moonlight-stream.org/discord) and help translate Moonlight into your language on [Weblate](https://hosted.weblate.org/projects/moonlight/moonlight-android/).

## Downloads
* [Google Play Store](https://play.google.com/store/apps/details?id=com.limelight)
* [Amazon App Store](https://www.amazon.com/gp/product/B00JK4MFN2)
* [F-Droid](https://f-droid.org/packages/com.limelight)
* [APK](https://github.com/moonlight-stream/moonlight-android/releases)

## Building
* Install Android Studio and the Android NDK
* Run ‘git submodule update --init --recursive’ from within moonlight-android/
* In moonlight-android/, create a file called ‘local.properties’. Add an ‘ndk.dir=’ property to the local.properties file and set it equal to your NDK directory.
* Build the APK using Android Studio or gradle

## 本分支改动说明（JMGO / 投影仪 & 遥控器适配）

以下为相对上游 Moonlight Android 的功能与工程调整摘要，便于审阅与后续合并。

### 应用与工程

- **应用显示名**：`moonlight for jmgo`（在 `app/build.gradle` 的 `resValue` 中配置；Debug / Root 变体带后缀说明）。
- **Git 分支**：`rc_adapt_jmgo`（若你基于其他分支开发，请以实际分支名为准）。
- **本地构建**：需在项目根目录配置 `local.properties` 中的 `sdk.dir`（或设置 `ANDROID_HOME`）。若本机未安装官方默认的 `compileSdk 34` / 指定 NDK 版本，可能已在 `app/build.gradle` / `gradle.properties` 中改为与本机 SDK 一致（例如 `compileSdk 36`、`ndkVersion` 指向已安装的 NDK），换机编译时请自行对齐。
- **Release 签名**：`release` 使用 **debug keystore** 签名，便于 `adb install` 侧载；正式分发请改为自有 release 证书。
- **子模块**：首次构建前请执行 `git submodule update --init --recursive`（含 `moonlight-common-c`）。

### UI：避免系统菜单 / 对话框在投影仪上异常

部分投影仪 ROM 上，`PopupMenu`、`AlertDialog`、系统列表偏好对话框等**无法正常显示或无法用遥控器选择**。本分支改为在 Activity 内容区上叠加**自定义全屏面板**（普通 `Button` + 自定义 drawable），主要涉及：

| 区域 | 实现要点 |
|------|----------|
| **PC 列表 / 应用列表** | 长按或进入「有串流会话」时的操作菜单，由 `TvOptionSheet` 展示，支持方向键与返回键；`PcView` 在菜单关闭后恢复轮询。 |
| **设置（`StreamSettings`）** | 所有原 `ListPreference`（分辨率、帧率、音频、视频格式等）改为 `TvListPreference`，点击后同样走 `TvOptionSheet`。 |
| **码率等拖动条** | `SeekBarPreference` 不再使用系统 `AlertDialog`，改为自定义遮罩 + `SeekBar` + 确定/取消；并对 `ScrollView` 使用 `requestDisallowInterceptTouchEvent`，避免横向拖动被父布局抢走（**所有**使用该控件的项一致受益：码率、死区、振动强度、OSC 透明度等）。 |
| **删除 OSC / 退出串流等确认** | `ConfirmDeleteOscPreference`、`UiHelper` 中的确认框改为 `TvOptionSheet`。 |
| **通用信息框** | `com.limelight.utils.Dialog` 由 `AlertDialog` 改为 `TvOptionSheet`（含「确定 / 帮助」行为；不可按返回关闭时与原版一致）。 |

### 列表与菜单的当前项提示

- **`TvListPreference`**：根据已保存的 `value` 计算当前项，在 `TvOptionSheet` 中为对应按钮使用高亮背景（`tv_option_sheet_button_selected.xml`），并将**初始焦点**落在该项，便于遥控器识别当前选中项。

### 核心类与资源（便于检索）

- `com.limelight.utils.TvOptionSheet` — 全屏选项面板。
- `com.limelight.preferences.TvListPreference` — 设置里的列表项入口。
- `com.limelight.preferences.SeekBarPreference` — 自定义滑条面板与触摸处理。
- `res/layout/overlay_tv_option_sheet.xml`、`res/drawable/tv_option_sheet_*.xml` — 面板布局与按钮样式。

## Authors

* [Cameron Gutman](https://github.com/cgutman)  
* [Diego Waxemberg](https://github.com/dwaxemberg)  
* [Aaron Neyer](https://github.com/Aaronneyer)  
* [Andrew Hennessy](https://github.com/yetanothername)

Moonlight is the work of students at [Case Western](http://case.edu) and was
started as a project at [MHacks](http://mhacks.org).
