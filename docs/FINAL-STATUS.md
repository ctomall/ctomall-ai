# Ctomall AI · 当前状态 / 已发布（v0.7.1-compose，2026-12-20）

> 当前 latest：**v0.7.1-compose (code 32)**；用户发来键盘弹起后「顶栏消失、空输入栏悬空」的实机截图后，已修复并发布。
> 上一版 v0.7.0-compose（code 31）保留 GitHub Release：Haze 真实背景模糊、Inter 字体、弹簧/触感。
> v0.5.0 的 5554 真实扫码 `linked=true/open` 会话全程未动；本轮在独立只读 AVD 5558 上验证。

## 当前最新发布

- **v0.7.1-compose (code 32)** · `com.ctomall.ai` · label `Ctomall AI` · 同主 App RSA 3072 证书 `f6163de8…d6a78a3`
- APK：`release/CtomallAI-v0.7.1-compose.apk` · **33,637,600 bytes** · SHA-256 `27c9b844e98c72211ea26d275757fe8e2b0aa69c874fcb090f32ddb48e7f6a1b`
- GitHub Release：`v0.7.1-compose`（非 pre-release，latest）；`update.json` = versionCode 32 / size 33637600 / SHA `27c9…a1b`。
- 文档/QA：`docs/V0.7.1-IME-FIX.md`、`docs/QA-WHATSAPP-IOS-V071.md`、`tools/qa-whatsapp-ios-v071.ps1`；截图 `166…182-apk-v071-*`，成功发送专项 `183/184/185/186-apk-v071-*`。

## v0.7.1 修复（本轮）

- **键盘/窗口**：`MainActivity` manifest 加 `android:windowSoftInputMode="adjustResize"`。v0.7.0 未声明 → 部分 OEM 默认 `adjustPan` 把整窗上移（顶栏被推出、消息贴状态栏、输入栏悬在键盘上方）。保留 `enableEdgeToEdge()` + `imePadding()`；aapt2 确认 manifest `windowSoftInputMode=0x00000010`。
- **发送即清空**：`sendDraft()` 点击发送立刻取文本并 `draft=""`，不等 `/api/send` 返回；失败仍进 outbox，成功仍 trackSent + 重拉 `/api/messages`；空白色草稿提交直接清空。
- **输入态**：`submitComposer()` 统一 触感→`editing=false`→`focusManager.clearFocus(force=true)`→`keyboard?.hide()`→`onSend()`；发送按钮与 IME 共用；`KeyboardOptions(imeAction=ImeAction.Send)` + `KeyboardActions(onSend=…)`；空 draft 发送箭头 38% 透明。
- **验证**：5558 上 `qa-whatsapp-ios-v071.ps1 -Fresh` → 34/34、无 FATAL；172 显示键盘态顶栏仍在、输入栏贴键盘；mock-bridge 成功发送专项：点按钮发送 → 气泡 `Phase 0 POC test reply` + 输入栏折叠+键盘关闭（183），重开空输入栏时头栏仍在（184），Gboard 发送 `IME send test` 成功（185），空编辑态 186 顶栏在屏内、输入栏贴键盘、箭头半透明。
- **诚实限制**：修复前 v0.7.0 在本地 5558 AVD 没有触发 adjustPan（该环境默认已 resize），所以没有本地重现用户实机那种画面；修复为显式 adjustResize + 输入态加固，需用户装 v0.7.1 在原机确认。成功发送专项为 QA mock，不是真实 WhatsApp。

## 上一版：v0.7.0-compose (code 31) — 仍保留 Release

- Haze 1.7.3 真实背景模糊（`iosGlass` = shadow/clip/hazeEffect + sheen/edge 高光）；tabs 用 `tabHaze`，线程用 `threadHaze`；Android 12+ RenderEffect + 旧系统 fallbackTint。
- Inter 可变字体（OFL，400/500/600/700）全壳生效；英文/数字更接近 SF Pro，中文 fallback 系统 Noto Sans SC。
- 底栏图标 spring 按压缩放 0.86 + TextHandleMove 触感、无 Material ripple；顶部圆钮/动作表/发送/麦克风触感；输入栏 `animateContentSize` spring。
- v0.7.0 的 34/34 QA 在 5558 通过（截图 148–165）；`docs/V0.7.0-LIQUID-GLASS.md`、`docs/QA-WHATSAPP-IOS-V070.md`。
- 边界：真实模糊已实现，但**没有完整 AGSL 折射/色散 shader**；高光/描边自绘；无 SF Pro/苹方、灵动岛或系统手势。

## 5554 真实会话（非本轮发送）与当前模拟器

- 5554 仍为 **v0.5.0-compose linked=true / status=open**，本轮没有重装/清数据；`/api/chats` 仍 4 条：3 条 QA seed + 真实 `ctomall-well`（`61496147103902@lid`，count=2；fromMe `Phase 0 POC test reply` read + incoming `收到`）。
- 这条真实消息不是本会话 v0.7.x 发送的；真实历史/ACK/重连未在 v0.7.1 上重验。
- 5556 首次 QA 时被另一个会话切走，之后没有占用。5558 只读 AVD（whaleness-clean，1080×2400）为 QA 环境，验证结束已 `emu kill`；仅 5554 的 forward `18788` 保留。
- QA 用 `/api/demo/seed`，5558 的 QR 未被扫；5554 的 linked 来自之前真实扫码，不是 v0.7.1 运行验证。

## 下一步 / 待用户

1. 用户把 v0.7.1 装到原机复测：键盘弹起时顶栏应保持固定，输入栏贴键盘；发送后输入栏立刻折叠；Gboard 发送键触发发送。若 OEM 仍 pan，请回传手机型号/系统版本/键盘状态。
2. 若继续：Haze 2.x 真折射需升 Kotlin 2.4.21 + Compose 1.13（未冒险改依赖栈）；可做长列表/录屏对比、FPS/功耗、Android 8–11 降级、暗色模式、push/pop 共享元素与滚动回弹。
3. 真实账号在 v0.7.x 上的历史/发送/ACK/重连、AI key、OTA 实际下载安装、arm64 真机均未测。
