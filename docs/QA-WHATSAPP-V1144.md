# Ctomall AI v1.14.4-compose QA（Demo 号码查询 + 新建聊天号码查询运行时验收）

- 包：`com.ctomall.ai` · code **85** · `1.14.4-compose`
- APK：`release/CtomallAI-v1.14.4-compose.apk` · **69,522,046 bytes** · SHA-256 `3aac32916c419cd370df34971eb9579d273bb7abe56728c8a1419f338179784b`
- 上一版 latest：v1.14.3-compose（code84）；同 release 签名。

## 本版改动（Demo/预览桥）
- `DemoWhatsAppBridge.verifyPhoneNumbers(phonesCsv)`：之前恒 emptyList；现在按逗号/空白拆分非空查询：普通号码→`PhoneLookupResult(query, jid="member1@demo.local", isIn=true, businessName="Demo on WhatsApp")`；含 `0000`→`isIn=false, jid="unregistered@demo.local"`。真实 Wupp `verifyNumbersOnWhatsApp` 不变；单测仍 40/40；不新增 ui-motion。

## 运行时验收（proto 包在 5554 与 release 并存；仅 Demo 数据）
- 构建 `-Pproto=true`；安装 release v1.14.4 与 proto；Allow 通知 → Explore demo chats → 首页 → 点 `New chat`（content-desc，bounds [906,192][978,264]）。
- StartChatSheet 真实显示：`Start a chat`、手机号 EditText bounds [60,633][1110,825]、标签 `手机号（逗号分隔，带国家码）`、`查询号码是否在 WhatsApp`、`同步联系人`。
- 点输入框键入 `15551234567` → 收起键盘 → 点查询；uiautomator 实际节点：
  - EditText text `15551234567`
  - `查询结果 · 点按已存在的会话可打开`
  - **`15551234567 · 在 WhatsApp · Demo on WhatsApp`** bounds [66,1054][1104,1110]
  - logcat 无 FATAL；截图 `screenshots/v144-demo-phone-query.png`（Demo 固定数据 + 测试号码）
- 清理：卸载 proto；release `com.ctomall.ai` 保持 v1.14.4-compose。
- 边界：本次验证的是 DemoWhatsAppBridge → Store.lookupPhoneNumbers → StartChatSheet 结果渲染；真实 `verifyNumbersOnWhatsApp`、真实联系人同步、真实应用内 OTA 仍待 release 重新扫码。号码为测试号，非真实联系人。

### 追加：更新页真实联网检查运行时验收（同 v1.14.4 code85，Round 19；不改代码）
- 重装 proto 0.1.0-webproto；Allow → Explore demo chats → 点底栏 `更新`（text bounds [552,2388][618,2436]）→ UpdatesPane 显示 `更新`、`Ctomall AI · v0.1.0-webproto（code 1）`、`自动检查发现新版本 1.14.4-compose`（HTTP auto-check 已生效）、`检查更新`。
- 点 `检查更新` → **真实联网请求 GitHub latest update.json**（PreviewUpdater.check）→ 约 7s 后 UI 真实显示：`发现新版本 1.14.4-compose`、release notes（`# Ctomall AI v1.14.4-compose · Demo 号码查询 + 运行时验收 …`）、`下载并安装 1.14.4-compose` 按钮；logcat 无 FATAL。
- 截图 `screenshots/v144-demo-update-check.png`（Demo 数据 + 线上公开 release notes）。未点击下载/安装（避免在 proto 演示包上安装 release APK），**真实下载安装/应用内 OTA 仍未测**。
- 清理：卸载 proto；release `com.ctomall.ai` 保持 v1.14.4-compose。边界：验证了 UpdatesPane 的检查更新网络/结果渲染（线上真实 manifest），不代表 OTA 全链路已验证。
