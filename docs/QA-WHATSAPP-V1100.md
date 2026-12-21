# Ctomall AI v1.10.0-compose QA（/ui-motion：Reaction Pop 表情反应弹出）

- 包：`com.ctomall.ai` · code **74** · `1.10.0-compose`
- APK：`release/CtomallAI-v1.10.0-compose.apk` · **69,489,274 bytes** · SHA-256 `fa8a141a05a66447113249206a8d02fc928b9c3d54cfbc22affb84079e373b7b`
- 签名：同 release 证书 `f6163de8…d6a78a3`；上一版 latest：v1.9.0-compose（code73）。

## /ui-motion 输出

### 选型
- **CMT-01「长按表情回应」**（通知/评论/聊天主题）——回应应即时、有生命感地出现在消息气泡上，正好对应 v1.7.0 已接桥的 `MESSAGE_REACTION/sendReaction` 真实数据回写。
- **重要**：库中 CMT-01 只有公开简介（原版提示词未公开），本实现的具体参数与过程为 **库外推导（推导，非原视频提示词）**。

### 六段式提示词（推导）
【效果】Reaction Pop — 消息气泡底部 reactions 聚合条的弹出反馈
【触发】`MessageChanged.reactions` 到达（自己或对方添加/更新表情，或乐观本地回写）导致 reactions key 变化时；删除后清空不播
【过程】0ms：scale=0.72、alpha=0；0–180ms：alpha 0→1（cubic-bezier(0.22,1,0.36,1)）；同时 spring(stiffness=500, damping=0.55) 将 scale 0.72→1（轻微 overshoot 回落稳定）；仅一条聚合条，无 stagger
【结束与反馈】停在 scale=1、alpha=1；最终标签 e.g. `👍 2  ❤️`；不阻塞长按/点击/菜单；重复触发会取消并重新开始（Animatable 可重入）
【参数】`MotionTokens`: REACTION_SCALE_FROM=0.72f；REACTION_STIFFNESS=500f；REACTION_DAMPING=0.55f；REACTION_FADE_MS=180；ease-out (0.22,1,0.36,1)（全部外置常量）
【约束】Compose 原生 `Animatable` + `graphicsLayer { scaleX/scaleY/alpha }`，只动 transform/opacity；不改布局/文字内容；60fps 目标；`LocalReduceMotion`（系统 `Settings.Global.ANIMATOR_DURATION_SCALE == 0`）时直接 snap 到终态
【不要】瞬间出现/硬切、位移或改宽高、整页重排、遮挡文字、快速连点叠加、reduced-motion 仍播放

### 实现位置
- `ui/Motion.kt`：`MotionTokens` + `reactionSummaryLabel(reactions)`（按 emoji 计数聚合，如 `👍 2  ❤️`）
- `ui/Theme.kt`：新增 `LocalReduceMotion`（由 `Settings.Global.ANIMATOR_DURATION_SCALE` 读取，remember）；`WaWebTheme` 用 `CompositionLocalProvider(LocalWaPalette, LocalReduceMotion)` 提供
- `ui/ChatScreen.kt`：`ReactionSummary` composable（`Animatable(1f)` scale/alpha，`LaunchedEffect(key, reduceMotion)`，`coroutineScope` 并行 tween 淡入 + spring 缩放，`Modifier.graphicsLayer`）；`MessageBubble` 的 reactions 块改用该组件
- 测试 `MotionTest`：聚合标签重复 emoji 计数/单个/空；总单测 **34/34**
- `versionCode 74 / 1.10.0-compose`

## 验收清单（逐条）
1. 触发即时、无 1 帧闪跳 — 代码路径：key 变化即 `LaunchedEffect` 启动；**运行时肉眼未验**（5554 未重新扫码，无已登录会话可收/发 reaction）⚠️
2. 时长在 200–450ms 量级、有 ease-out/spring 非直线 — 淡入 180ms cubic-bezier(0.22,1,0.36,1)、缩放 spring(500,0.55)（约 200–350ms 收敛）— 参数/代码通过 ✅；实机手感未验 ⚠️
3. 只动 transform/opacity，不引起布局跳动/遮挡 — `graphicsLayer` 仅 scale/alpha；reaction 条位置不变 — 代码通过 ✅
4. 连续快速触发不叠加错乱、可重入 — `Animatable` 在 key 变化时取消旧协程并 snap/重播；无外部累积状态 — 代码通过 ✅（运行时连点未验 ⚠️）
5. reduced-motion 退化为瞬时终态 — `LocalReduceMotion` 由 animator scale 0 判定，直接 snapTo(1f) — 代码通过 ✅；系统设置切换实时性未验（remember 仅读一次，重启/重组内有效）
6. 文字/可点击区域不被遮挡、交互不阻塞 — 动画仅作用于原有 Text；长按/菜单/复制等点击逻辑未改 — 代码通过 ✅
7. 业务状态与最终数据一致 — reactions 由桥事件/Store 驱动，动画结束 scale=1/alpha=1；聚合标签 `MotionTest` 通过 ✅

## 验证
- release 构建成功；单测 **34/34**（新增 MotionTest 2；其余 32）；aapt2 确认 code74 / 1.10.0-compose。
- 5554 仍未重新扫码（fresh QR）；**Reaction Pop 的运行时视觉/真实桥 reactions 触发未实测**。本轮 `adb install -r` v1.10.0 → `Success`；启动后 `versionName=1.10.0-compose`、UI 仍为 `Link Ctomall AI` + fresh QR ImageView、FGS `isForeground=true`；应用内 OTA 未测。未实现原库其他动效（顶部消息横幅/撤销提示条/加载失败重试等）——按技能规则一次只做一个动效，其余后续逐个验收。

## 限制/未验
- Reaction Pop 运行时视觉/手感/60fps 未实测；动画触发依赖已存在的真实桥 MESSAGE_REACTION 路径（对方入站事件仍未由第二客户端实测；本地乐观回写会触发动画）。
- reduced-motion 仅读系统 animator duration scale（不单独提供 App 内开关）；切换后可能需重建 Compose 视图才更新。
- 其余 v1.7–v1.9 未验项不变（5554 需扫码重配；真实消息操作/媒体下载/联系人调用/应用内 OTA 待补）；既有环境项如实保留；独立第三方客户端。
