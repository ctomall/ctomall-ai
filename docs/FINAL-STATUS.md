# Ctomall AI · 当前状态 / 待用户评审（v0.7.0-compose 本地候选，2026-12-20）

> 当前最新构建是 **本地候选 v0.7.0-compose (code 31)**，**尚未发布 GitHub Release**；线上 latest 仍为 v0.6.0-compose (code 30)，`update.json` 也仍是 v0.6.0。
> 用户说「继续下一步，回流带截图」→ 已按上一条提出的下一步实现：Haze 真实背景模糊、Inter 字体、弹簧/触感；等待用户看截图决定是否发布。
> v0.5.0 的 5554 真实扫码 `linked=true/open` 会话未动；本轮在独立只读 AVD 5558 上验证 34/34。

## 当前本地候选

- **v0.7.0-compose (code 31)** · `com.ctomall.ai` · label `Ctomall AI` · 同主 App RSA 3072 证书 `f6163de8…d6a78a3`
- APK：`release/CtomallAI-v0.7.0-compose.apk` · 33,637,576 bytes · SHA-256 `f98e76063483be363f83d5fb8816d3a129a0b8647c8b12ebf4e295da6cb9c5e7`
- `update.json`：仍为已发布的 v0.6.0，未改；不要提前宣称 v0.7.0 已发布。
- 依赖新增：`dev.chrisbanes.haze:haze:1.7.3`（Apache-2.0）。
- 字体新增：`compose-preview/app/src/main/res/font/inter_variable.ttf` + `docs/licenses/Inter-OFL.txt`（OFL）。
- 代码：`WhatsAppIosUi.kt`（Haze 集成、Inter 字体、弹簧/触感）；`build.gradle.kts` 依赖；`MainActivity` 边界文案更新为 v0.7/code31。
- 文档/QA：`docs/V0.7.0-LIQUID-GLASS.md`、`docs/QA-WHATSAPP-IOS-V070.md`、`tools/qa-whatsapp-ios-v070.ps1`；截图 `148…164-apk-v070-ios-*.png` + `165-apk-v070-ios-glass-detail.png`。

## 本轮实际完成

- **真实背景模糊**：`IosGlassHaze` 24dp blur、0.035 noise、半透明米白；`iosGlass` = shadow + clip + hazeEffect + 高光/描边。tabs 用 `tabHaze`，线程用 `threadHaze`；底部无文字浮动五图标底栏、线程浮动返回圆钮/姓名胶囊/视频电话胶囊、玻璃输入栏都采样背后内容。Android 12+ RenderEffect；旧系统 `fallbackTint` 降级。
- **高光**：`IosGlassSheen` 垂直渐变上缘白高光/下缘反光 + `IosGlassEdge` 细渐变描边；不是完整折射/色散光学（没有 Haze 2 的 glass shader）。
- **字体**：Inter 可变字体 400/500/600/700；CompositionLocalProvider 全壳生效；英文/数字更接近 SF Pro，中文 fallback 系统 Noto Sans SC。
- **动效/触感**：底部 tab 图标 spring 按压缩放 0.86（damping 0.55 / stiffness 720）+ `TextHandleMove` 触感、无 Material ripple；顶部圆钮、动作表、发送/麦克风有触感；输入栏两态 `animateContentSize` spring 动画。
- **保留**：所有 v0.6 iOS Liquid Glass 布局、seed 常驻标记、五 tab、搜索/新聊天/关联设备/设置、Rust 桥自动启动/QR/收发/outbox/重试/ACK/AI/OTA 入口。
- **验收**：`emulator-5558`（只读 `whaleness-clean` AVD, 1080×2400, 无网）`qa-whatsapp-ios-v070.ps1 -Fresh` → 34/34 通过、无 FATAL。`status=qr` 真实 QR 可见（161）。`aapt2`: code31/0.7.0-compose；同签名。
- **模拟器事件**：5556 在首次 QA 第 28 条被另一个会话切到 `dev.dsh.webnative.debug`；未再占用它。5558 只读无网。5554 的 `linked=true`、中继 job/rev/forward 保持原样，没有重装/清数据 5554。

## 新观察：5554 开始出现真实会话（非本轮发送）

- 在 v0.7.0 收尾复查 `http://127.0.0.1:18788/api/chats` 时，5554（v0.5.0 linked 实例）从 3 条 QA seed 变成 4 条，新增非 seed 会话 `ctomall-well`（`61496147103902@lid`，count=2）：
  - fromMe=true，`Phase 0 POC test reply`，status=`read`；
  - fromMe=false，`收到`。
- 这是桥 API 返回的真实账号同步数据，不是 `/api/demo/seed`，也不是本会话在 v0.7.0 上发送的。它提供了真实历史/收发方向已开始工作的证据，但发送成功/ACK/断线重连仍需专门回归确认。
- 5554 仍运行 v0.5.0；本轮没有升级它。v0.6.0/v0.7.0 尚未在 5554 的 linked 数据上运行。

## 待用户评审 / 下一步

1. 看 `docs/V0.7.0-LIQUID-GLASS.md` 截图（148 首页、152 线程、154 输入态、165 玻璃细节）。确认后可将 v0.7.0 + 新 update.json 发布为 latest。
2. 若要继续：Haze 2.x 真玻璃折射/AGSL 需要升 Kotlin 2.4.21 + Compose 1.13，本轮没有冒险改依赖栈；也可做长列表/录屏对比、FPS/功耗、Android 8-11 降级实测、暗色模式、push/pop 共享元素、rubber-band 滚动与触感分级。
3. 真实账号回归仍待做：5554 的 v0.5.0 linked 会话没有升级到 v0.6/v0.7；真实历史/发送/ACK/重连、AI key、OTA 实际升级、arm64 真机均未在本轮重测。
4. `update.json` 仍是 v0.6.0（latest 一致）；只有当 v0.7.0 发布时才更新，届时需要改 `update.json` 的 versionCode/sha/size/apkUrl/notes。

## 不要误读

- v0.7.0 尚未发布，线上 latest 仍 v0.6.0；README 顶部标注的 v0.7 是「本地候选」。
- 真实背景模糊 ≠ 完整 iOS 光学玻璃；没有 SF Pro/苹方/灵动岛/系统手势；无官方素材；关于页非官方声明仍在。
- QA 用 `/api/demo/seed`，5558 的 QR 没被扫；5554 的 `linked=true` 是 v0.5.0 时扫码留下，不是 v0.7.0 真实运行验证。
- 5558 的 Emulator 为只读临时实例，本轮结束已停止（见当前 job 状态），不会持久化用户数据。
