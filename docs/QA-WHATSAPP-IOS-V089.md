# v0.8.9-compose QA（线程顶栏重设计：头像 / 联系人 / 时区 / 国家当地时间）

- 设备（QA）：`emulator-5558`（只读 AVD，Android 16 x86_64，1080×2400，density 420，SwiftShader）
- 设备（真实账号实测）：`emulator-5554`（已授权、保留数据、未发送新消息）
- 应用：`com.ctomall.ai` / code 43 / `0.8.9-compose`；APK **33,703,136 bytes** / SHA-256 `740603a96c59183a2e63fb5ab5b970519bd3b5a3b3507d7acfab1702a8a62515`
- 功能脚本：[`tools/qa-whatsapp-ios-v089.ps1`](../tools/qa-whatsapp-ios-v089.ps1)（版本断言 0.8.9/code43；截图 490–507）
- 上一版：v0.8.8 code42。

## 1. 顶栏重设计

### 视觉结构

真实一对一会话的线程顶栏玻璃胶囊（`IosThreadScreen`）改为：

```
[←]  ┌──────────────────────────────────────────────┐  ┌──────────┐
     │ [CT 38dp]  ctomall-well            中国      │  │  视频 语音 │
     │            Asia/Shanghai · UTC+8   20:40     │  └──────────┘
     └──────────────────────────────────────────────┘
```

- **头像**：`IosAvatar` 从 29dp 提升到 **38dp**，颜色按 JID 稳定取色、首字母/中文首字（如 `CT`）。
- **联系人名称**：16sp SemiBold，单行省略（沿用 v0.8.8 的名称记忆/WAL 恢复，显示 `ctomall-well`）。
- **时区**：第二行 `IANA 时区 · UTC 偏移`（如 `Asia/Shanghai · UTC+8`），9.5sp muted。
- **对应国家与当地时间**：右侧两行：国家中文名（如 `中国`）+ `HH:mm`（如 `20:40`），15.5sp SemiBold；由 `java.time.ZoneId` 按夏令时规则计算。
- 时钟每 **30 秒** 刷新一次；页面重新进入会立即解析时区。
- 其它类型保持原语义副标题避免冒充真实信息：seed 仍显示 `QA seed · 非真实消息`，mock 显示 `QA Mock · 非真实账号`，群组显示 `群组 · 已关联设备`，未登录/缓存/离线保持原标签；这些场景不显示国家时间。

### 时区如何得到（本地只读，不联网）

1. `ContactLocales.resolve(context, chat.jid)`：
   - 直接 `@s.whatsapp.net`：取 JID 本地数字号码；
   - `@lid`：只读打开本应用 `files/wa_mobile.db`，查询 `lid_pn_mapping.phone_number WHERE lid = ?`（LID 本地部分，无 `@lid`）。只 SELECT，不写原生 DB、不改配对/会话。
2. 按号码的**最长国际呼叫码前缀**匹配国家/默认时区表（内置常见 70+ 国家/地区；例如 `86→中国/Asia/Shanghai`、`852→中国香港/Asia/Hong_Kong`、`61→澳大利亚/Australia/Sydney`、`1→美国加拿大/America/New_York` 等）。号码是 China +86 时，显示 `中国 / Asia/Shanghai · UTC+8`。
3. 若映射不存在/号码调用码未收录/群组 → `contactLocale=null`，退回原状态副标题，不显示错误时间（不会猜时区）。
4. 注意：多时区大国（美国/加拿大/澳大利亚等）按国家呼叫码只能给默认时区，不是按区号精确到城市；表未收录的号码不显示时间。当前 5554 两个真实会话都是 +86，显示中国时间，已实测。

## 2. 5554 真实顶栏验证（无新发送）

- 保留数据安装 v0.8.9（`adb install -r` Success，未清数据）。
- 打开 `ctomall-well` 线程，UI 节点：
  - `ctomall-well` bounds `[327,177][611,249]`
  - `Asia/Shanghai · UTC+8`
  - `中国` + `20:40`（截图时系统时间约 20:40，Asia/Shanghai）
