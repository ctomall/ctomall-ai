# v0.8.0-compose Android 模拟器验收（light / dark / 转场 / 长列表 / OTA）

- 设备：`emulator-5558`（只读 AVD `whaleness-clean`，Android 16 x86_64，1080×2400，density 420）
- 应用：`com.ctomall.ai` / code 33 / `0.8.0-compose`
- 主 QA：[`tools/qa-whatsapp-ios-v080.ps1`](../tools/qa-whatsapp-ios-v080.ps1)（UTF-8 BOM）
- 命令：

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass -Force
.\tools\qa-whatsapp-ios-v080.ps1 -Serial emulator-5558 -ForwardPort 18790 -Fresh
```

- 结果：**35 assertions passed**，无 FATAL；截图 `187…204-apk-v080-ios-*.png`。
- `-Fresh` 只清 5558 App 数据；5554 的 v0.5.0 linked 实例未重装/未清数据（仍 `linked=true/open`，4 条会话：3 seed + 真实 `ctomall-well` 2 条）。
- 5556 仍留给其他会话，不占用。

## 主回归（light，35 条）

1–31：沿用 v0.7.1 的 34 条（进程、标题、状态、搜索、筛选、seed、底栏、动作表、搜索、消息、输入栏、outbox 重试/移除、更新/通话/联系人、设置、关联设备、AI 审阅）。其中设置页版本断言改为 `0.8.0-compose · code 33`。
32. 点击「更新、缓存与诊断」→ **在线升级页可达**：`在线升级` + `GitHub 在线升级` + `当前 0.8.0-compose · code 33`；截图 202。
33. 点右上角「旧版诊断」→ **旧版诊断仍可达**：`信任，要看得见。` + `com.ctomall.ai · 0.8.0 · code 33`；截图 203。
34. 新聊天页「最近聊天」；截图 204。
35. 当前 App pid 无 FATAL。

### 新增 / 改动
- 202 是新的 iOS「在线升级」页（不再是旧版诊断页）；203 是「旧版诊断」保留入口；旧版大纲/版本号全部更新为 0.8.0/code33。
- 转场：所有 push/pop（线程、搜索、新聊天、关联设备、AI、在线升级、诊断）都在 `AnimatedContent` 路径上通过，无崩溃、无输入回归。

## 暗色模式（`adb -s emulator-5558 shell cmd uimode night yes`，Activity 重建）

| 截图 | 内容 |
|---|---|
| 205 | 暗色首页（暖黑背景 + 深色 Haze 底栏 + 白字） |
| 206 | 暗色线程（暖黑涂鸦纸、深 incoming / 绿色 outgoing、Haze header/composer） |
| 207 | 暗色设置（灰分级背景 + 深色卡片） |
| 208 | 暗色「更新」空态 tab |
| 209 | 暗色在线升级（GitHub 最新检查仍可访问） |
| 210 | 暗色 AI 审阅（旧版 AI 卡片也随 `CtomallPalette` 变暗） |
| 211 | 暗色旧版诊断（大标题/卡片/绿色桥状态卡都变暗） |

检查：暗色下没有白底残留（旧版 AI / 诊断的 Mint/Needs 卡也切换）；状态栏/导航栏图标随主题变浅色；`cmd uimode night no` 可切回 light（再次运行 light QA 通过）。

## 长列表 Haze 实测

- 主机运行 `node tools/mock-bridge.mjs 8788 long`，`adb -s emulator-5558 reverse tcp:8788 tcp:8788`，清 App 数据后启动（QA Mock，不是真实桥）。
- Mock 返回 17 个 QA 会话（1 个阿哲 + 16 个 QA 长列表）；在首页向上滑动。
- 截图 212（light）/213（dark）：列表行（如 QA 长列表 15/16 的摘要）从底部 Liquid Glass 无文字五图标栏下方穿过，玻璃内是模糊的文本，证明 Haze 不只是采样壁纸。
- 长列表为 QA Mock 生成的假数据，页面有 `QA Mock · 非真实账号 · 仅测试数据` 横幅；不冒充 WhatsApp。

## GitHub 在线升级实测

（下面在不使用 QA Mock、主机网络与 GitHub 真实 latest 的条件下完成，手机 5558 上执行。）

OTA 结果将在发布 v0.8.0 后补入本节：v0.7.1 旧版 checker → 下载并校验 v0.8.0 → Android 安装器 → 新版设置页显示 code 33；v0.8.0 新在线升级页的一键升级正向路径。
