# Ctomall AI v1.15.0-compose QA（出站文件保留并显示原始文件名）

- 包：`com.ctomall.ai` · code **86** · `1.15.0-compose`
- APK：`release/CtomallAI-v1.15.0-compose.apk` · **69,522,042 bytes** · SHA-256 `77ad524b8c6e1f23439cc43a39fc0b72f59445c9e70dbaa205c7b0cb8d77f51d`
- 上一版 latest：v1.14.4-compose（code85）；同 release 签名。

## 本版改动
- `Store.sendMedia(chatId, filePath, mimeType, caption="", fileName: String?=null)`：乐观 `WebMessage.fileName` = 传入文件名（空白回退 `filePath.substringAfterLast('/')`）。
- `ChatScreen`：`onSendImage(path,mime,caption,fileName)`；`copyPickedFileToCache` 返回 `Triple(absolutePath, mime, displayName)`，通过 `contentResolver.query(uri, [OpenableColumns.DISPLAY_NAME])` 取原始显示名（失败回退 cache 文件名）；图片/文档选择器回调传入 fileName；WebApp 两处传 `store.sendMedia(..., fileName)`。
- `MessageBubble`：`msgType == "DOCUMENT"` 且 `fileName` 非空时，在气泡内显示 `📎 <文件名>`（bubbleMeta，单行省略）。
- `Wupp.sendMedia` 本地 WebMessage 同步写入 `fileName = file.name`（真实桥合同签名未变）。
- 测试：`outgoingDocumentUsesDocumentKindAndFilePlaceholder` 增 `file.name == "report.pdf"` 断言；总 **40/40**；不新增 ui-motion。

## 运行时验收（proto 在 5554 与 release 并存）
- 构建 `-Pproto=true` 成功；release v1.15.0 与 proto 安装成功；推入 `runtime-note.txt` 到 `/sdcard/Download/`（TXT）。
- Demo Maya Chen → Attach → `Document` → 系统 DocumentsUI 列出 `runtime-note.txt`（bounds [216,1003][557,1068]）→ 点选返回后 uiautomator 真实节点：
  - `text=[📎 runtime-note.txt]` bounds [850,2085][1116,2122]（原始文件名取自 OpenableColumns.DISPLAY_NAME）
  - `text=[📄 文件]` bounds [850,2128][1001,2190]
  - 状态 ticks content-desc `Read` bounds [1071,2196][1116,2241]
  - logcat 无 FATAL；截图 `screenshots/v150-demo-doc-name.png`
- 清理：卸载 proto、删除测试 TXT；release `com.ctomall.ai` 保持 v1.15.0-compose。边界：Demo 桥运行时验证（文件选择/文件名显示/状态链）；真实 Wupp 附件发送、服务端回执、OTA 待重新扫码。

### 追加：更新页真实下载/校验尝试（同 v1.15.0 code86，Round 21；未完成，不声称通过）
- 重装 proto → 更新页 → 点 `检查更新` → 真实结果 `发现新版本 1.15.0-compose` / notes / `下载并安装 1.15.0-compose`。
- 点击 `下载并安装 1.15.0-compose`：按钮立即进入禁用态并显示 `正在下载并校验…`，顶部检查按钮显示 `正在下载更新…`；焦点保持在 proto MainActivity；轮询到约 **155s**（26s + 5×8s + 25s）仍显示 `正在下载更新… / 正在下载并校验…`，未出现失败文案、未出现未知来源权限页/系统安装器、logcat 无 FATAL。因等待窗口内下载未完成，已停止等待并卸载 proto（release 仍为 v1.15.0，fresh QR 未动）。
- 结论：**真实下载已启动且下载中 UI 状态/按钮禁用生效，但下载耗时/完成、SHA-256 校验结果、未知来源权限、系统安装器、覆盖安装与应用内 OTA 全链路仍未验证**（可能为当前网络下载较慢；不计为通过）。

