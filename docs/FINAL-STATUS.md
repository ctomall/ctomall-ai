# Ctomall AI · 当前状态 / 待用户输入（v0.6.0-compose，2026-12-20）

> 当前最新版本为 v0.6.0-compose（code 30），已发布 GitHub Release `v0.6.0-compose` 且为 latest；更新的清单是 `/releases/latest/download/update.json`。
> 用户要求「使用安卓原生的方式 1:1 还原 iOS 版本的 WhatsApp」，途中指出 App Store 截图不是最新；已改按 WABetaInfo 2026-07 至 12 的 iOS Liquid Glass 截图重做 Compose 主壳。
> v0.5.0 时已真实扫码一次（5554：linked=true/open），但真实历史/收发/ACK 仍未回归；本轮 QA 在独立 5556 上用 seed。

## 当前本地交付

- **v0.6.0-compose (code 30)** · applicationId `com.ctomall.ai` · label `Ctomall AI` · 与主 App 同 RSA 3072 证书 `f6163de8…d6a78a3`
- APK：`release/CtomallAI-v0.6.0-compose.apk` · 33,102,976 bytes · SHA-256 `63988d4cbfed3708e1decb2484a97094facdbf2e179d4843ed3c228cbeeab3cb`；GitHub Release 资产：<https://github.com/ctomall/ctomall-ai/releases/download/v0.6.0-compose/CtomallAI-v0.6.0-compose.apk>
- `update.json`：已随 GitHub Release 发布为资产；latest 清单：<https://github.com/ctomall/ctomall-ai/releases/latest/download/update.json>（versionCode 30 / versionName 0.6.0-compose / size 33102976）。
- 主 UI：`compose-preview/app/src/main/java/com/ctomall/ai/compose/WhatsAppIosUi.kt`（新独立 iOS Liquid Glass Compose shell，约 2200 行）；`MainActivity.kt` 的 `CtomallComposePreview()` 调 `WhatsAppIosShell()`；旧 `WhatsAppBridgeUi.kt` 保留为回退，未删除；`WaSeenStore` 改 internal。
- 版本：`compose-preview/app/build.gradle.kts` composeMain 30 / `0.6.0-compose`。
- 证据：`docs/V0.6.0-IOS-WHATSAPP.md`、`docs/QA-WHATSAPP-IOS-ANDROID.md`、`tools/qa-whatsapp-ios-android.ps1`、截图 `screenshots/131…147-apk-v060-ios-*.png`。

## 本轮实际完成

- 参考修正：没用旧 App Store 展示图；按 WABetaInfo 最新 iOS 截图：居中标题、圆 `…` / 绿色 `+`、状态圆、搜索胶囊、`全部/未读` chip + 筛选按钮、**无文字五图标浮动玻璃质感底栏**（更新/通话/联系人/聊天/我）、聊天栏两行输入态、22dp 圆角绿/白气泡。
- 首页：`我的状态` / `本机桥` 状态圆、Gboard 无关搜索胶囊、E2E footer；聊天行动态 seed 标签；点击筛选弹动作表（全部/未读/群组）。
- 线程：全屏手绘米色涂鸦背景 + 悬浮玻璃 header（返回圆钮/头像姓名胶囊/视频电话胶囊）；绿底白字 outgoing、白底黑字 incoming；日期白药丸；顶部提示条；自动滚底。
- 统一玻璃输入栏：空态单行（+/输入消息/贴纸/相机/麦克风）；输入态两行（上方 BasicTextField / 下方 +、贴纸、发送）；`FocusRequester` 点击聚焦；发送清空草稿/收起键盘；失败仍入 outbox、待发气泡、重试 attempts+1、下次时间、移除。
- 「我」tab → iOS grouped 设置；更新/通话/联系人/搜索/新聊天/关联设备/AI/诊断全部居中导航风格。真实桥的冷启动自动启动、`/api/qr.png` 轮询、`/api/session|chats|messages|send`、缓存、outbox、退避、AI/OTA 入口保留。
- **seed 来源修复**：`iosQaSeedJids` 固定集合 → 即使 `linked=true`，已知 QA seed 会话仍显示 `seed` 标签 + 页面横幅「含 N 个 QA seed 回放会话 · 不是真实 WhatsApp 消息」。不会在扫码后冒充真实消息。
- 验收：`tools/qa-whatsapp-ios-android.ps1 -Serial emulator-5556 -ForwardPort 18789 -Fresh` → **34/34 断言通过**，当前 App pid 无 FATAL；截图 131–147。5556 自动桥进入 `status=qr` 并显示真实 QR（截图 144）。

## 与 5554 真实扫码的关系

- v0.5.0 时用户扫码成功：`/api/session` `linked=true`、`status=open`、`me=256766432426:35@s.whatsapp.net`；截图 129/130。`/api/chats` 仍是 3 个 seed，真实历史/新会话未出现。
- 本轮没有清 5554 数据、没有重装 5554 App；5554 的 bridge（v0.5.0）和 relay/job/iptables/adb reverse 保持原状，**不要 force-stop 5554**，否则要重新扫码。
- 5556 的 QA 结束后已 force-stop、移除 18789 forward；其 `/api/qr.png` 仍用于本轮截图，现已停止。中继 `pwsh-3aabb40f49c74b36`（whatsapp-relay 9443→7897）继续运行，仅供 5554 使用。

## 仍未完成 / 需要用户输入

1. **真实收发回归**：v0.5.0 扫码只证明 `linked=true`；真实历史同步、真实文本发送成功、ACK 送达/已读、断线重连仍需在 5554 或重新配对的真机上验证。当前 `linked=true` 的 5554 仍是 v0.5.0；是否升 v0.6.0 需用户确认（升级会重启进程，但同签名 `-r` 数据保留，凭据持久性未重新验证）。
2. **真实 AI key**、**GitHub OTA 实际升级**、**arm64 真机**本轮未重跑。
3. **发布已完成**：v0.6.0-compose 已发布为 latest（APK + update.json 资产）；main 已推送。App 内实际 OTA 下载/安装器流程本轮未重走。
4. **还原边界**：不是像素级；无 SF Pro 字体/灵动岛/官方素材；Liquid Glass 用半透明+描边+阴影近似（没有实时背景模糊）；联系人/状态/社群/媒体/语音/通话/贴纸等只做诚实入口；2026-12-18 新聊天栏仍在 iOS beta 放量。

## 不要误读

- 迁移到 iOS 视觉 ≠ 官方 WhatsApp，≠ 真实账号已验证；关于页声明非官方、与 Meta 无关联。
- 5556 的 `status=qr` 是真实 QR 截图，但没扫码；所有 QA 会话仍是 `/api/demo/seed`。
- 5554 的 `linked=true` 不是真实历史同步证明；seed 标签在 v0.6.0 已改为持久显示，v0.5.0 已按新代码不重装。
- `update.json` 已随 Release 发布；线上 latest 为 v0.6.0-compose。App 内 OTA 只看清单/版本，不等于已在设备上完成下载安装。
