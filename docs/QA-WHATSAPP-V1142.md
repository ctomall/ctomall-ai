# Ctomall AI v1.14.2-compose QA（Demo 群资料数据 + 群资料面板运行时验收）

- 包：`com.ctomall.ai` · code **83** · `1.14.2-compose`
- APK：`release/CtomallAI-v1.14.2-compose.apk` · **69,522,046 bytes** · SHA-256 `6c5963013ac594143b4cf15f75434bcb65a62cd9b056d3d29f3042f1e401eb14`
- 上一版 latest：v1.14.1-compose（code82）；同 release 签名。

## 本版改动（仅 Demo/预览桥）
- `DemoWhatsAppBridge.fetchGroupSummary(groupJid)`：之前恒 null；现在为 Demo 群 fixtures（`design`/`weekend`/`book-club`/`old-projects`）返回确定性 `GroupSummary`——subject=群名、description=`Demo group · local fixtures only`、participants 含 `Me (demo)`（管理员）+ 固定成员姓名/管理员（如 design: Aisha Khan 管理员、Maya Chen、Luca Bianchi、Elena Rossi），JID 形如 `member1@demo.local`；非群或未知 id 返回 null。
- 真实桥 Wupp 实现未改；release 正常连接真实账号时不受此数据影响（仅 DemoWhatsAppBridge）。
- 单测仍 **40/40**（无新增单测）；`versionCode 83 / 1.14.2-compose`；不新增 ui-motion。

## 运行时验收（proto=True 包在 5554 与 release 并存）
- 构建 `:waweb:assembleRelease -Pproto=true` 成功；安装 `com.ctomall.waweb`（0.1.0-webproto）与 release v1.14.2；Allow 通知权限 → Demo QR 页 `Explore demo chats` → Demo 首页。
- 打开 `Design Crew` 群 → ChatActionStrip chips 实际显示 `免打扰 / 归档 / 群资料` → 点 `群资料` → 面板真实显示（uiautomator 文本）：
  - `群资料`
  - `5 位成员 · 2 位管理员`
  - `Demo group · local fixtures only`
  - `Me (demo)` / `me@demo.local` / `管理员`
  - `Aisha Khan` / `member1@demo.local` / `管理员`
  - `Maya Chen` / `member2@demo.local`
  - `Luca Bianchi` / `member3@demo.local`
  - `Elena Rossi` / `member4@demo.local`
  - `关闭`
  - logcat 无 FATAL EXCEPTION；截图 `screenshots/v142-demo-group-info.png`（全部为 Demo 固定数据）。
- 测后 `adb uninstall com.ctomall.waweb` Success；release `com.ctomall.ai` 保持 **1.14.2-compose**。
- **边界**：本次群资料运行时验证走 DemoWhatsAppBridge（demo fixtures），验证了 Store.loadGroupSummary→GroupInfoSheet 的 UI/状态/成员姓名+JID+管理员 badge 渲染与关闭；**真实 Wupp `getGroupInfoJson` + `resolveParticipantNamesJson` 仍待重新扫码后验证**。

## 验证
- release 构建成功；单测 40/40；aapt2 确认 code83 / 1.14.2-compose；5554 安装 release v1.14.2 成功（保留 fresh QR 状态，未触碰数据）。
- 应用内 OTA 未测；真实协议/媒体/语音/附件/OTA 未验项延续。