### 追加：Round 22 重试，下载/校验完成并进入未知来源权限页
- 重装 proto，更新页检查到 1.15.0-compose → 点 `下载并安装 1.15.0-compose`；按钮禁用并显示 `正在下载更新…`。
- 约 **105–120s** 后：焦点从 proto 切到系统 Settings（`com.android.settings.spa.SpaActivity`），界面真实显示 `Install unknown apps`、`Allow from this source` 及风险说明（uiautomator 实际节点）。按 UpdatesPane 代码路径，该设置页只在 `download(...).ok == true`（下载完成且大小/SHA-256 校验通过）且 `canInstall(context)==false` 时由 `PreviewUpdater.openInstallPermission` 打开。
- 未点击 `Allow from this source`、未进入 PackageInstaller/覆盖安装；测后按 Back、卸载 proto、恢复 release。截图 `screenshots/v150-proto-unknown-sources.png`。结论：真实 APK 下载 + 校验 + 未知来源权限跳转已运行验证；授权后系统安装器/覆盖安装/应用内 OTA 完整闭环仍未验证。

### 追加：Round 23 系统安装器真实打开（取消，不执行安装）
- proto 安装后 appops 预授权 `REQUEST_INSTALL_PACKAGES allow` → 更新页检查到 1.15.0 → 点 `下载并安装 1.15.0-compose`；约 **135s** 后焦点进入 `com.google.android.packageinstaller/.InstallStaging`，随后 `PackageInstallerActivity` 真实显示：`Ctomall AI`、**`Do you want to update this app?`**、`Cancel`、`Update`（uiautomator bounds：Cancel [655,1372][852,1534]，Update [852,1372][1056,1534]）；截图 `screenshots/v150-proto-installer.png`。
- **按 Back 取消，未点 Update**：未执行实际安装/覆盖/重启；测后卸载 proto，release 仍 v1.15.0-compose。结论：真实下载+校验+系统安装器确认页已验证；最终安装执行/安装后启动/应用内 OTA 完成态仍未验证。

### 追加：Round 24 点击 Update，系统安装器完成安装
- 重装 proto + appops 预授权 → 更新页下载（约 120s 到安装器）→ 系统确认页 `Do you want to update this app? / Cancel / Update` → 点击 `Update` → 系统显示 **`App installed.`**、`Done`、`Open`；截图 `screenshots/v150-proto-installed.png`。
- `dumpsys package com.ctomall.ai`：`versionName=1.15.0-compose`、`lastUpdateTime=2026-12-21 15:34:50`；点 `Open` 后焦点到 `com.ctomall.ai/com.ctomall.waweb.MainActivity`，uiautomator 真实显示 `Ctomall AI / Link Ctomall AI / Link this device… / Scan this QR code…`（fresh QR，数据保留）。
- 测后卸载 proto；release 保持 v1.15.0-compose。**验证了下载+校验+未知来源权限+PackageInstaller 确认+实际替换安装+安装后启动**；为同版本同签名覆盖（proto 演示包发起），未验证“旧版本→新版本跨版本升级/已登录 release 内发起”的完整场景，真实 Wupp 协议仍未扫码。

### 追加：Round 25 跨版本升级 1.14.4 → 1.15.0（proto 发起）
- 用 `adb install -r -d release/CtomallAI-v1.14.4-compose.apk` 把 release 降到 **1.14.4-compose**（同签名降级，fresh QR 数据无损）；重装 proto + appops 预授权 → 更新页检查到 1.15.0 → 下载约 180s 到系统安装器 → 确认页 `Ctomall AI / Do you want to update this app? / Cancel / Update` → 点 `Update`。
- 结果：系统 `PackageInstaller` `InstallSuccess` 界面真实显示 `App installed. / Done / Open`；`dumpsys package com.ctomall.ai`：`versionName=1.15.0-compose`、`lastUpdateTime=2026-12-21 15:40:56`（从 1.14.4 升级成功）。点 Open 后焦点短暂 null；卸载 proto、`am start` release 后 uiautomator 实际显示 `Ctomall AI / Link Ctomall AI / Link this device… / Scan this QR code…`（fresh QR 数据保留）。
- 结论：**跨版本（1.14.4→1.15.0）真实 OTA 流程已完整运行通过**（由 proto 演示包发起）；仍待验证的是“已登录 release App 自身发起”的场景，以及真实 Wupp 协议 E2E。