- 裁切实拍（仅顶栏，1170×340）：[screenshots/508-apk-v089-thread-header.png](../screenshots/508-apk-v089-thread-header.png)。5554 仍 linked/open，5 会话、真实测试会话 9 条历史保留；没有发送任何消息。完整真实会话截图仅在 `%TEMP%\ctomall-real-account\v089-topbar.png`，未入库。
- 顶栏仍保留返回/视频/语音按钮角色描述；QA seed 线程不触发国家时间。

## 3. 功能 QA：35/35（5558）

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass -Force
.\tools\qa-whatsapp-ios-v089.ps1 -Serial emulator-5558 -ForwardPort 18790 -Fresh
```

- **35 assertions passed**，无 FATAL。
- 截图 `screenshots/490…507-apk-v089-ios-*.png`（490 首页 · 491 筛选 · 492 更多 · 493a/b 搜索 · 494 线程(seed 状态副标) · 495 未读 · 496 输入态 · 497 待发 · 498 对话框 · 499 更新 · 500 通话 · 501 联系人 · 502 设置 · 503 关联设备 · 504 AI 审阅 · 505 在线升级 · 506 旧版诊断 · 507 新聊天）。
- 发往 QA seed 的线程仍验：输入后发送箭头替换麦克风、not connected→queued、重试 attempts 1→移除；seed 仍标 `QA seed · 非真实消息`。
- 本轮只改顶栏展示（读号码映射、时区/时间计算、UI 文案）与新文件；未重跑 font13/anim0/dark/性能（v0.8.5 证据仍有效；大字体下长时区可能省略，未在本版专门测试）。

## 4. 发布后 OTA 实测

2026-12-20 v0.8.9 发布后在 5558 上用**官方 v0.8.8 APK (code42)** 实测：

1. `adb install -r -d release/CtomallAI-v0.8.8-compose.apk`，`pm clear`，`appops set com.ctomall.ai REQUEST_INSTALL_PACKAGES allow`，进入「我 → 更新、缓存与诊断 → 在线升级」。
2. 页面显示「发现新版本 0.8.9-compose / 当前 0.8.8-compose · code 42」、v0.8.9 顶栏说明与「一键升级」；截图 [510](../screenshots/510-apk-v089-ota-088-available.png)。
3. 点一键升级 → 下载/校验 → Android 系统安装器 [511](../screenshots/511-apk-v089-ota-088-installer.png) → 点 Update → 安装为 code43 [512](../screenshots/512-apk-v089-ota-088-installed.png)。
4. 点 Open → 「我 → 更新、缓存与诊断 → 在线升级」显示 `已是最新版本`、`当前 0.8.9-compose · code 43`、`latest: 0.8.9-compose · code 43`；截图 [513](../screenshots/513-apk-v089-ota-088-after.png)。
5. `dumpsys package`：`versionCode=43 minSdk=26 targetSdk=35`、`versionName=0.8.9-compose`；最近 3000 行 logcat 无 `ANR in com.ctomall.ai` / `FATAL EXCEPTION`。

注：appops 已允许，未重走首次授权分支（代码未改，证据见 v0.8.1 QA）。

## 5. 边界

- 原生发送阻塞仍在：`/api/session/send` 404、`/api/send`/`/api/quote` 只回 ok 无回写；v1.0.0 继续暂缓。本轮未发送真实消息。
- 时区依赖本机 `lid_pn_mapping` 和内置呼叫码表；美国等有多个时区的国家只显示默认时区，不保证精确到州/省；表的覆盖有限，未收录时回退状态副标题。
- 联系人头像仍是本地生成的 initials 彩色头像（桥不提供头像 URL）；不是 WhatsApp 真实头像。
- 未测真机 GPU/耗电、Android 8–11、字号 1.5–2.0、TalkBack 逐句；Haze2 仍撤回。
