# Ctomall AI · 当前状态 / 已发布（v0.8.0-compose，2026-12-20）

> 当前 latest：**v0.8.0-compose (code 33)**；一步一版本：每版在独立 5558 完成 QA 与对应截图后发布 latest，并要求从 GitHub latest 完成在线升级实测。
> 上一版 v0.7.1-compose（code 32）修复键盘 adjustPan / 发送即收起；v0.7.0（code 31）有 Haze 真实背景模糊、Inter、弹簧触感。
> v0.5.0 的 5554 linked 会话本轮仍未重装/未清数据。

## 当前最新发布

- **v0.8.0-compose (code 33)** · `com.ctomall.ai` · label `Ctomall AI` · 同主 App RSA 3072 证书 `f6163de8…d6a78a3`
- APK：`release/CtomallAI-v0.8.0-compose.apk` · **33,670,368 bytes** · SHA-256 `c3aacc9e28e2baef728c07792db1494d9f336cb7a77a857d8f92bbeeb5faadd9`
- GitHub Release：`v0.8.0-compose`（非 pre-release，latest）；`update.json` = versionCode 33 / size 33670368 / SHA `c3aacc…add9`。
- 文档/QA：`docs/V0.8.0-DARK-TRANSITIONS-OTA.md`、`docs/QA-WHATSAPP-IOS-V080.md`、`tools/qa-whatsapp-ios-v080.ps1`。
- 截图：light 187–204（`202` 在线升级，`203` 旧版诊断）；dark 205–211；长列表 Haze 212/213；OTA 截图见 QA 文档。

## v0.8.0 本轮

- **暗色模式**：`isSystemInDarkTheme()` + `IosPalette`/`LocalIosPalette`（iOS shell 全部页面，含玻璃 dark Haze、气泡、动作表、输入栏、空态）；`CtomallPalette`/`LocalCtomallPalette` + `darkColorScheme`（旧版 AI 审阅与诊断也暗色，Mint/Needs 告警卡已修）；状态栏/导航栏图标随主题。系统 `cmd uimode night yes/no` 切换重建；无应用内独立开关。截图 205–211。
- **页面转场**：`AnimatedContent` + `navForward`：push 右进+淡入，pop 向右退+反向淡入，300ms；tab 瞬切；BackHandler/IME 修复保持。QA 的 push/pop 全程经转场无回归。
- **GitHub 在线一键升级**：设置「更新、缓存与诊断」→ 新 `IosUpdateScreen`。自动检查 GitHub latest `update.json`；发现新版后点「一键升级」→ 下载 APK → SHA-256/大小校验 → 系统安装器；无未知来源权限则引导授权、返回后「继续安装」不重复下载；旧诊断由右上角「旧版诊断」/底部卡片进入。
- **长列表 Haze 验证**：`tools/mock-bridge.mjs 8788 long` 生成 16 个 QA 长列表会话（+阿哲）；滚动后行文本穿到底部玻璃栏下被模糊（212 light / 213 dark）。全部是 QA Mock，不冒充真实消息。
- **验证**：5558 上 light QA 35/35 通过、无 FATAL（187–204）；暗色 205–211；长列表 212/213；`aapt2` = code33/0.8.0-compose/签名同前、`windowSoftInputMode=adjustResize` 保留；5554 linked 未动。**OTA 实测**：v0.7.1 旧入口经 GitHub latest 下载 v0.8.0、SHA 校验后由 Android 安装器安装 code33（214–217）；新页用同源 QA-only code32 包，「一键升级」一次点击完成下载/校验/拉起系统安装器，安装 code33 后显示 latest（218–222）。首次未知来源权限在测试前用 appops 授予，其引导分支未自动化。
- **边界**：无 SF Pro/苹方、无灵动岛/系统手势；Haze 1.7.3 无完整 AGSL 折射/色散；一键升级最终仍由 Android 系统安装器确认；真实账号 v0.8.0 历史/发送/ACK/重连未回归（5554 仍 v0.5.0 linked）；动态截图未录屏/FPS，无 arm64 真机与 Android 8–11 实测。

## 上一版：v0.7.1-compose (code 32) / v0.7.0-compose (code 31)

- **v0.7.1**：`windowSoftInputMode=adjustResize` + 发送立即清 draft/焦点/键盘 + `imeAction=Send` + 空输入栏收缩；34/34 QA（166–182）；成功发送专项 183–186（QA Mock）。
- **v0.7.0**：Haze 1.7.3 `iosGlass`（24dp blur / sheen / edge），tabs 用 `tabHaze`、线程用 `threadHaze`，Android 12+ RenderEffect / fallbackTint；Inter 可变字体（OFL）；底栏 spring 按压 0.86 + TextHandleMove 触感；`animateContentSize` 输入栏。34/34（148–165）。
- 旧发布保留；线上 latest 已为 v0.8.0。

## 5554 真实账号 / 模拟器状态

- 5554 仍为 **v0.5.0 linked=true / status=open**；`/api/chats` 4 条：3 QA seed + 真实 `ctomall-well`（count=2：fromMe `Phase 0 POC test reply` read + incoming `收到`）。本轮未重装/清数据。
- 5558 只读 AVD 是 QA 环境（whaleness-clean，1080×2400）；5556 未占用（其他会话使用）。任务结束由 `emu kill` 停止。
- QA/demo 数据（seed、成功发送、长列表）均为 QA Mock；5558 未真实扫码。真实账号回归仍是待办。

## 下一步 / 待用户

1. 用户原机确认 v0.7.1 的键盘修复，以及 v0.8.0 暗色外观、转场与一键升级（若 OEM 仍有问题回传型号/系统/键盘）。
2. 可继续：Haze 2.x 真折射需升 Kotlin 2.4.21 + Compose 1.13（未冒险）；暗色自动/定时切换、共享元素/滑动手势、动态色/对比度、长列表帧率与功耗。
3. 真实账号在 v0.8.0 上的历史/发送/ACK/重连、真实 AI key、arm64 真机、Android 8–11、OTA 实际安装结果按 QA 文档执行。
