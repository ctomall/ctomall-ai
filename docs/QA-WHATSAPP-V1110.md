# Ctomall AI v1.11.0-compose QA（底部导航 聊天/更新/设置 + /ui-motion Bottom Tab Pop）

- 包：`com.ctomall.ai` · code **75** · `1.11.0-compose`
- APK：`release/CtomallAI-v1.11.0-compose.apk` · **69,505,658 bytes** · SHA-256 `bee18c1992ab66b18fb222440be99428d89a37de6f66533f5262145c187e046e`
- 签名：同 release 证书 `f6163de8…d6a78a3`；上一版 latest：v1.10.0-compose（code74）。
- 需求来源：用户问“为什么没有底部导航栏？”；此前手机端只有顶部分类 chips，宽屏才有左 Rail。

## 本版改动

### 底部导航（手机 compact 布局）
- `Components.kt` 新增 `enum HomeTab { Chats("聊天"), Updates("更新"), Settings("设置") }` 与 `WaBottomNav(selected,onSelect)`：三 tab 等宽、`Role.Tab`、图标 ChatBubbleOutline / SystemUpdateAlt / Settings + 标签。
- `HomeSurface`（WebApp.kt）新增 `homeTabName`（rememberSaveable）；compact 布局改为 `Column { Box(weight 1f) { when(homeTab) ... } ; WaBottomNav }`：
  - **聊天**：activeChat==null 显示 ChatListPane；有 active chat 显示 ChatScreen 且**隐藏底栏**（WhatsApp 式沉浸）。
  - **更新**：`UpdatesPane` 新页面——标题/当前版本(code)、自动检查说明、`AutoUpdateScheduler.availableVersion` 提示、检查更新 → 发现新版本/说明/下载并校验/系统安装器/权限提示/已是最新/失败，完整复用 PreviewUpdater 流程。
  - **设置**：`SettingsPane` 新页面——版本 Pill、协议桥说明、联系人“同步联系人”（Store.syncContacts + Snackbar）、自动更新说明、通知与隐私说明（AES-GCM/锁屏脱敏/旧 DB 限制）、独立第三方客户端声明。
- 宽屏（≥800dp）保持左 Rail + 双栏布局不变；原“更多”⋮ → `RealAccountSheet`（更新/关闭）继续保留；更新通知/横幅仍打开该 sheet。
- 已知：UpdatesPane 与 RealAccountSheet 的检查/下载逻辑目前为两处实现（功能一致）；底部导航无页面切换转场（仅选中态动效）；设置页为信息展示+同步联系人，不含可切换开关；demo 模式 compact 也会显示底栏（demo 更新页检查真实 GitHub）。

### /ui-motion 第二期独立动效：Bottom Tab Pop
- 选型参考 NAV-01/NAV-03（底部导航主题）——选中 tab 的图标 pill 应有即时弹性反馈；**具体过程/参数为库外推导，非原版提示词**。
- 六段式（要点）：【触发】点击底栏 tab / selected 改变；【过程】selected 图标 pill `scale 0.92→1`（spring stiffness=500, damping=0.62）+ 背景指示 alpha 0→0.14（200ms）；未选中回 0.92；仅一个 pill 变化，无 stagger；【结束】停在 scale=1、alpha 指示完整；【参数】`MotionTokens.NAV_ICON_SCALE_FROM=0.92f, NAV_STIFFNESS=500f, NAV_DAMPING=0.62f, NAV_FADE_MS=200`；【约束】`animateFloatAsState` + `graphicsLayer` scale/alpha，仅 transform/opacity；`LocalReduceMotion` 时 tween(0) 瞬时；【不要】硬切/位移/改宽高/遮挡/连点叠加。
- 实现：`Motion.kt` 新增 NAV_*；`Components.kt WaBottomNav` 用 `animateFloatAsState` scale + indicatorAlpha，`graphicsLayer` scale、`background(accent.copy(alpha=0.14f*indicatorAlpha))`。
- 验收：代码层仅 scale/alpha、200ms + spring、可重入（animateFloatAsState 目标值变化自动取消旧动画）、reduced-motion tween(0) ✅；**运行时视觉/手感/60fps 未实测**（5554 未重配，登录前无底栏）⚠️。

## 测试/构建

- 单测仍 **34/34**（未新增纯函数；`MotionTokens` 复用、无行为单测）；release 构建成功；aapt2 确认 code75 / 1.11.0-compose。
- 5554 仍停在 fresh QR（未重新扫码）→ **底部导航/更新页/设置页/Bottom Tab Pop 运行时未实机验证**；本轮 `adb install -r` v1.11.0 → `Success`，启动后 `versionName=1.11.0-compose`、UI `Link Ctomall AI` + fresh QR ImageView、FGS `isForeground=true`；**应用内 OTA 未测**。
- 未验：底栏在真实会话列表上的布局/安全区/手势、聊天打开隐藏底栏、更新/设置页滚动与操作、reduced-motion 切换实时性、真实 OTA。

## 已知限制

- 底栏仅 compact（手机竖屏/窄屏）；宽屏仍左 Rail 且仅聊天可用，未统一成底部 tab。更新/设置页面没有页面转场动效（按技能一次只做一个动效：本期为 Bottom Tab Pop）。
- 真实协议相关未验项延续：5554 需重新扫码；v1.7.0 真实消息操作、v1.8.0 真实媒体下载、v1.9.0 真实号码查询/同步/群资料、v1.10.0 Reaction Pop 运行时、群资料 UI/新号码建会话/媒体出站发送/语音播放均待补；旧协议数据未加密/环境项如实保留。
