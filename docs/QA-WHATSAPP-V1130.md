# Ctomall AI v1.13.0-compose QA（/ui-motion 第三期：底部 Tab 内容切换过渡）

- 包：`com.ctomall.ai` · code **79** · `1.13.0-compose`
- APK：`release/CtomallAI-v1.13.0-compose.apk` · **69,505,658 bytes** · SHA-256 `0f4a842eb017e55503770908a7d159072f96b19f187077e3db814a45c5a92671`
- 签名：同 release 证书 `f6163de8…d6a78a3`；上一版 latest：v1.12.1-compose（code78）。

## /ui-motion 选型/提示词（第三期，独立一个动效）
- 选型：参考 NAV-01（底部弹窗/底部导航切换）——底部 tab 切换时内容不应硬切；**具体过程/参数为库外推导，非原版提示词**。
- 六段式（要点）：【效果】底部 Tab 内容切换（Fade + Subtle Scale）；【触发】compact 底栏 selected HomeTab 改变（聊天/更新/设置）；【过程】新内容 alpha 0→1 + scale 0.985→1（220ms cubic 默认 tween），旧内容 alpha 1→0（120ms fadeOut）并行；仅一个内容层；【结束】停在 scale=1/alpha=1；无布局跳变；【参数】`MotionTokens.PAGE_FADE_MS=220, PAGE_FADE_OUT_MS=120, PAGE_SCALE_FROM=0.985f`；【约束】`AnimatedContent` 只动画 opacity/scale（transform/opacity）；reduced-motion 时 `tween(0)` 瞬时；不阻塞输入；【不要】硬切、整页位移、改变宽高、遮挡/闪烁、reduced-motion 仍播放。
- 实现：`Motion.kt` 增三常量；`WebApp.kt` HomeSurface 捕获 `LocalReduceMotion.current`；compact `Box(weight 1f)` 内 `AnimatedContent(targetState=homeTab, transitionSpec={fadeIn+PAGE_SCALE_FROM scaleIn togetherWith fadeOut}, label="homeTabContent")` 包裹 UpdatesPane/SettingsPane/chatList/ChatScreen 分支。
- 验收：代码层仅 opacity/scale、200–450ms（220ms）/fadeOut 120ms、reduced-motion tween(0) ✅；**运行时视觉/手感/连续切换未实测**（5554 未重配，未登录看不到底栏）⚠️。
- `MotionTest` 新增 `pageTransitionParametersStayWithinMotionBudget`（PAGE_FADE_MS/PAGE_FADE_OUT_MS/PAGE_SCALE_FROM/NAV_FADE_MS 范围）；总 **37/37**。
- 本版不新增桥功能；保留 v1.12.1 语音播放、v1.12.0 出站图片、v1.11.1 群资料、v1.11.0 底部导航/Bottom Tab Pop、v1.10.0 Reaction Pop 与既有全部能力。

## 验证
- release 构建成功；单测 **37/37**；aapt2 确认 code79 / 1.13.0-compose。
- 5554 仍停 fresh QR（未重配）→ Bottom Tab 内容过渡运行时未实测；本轮 `adb install -r` v1.13.0 → `Success`，`versionName=1.13.0-compose`、UI `Link Ctomall AI` + fresh QR ImageView、FGS `isForeground=true`；应用内 OTA 未测。
- 限制/未验：运行时动效视觉/60fps/连续点击；真实协议/媒体/动画/UI 运行时与应用内 OTA 仍待重配补测；既有环境项如实保留。
