# v0.7.1-compose Android 模拟器自动验收

- 设备：`emulator-5558`（独立只读 AVD `whaleness-clean`，Android 16 x86_64，1080×2400，density 420）
- 应用：`com.ctomall.ai` / code 32 / `0.7.1-compose`
- 主回归脚本：[`tools/qa-whatsapp-ios-v071.ps1`](../tools/qa-whatsapp-ios-v071.ps1)（UTF-8 BOM）
- 命令：

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass -Force
.\tools\qa-whatsapp-ios-v071.ps1 -Serial emulator-5558 -ForwardPort 18790 -Fresh
```

- 结果：**`QA SUMMARY: 34 assertions passed`**，当前 App pid 无 `FATAL EXCEPTION`；截图 `166…182-apk-v071-ios-*.png`。
- 5558 为只读 AVD，无互联网：bridge `status=qr`；QA 只要求 `status in {idle, qr}`。
- `-Fresh` 只清 5558 上的 App 数据；**没有动 5554 的 v0.5.0 linked 实例**（仍 `linked=true` / `status=open`，`/api/chats` 仍 4 条：3 seed + 真实 `ctomall-well` 2 条消息）。v0.7.1 未在 5554 上重装/回归。

## 主回归：34 条（与 v0.7.0 同一组，仅版本号与截图号更新）

| # | 断言 | 结果 |
|---:|---|---|
| 1 | 主包进程存在 | PASS |
| 2 | 居中标题 + 更多 / 新聊天圆钮 | PASS |
| 3 | 我的状态 / 本机桥状态圆 | PASS |
| 4 | 搜索胶囊「搜索或向 AI 提问」 | PASS |
| 5 | 全部 / 未读 + 筛选按钮 | PASS |
| 6 | 无文字五图标浮动底栏 | PASS |
| 7 | seed 来源明确标注 | PASS |
| 8 | 列表底部 E2E 提示 | PASS |
| 9 | 筛选动作表含全部/未读/群组/取消 | PASS |
| 10 | 群组筛选只剩设计组 | PASS |
| 11 | 未读筛选包含 3 个初始会话 | PASS |
| 12 | 更多动作表含搜索/AI/关联设备/刷新/取消 | PASS |
| 13 | 搜索页提示 | PASS |
| 14 | 搜索 861 → 2 个结果 | PASS |
| 15 | 第一次返回只收键盘，搜索仍停留 | PASS |
| 16 | 线程原文来自 /api/messages | PASS |
| 17 | 线程状态栏标 QA seed | PASS |
| 18 | 输入栏空态有加号/贴纸/相机/麦克风 | PASS |
| 19 | 线程浮层有返回/视频/语音 | PASS |
| 20 | 打开线程后未读不再含阿哲 | PASS |
| 21 | 输入后发送按钮替换麦克风 | PASS |
| 22 | 失败后仅一个待发气泡且输入框清空 | PASS |
| 23 | 待发对话框显示真实 not connected 错误 | PASS |
| 24 | 重试 attempts 递增到 1 并有下次时间 | PASS |
| 25 | 移除后待发气泡消失 | PASS |
| 26 | 更新 tab 我的状态 + 空状态 | PASS |
| 27 | 通话 tab 还没有通话记录 | PASS |
| 28 | 联系人 tab 还没有同步联系人 | PASS |
| 29 | 设置 tab 显示 `0.7.1-compose · code 32` | PASS |
| 30 | 关联设备页有真实 native 版本 + 桥状态 | PASS |
| 31 | AI 审阅仍可达 | PASS |
| 32 | 更新与诊断仍可达（`com.ctomall.ai · 0.7.1 · code 32`） | PASS |
| 33 | 新聊天页「最近聊天」 | PASS |
| 34 | 当前 App pid 无 FATAL | PASS |

## 修复专项（手动 + mock success，不是 WhatsApp 真号）

环境：同一 5558，`adb -s emulator-5558 reverse tcp:8788 tcp:8788`，主机运行 `tools/mock-bridge.mjs 8788` 后重启 App（QA Mock，非真实桥；`/api/session.mock=true`）。验证后已停止 mock 和 5558，移除 reverse/forward。

| 检查 | 预期 | 实测 |
|---|---|---|
| 修复前用户截图场景 | 顶栏在屏内、输入栏贴键盘、空 draft 不残留 | [186](../screenshots/186-apk-v071-ios-empty-keyboard.png)：顶栏「阿哲」等仍在，输入栏在键盘上沿，发送箭头半透明 |
| 打开输入态截图 | 键盘出现、顶栏/消息可见 | [172](../screenshots/172-apk-v071-ios-composer-typing.png)：与 v0.7.0 的 154 对比，Haze 顶栏保持浅色、不再在键盘动画中变暗 |
| 输入 `Phase 0 POC test reply` 点界面绿色发送 | 气泡 delivered→read；输入栏立即折叠；键盘隐藏；提示出现 | `bubble=1`、输入栏出现「输入消息」+ 麦克风（`发送消息` 消失）；[183](../screenshots/183-apk-v071-ios-send-success.png) |
| 发送成功后重新点空输入栏 | 顶栏仍可见（不再被窗口上移） | UI dump `阿哲` bounds `[262,142][345,205]`；[184](../screenshots/184-apk-v071-ios-composer-reopen.png) |
| 输入 `IME send test` 后点 Gboard 发送箭头 | 触发同一个 `submitComposer()`，bubble 出现并收起 | 新 bubble `IME send test` 出现；`输入消息` 恢复、`发送消息` 消失；[185](../screenshots/185-apk-v071-ios-ime-send-success.png) |
| APK manifest | 明确 `windowSoftInputMode=adjustResize` | `aapt2 dump xmltree … AndroidManifest.xml` → `windowSoftInputMode(0x0101022b)=0x00000010`；`versionCode=32`、`versionName=0.7.1-compose` |
| 空 draft 点发送 | 不产生待发气泡；收起编辑态 | 代码路径 `if (text.isEmpty()) { draft = ""; return }`；发送箭头 38% 透明 |

说明：修复前 v0.7.0 在 5558 的 AVD 上**并未触发 adjustPan**（该环境系统自动选择了 resize），所以此专项无法在本地重现用户实机那种「顶栏被推出屏幕」的画面；根因是 manifest 未声明软键盘模式，修复为显式 `adjustResize` 并把发送/焦点状态改成不依赖网络返回。真机验证仍待用户装 v0.7.1 确认。

## 未覆盖

- 真机/OEM 的 `adjustPan` 复现、arm64、Android 8–11、FPS/功耗。
- 真实 WhatsApp 账号的发送/ACK/历史/重连（本轮成功发送用 QA mock）。
- 真实 AI key / OTA 下载安装。
