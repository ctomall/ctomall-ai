# WhatsApp 风格 Android 客户端 · 自动验收（v0.5.0-compose）

- 设备：`emulator-5554`，Android 16 x86_64，1170×2532，应用 `com.ctomall.ai` / code 29 / `0.5.0-compose`
- 脚本：[`tools/qa-whatsapp-android.ps1`](../tools/qa-whatsapp-android.ps1)
- 运行方式（Windows PowerShell 5.1，脚本为 UTF-8 BOM；`-Fresh` 会清空模拟器上的 App 数据并注入 QA seed）：

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass -Force
.\tools\qa-whatsapp-android.ps1 -Serial emulator-5554 -Fresh
```

- 最后一次结果：**QA SUMMARY: 41 assertions passed**，当前 App 进程无 `FATAL EXCEPTION`。
- 说明：`-Fresh` 后主界面自动启动桥，脚本等 `/api/session` 到 `status=idle + net=tcp ok` 才 POST `/api/demo/seed`；该 seed 是 QA-only 回放，不是真实 WhatsApp 账号。
- 脚本在 `uiAutomator` 的 `text` / `content-desc` 上断言，并顺手保存 `screenshots/107...128...` 中的 v0.5.0 截图。

## 断言明细

| # | 断言 | 证据 |
|---:|---|---|
| 1 | 主包进程存在 | pid 存在 |
| 2 | 首页可见 `WhatsApp` | bounds [45,181][888,263] |
| 3 | 三个 filter chips：全部 / 未读 / 群组 | 可访问节点 |
| 4 | 底部四个 tab：聊天 / 更新 / 社群 / 通话 | content-desc |
| 5 | 未登录时明确标注「桥内测试数据，不是真实 WhatsApp 消息」 | 绿色提示条 |
| 6 | FAB「新聊天」可访问 | content-desc |
| 7 | 未读过滤含阿哲 | 本地 unseen 计数 |
| 8 | 未读过滤含妈妈 | 本地 unseen 计数 |
| 9 | 未读过滤含设计组 | 本地 unseen 计数 |
| 10 | 群组过滤只有设计组 | JID `@g.us` |
| 11 | 线程底部有 WhatsApp 风格输入栏 | `语音消息` bounds |
| 12 | 线程显示桥内 incoming/outgoing 原文 | 周五的票买好了 / 几点场？ / 19:40，万达 6 号厅 |
| 13 | 线程显示「未登录 · 桥内数据」 | 线程顶栏 |
| 14 | 打开线程后该会话不再出现在未读 | 返回首页后未读筛选 |
| 15 | 搜索页可见提示「搜索联系人、会话摘要或 JID」 | 搜索页 |
| 16 | 搜索 `861` → `聊天 · 2 个结果`，阿哲 + 妈妈 | 本地 name/lastText/jid 匹配 |
| 17 | 第一次返回只收键盘，仍停留搜索 | 结果仍可见 |
| 18 | 新聊天页可见「最近聊天」 | FAB 打开 |
| 19 | 新聊天页写明未接联系人/建聊接口 | 页面说明 |
| 20 | 设置页可见「桥接与设备」 | 溢出菜单 → 设置 |
| 21 | 设置页桥接状态：在线 · linked=false · 3 个会话 | 实时快照 |
| 22 | 设置页有「AI 草稿与运行回执」「更新、缓存与诊断」 | 入口仍可达 |
| 23 | 关联设备页可见「关联 WhatsApp 到本机桥」 | 点击「关联设备」 |
| 24 | 桥接页显示真实 native 版本 + 本地 API 地址 | `native: glassbridge 0.2.0 (android x86_64) … 127.0.0.1:8788` |
| 25 | 桥接页显示「桥在线 · linked=false · status=idle」 | 实时快照 |
| 26 | AI 审阅页仍可达，显示「你点头，才算数。」 | 更多 → AI 审阅 |
| 27 | 更新/诊断页仍可达，显示「信任，要看得见。」 | 设置 → 更新、缓存与诊断 |
| 28 | 关于页显示 `com.ctomall.ai · 0.5.0 · code 29` | 旧 ProfileScreen 动态版本 |
| 29 | 更新 tab 可见「我的状态」 | 底部 tab |
| 30 | 更新 tab 为空并说明未接接口：「还没有状态更新」 | 不伪造数据 |
| 31 | 社群 tab 为空：「还没有社群」 | 不伪造数据 |
| 32 | 通话 tab 为空：「还没有通话记录」 | 不伪造数据 |
| 33 | 输入文字后出现发送按钮 | content-desc 从 `语音消息` → `发送消息` |
| 34 | 未登录发送失败进入待发，不伪造已发送 | 琥珀色 `等待发送 · 点击重试或移除` 气泡 |
| 35 | 失败后待发气泡可见且输入框清空 | `wa test queued` 仅 1 个文本节点（气泡） |
| 36 | 待发对话框标题「待发送消息」 | 点击待发气泡 |
| 37 | 对话框有立即重试 / 移除 / 关闭 | 三个按钮 |
| 38 | 对话框展示桥真实错误：`尚未发送。尝试 0 次 · HTTP 400: {"error":"not connected"}` | 来自 `/api/send` 的真实响应 |
| 39 | 重试后 attempts 递增到 1，并显示下次自动重试时间 | `尝试 1 次 · … · 下次自动重试 HH:mm` |
| 40 | 移除后待发气泡消失 | 不残留假消息 |
| 41 | 当前 App 进程无 `FATAL EXCEPTION` | `adb logcat -d --pid=<appPid>` |

## 非本轮自动验收 / 仍需真实条件

- 真实 WhatsApp 账号扫码（`linked=true`）、历史同步、真实发送成功、真实 ACK 与断线重连。本轮 `linked=false`，3 个会话是 `/api/demo/seed`。
- QR 状态需网络/relay 配合；本轮未重跑 `hasQr` 页面的真实二维码截图。代码路径仍是已有 `BridgeApi.loadQrPng()` + `snapshot.hasQr` 轮询。
- 真实 AI provider key 生成/审批、GitHub OTA 实际升级、arm64 真机运行未在本轮重测。
- 「1:1」是视觉语言和交互结构的高保真还原，不是像素级/官方素材复制，详见 [`V0.5.0-WHATSAPP-BRIDGE.md`](V0.5.0-WHATSAPP-BRIDGE.md)。
