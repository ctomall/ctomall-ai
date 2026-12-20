# v0.8.7-compose QA（发送未确认状态：ok ≠ 已送达）

- 设备：`emulator-5558`（只读 AVD `whaleness-clean`，Android 16 x86_64，1080×2400，density 420，SwiftShader）
- 应用：`com.ctomall.ai` / code 41 / `0.8.7-compose`；APK **33,686,752 bytes** / SHA-256 `da83147984125bce201504ee245a7041f7d2d791fc3663a6ca9e3f73fe1afb62`
- 功能脚本：[`tools/qa-whatsapp-ios-v087.ps1`](../tools/qa-whatsapp-ios-v087.ps1)（版本断言 0.8.7/code41；截图 430–447）
- 上一版：v0.8.6 code40（空名称回退）。

## 1. 本版改动

真实账号回归发现原生 `/api/send` 只返回 `{"ok":true}`、没有 `/api/messages` 回写或 ACK；旧客户端会用本地 `sent` 气泡永久显示“已交给桥”。v0.8.7 只做客户端诚实性收尾：

- `OutboxStore.expireUnconfirmed(context, jid, now, timeoutMs=20_000)`：`state=="sent"` 且距 `createdAt` ≥20 秒仍无回写 → `state="unconfirmed"`，`lastError` 记录“没有 /api/messages 回写或 ACK”。线程页每次 2 秒轮询后调用。
- `reconcile` 状态集加入 `unconfirmed`：若稍后桥回写到达，仍会升级为 `delivered/read`（不会永久锁死）。`markSent/trackSent` 重试时重置 `createdAt`，避免旧 queued 消息重试后立即被判超时。
- UI：unconfirmed 项走琥珀色提示气泡，文本 **“未确认送达 · 点击查看或移除”**。点击弹窗标题 **“发送未确认”**，说明“桥接已接受请求，但 20 秒内没有回写/ACK，这不代表已送达，消息可能未发送”，按钮 **再试一次 / 移除 / 关闭**。没有伪造成 delivered/read。
- queued 失败路径、`立即重试`、原 15/300 秒退避、`移除` 和 ACK 映射保持。普通消息/语义/布局/性能/OTA 未改。

## 2. 功能 QA：35/35

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass -Force
.\tools\qa-whatsapp-ios-v087.ps1 -Serial emulator-5558 -ForwardPort 18790 -Fresh
```

- **35 assertions passed**，无 FATAL。
- 截图 `screenshots/430…447-apk-v087-ios-*.png`（430 首页 · 431 筛选 · 432 更多 · 433a/433b 搜索 · 434 线程 · 435 未读 · 436 输入态 · 437 待发 · 438 待发对话框 · 439 更新 · 440 通话 · 441 联系人 · 442 设置 · 443 关联设备 · 444 AI 审阅 · 445 在线升级 · 446 旧版诊断 · 447 新聊天）。
- 失败路径仍验：`not connected` → 琥珀 queued 气泡“等待发送 · 点击重试或移除” → attempts 0→1 → 移除后消失。
- v0.8.5 上已重跑的 font13 / animator0 / dark 各 35/35 仍适用（v0.8.7 只改发送状态展示）；未重跑性能（滚动/绘制未改，v0.8.5 三轮性能证据仍有效）。

## 3. 真实账号上的未确认状态验证（5554，已授权范围）

- 在用户授权的 5554 上保留数据安装 v0.8.7（`adb install -r` Success；未清数据、未发送新消息）；17 秒后 linked/open，5 会话、真实测试会话 9 条历史不变。
- 打开真实测试会话，旧的 UI 测试消息 `v1.0.0-real-account-regression-test`（原 outbox `state=sent`，无回写）在轮询后自动变为 `state=unconfirmed`。
- UI 验证：出现唯一 `未确认送达 · 点击查看或移除` 文本；点击后对话框显示“发送未确认”、说明文字、`再试一次` / `移除` / `关闭`。已点关闭，未点再试/移除；没有再调用 `/api/send`，也未新增 outbox 项。
- 状态：5554 结束 v0.8.7 code41，linked=true/open，chats=5，真实测试会话 messages=9。私有截图保存在本机 `%TEMP%\ctomall-real-account\v087-unconfirmed-bubble.png`（未入库）。
- 原生发送/路由阻塞仍在（Round 11 取证）：`/api/session/send` 404、`/api/send` 与 `/api/quote` ok 无回写；因此 v1.0.0 暂缓，不把本客户端状态改进当作发送修复。

## 4. 发布后 OTA 实测

2026-12-20 v0.8.7 发布后在 5558 上用**官方 v0.8.6 APK (code40)** 实测：

1. `adb install -r -d release/CtomallAI-v0.8.6-compose.apk`，`pm clear`，`appops set com.ctomall.ai REQUEST_INSTALL_PACKAGES allow`，进入「我 → 更新、缓存与诊断 → 在线升级」。
2. 页面显示「发现新版本 0.8.7-compose / 当前 0.8.6-compose · code 40」、v0.8.7 未确认状态说明与「一键升级」；截图 [450](../screenshots/450-apk-v087-ota-086-available.png)。
3. 点一键升级 → 下载/校验 → Android 系统安装器 [451](../screenshots/451-apk-v087-ota-086-installer.png) → 点 Update → 安装为 code41 [452](../screenshots/452-apk-v087-ota-086-installed.png)。
4. 点 Open → 「我 → 更新、缓存与诊断 → 在线升级」显示 `已是最新版本`、`当前 0.8.7-compose · code 41`、`latest: 0.8.7-compose · code 41`；截图 [453](../screenshots/453-apk-v087-ota-086-after.png)。
5. `dumpsys package`：`versionCode=41 minSdk=26 targetSdk=35`、`versionName=0.8.7-compose`；最近 3000 行 logcat 无 `ANR in com.ctomall.ai` / `FATAL EXCEPTION`。

注：appops 已允许，未重走首次授权分支（代码未改，证据见 v0.8.1 QA）。

## 5. 边界

- 原生 `glassbridge 0.2.0` 发送实现仍不可用；v0.8.7 只把本地状态做得更诚实、可移除/可再试，不能保证消息发送或送达。
- 尚未验证真实新入站、真实长时断网重连、真实 AI key、真机 GPU/耗电、Android 8–11、字号 1.5–2.0、TalkBack 逐句听写；Haze2 仍撤回。
- 5554 上既有 3 个 QA seed 假会话仍在；真实测试会话为 `@lid` 且桥名称 null（客户端回退显示 +61…）。
