# v0.7.0-compose Android 模拟器自动验收

- 设备：`emulator-5558`（独立只读 AVD，Android 16 x86_64，1080×2400，density 420）
- 应用：`com.ctomall.ai` / code 31 / `0.7.0-compose`
- 脚本：[`tools/qa-whatsapp-ios-v070.ps1`](../tools/qa-whatsapp-ios-v070.ps1)（UTF-8 BOM；`-Fresh` 只清 5558 上的 App 数据并注入 QA seed）
- 命令：

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass -Force
.\tools\qa-whatsapp-ios-v070.ps1 -Serial emulator-5558 -ForwardPort 18790 -Fresh
```

- 最后一次结果：**`QA SUMMARY: 34 assertions passed`**，当前 App pid 无 `FATAL EXCEPTION`；截图 `148…164-apk-v070-ios-*.png`。
- 环境和排障说明：
  - 5558 是只读 AVD（`whaleness-clean`，`-read-only -wipe-data -no-window -gpu swiftshader_indirect -memory 1536`），硬件配置和 5554/5556 相同（1080×2400）。
  - 该 AVD 无网络（`/api/session.net = dns: failed …`），但 bridge 仍能生成 QR 并进入 `status=qr`；本 QA 只要求 `status in {idle, qr}`，不要求 `net=tcp ok`。
  - 第一次在 5556 上跑到第 28 条时，5556 被另一个会话切到了 `dev.dsh.webnative.debug`；不是应用断言失败。之后不再占用 5556，改在 5558 完整重跑通过。
  - 5554 的 v0.5.0 `linked=true` 会话未被清数据/重装；本轮 5558 的 `-Fresh` 没有碰它。

## 断言（34）

| # | 断言 | 覆盖点 |
|---:|---|---|
| 1 | 主包进程存在 | pid |
| 2 | 居中标题 + 更多 / 新聊天圆钮 | 最新 iOS 头部 |
| 3 | 我的状态 / 本机桥状态圆 | 状态行 |
| 4 | 搜索胶囊「搜索或向 AI 提问」 | iOS 风格搜索入口 |
| 5 | 全部 / 未读 + 筛选按钮 | 最新筛选布局 |
| 6 | 无文字五图标浮动底栏（更新/通话/联系人/聊天/我） | Haze 玻璃底栏 |
| 7 | seed 来源明确标注 | 列表横幅 + 每行 seed |
| 8 | 列表底部 E2E 提示 | 白底 + 绿字 footer |
| 9 | 筛选动作表含全部/未读/群组/取消 | iOS action sheet |
| 10 | 群组筛选只剩设计组 | `@g.us` |
| 11 | 未读筛选包含 3 个初始会话 | 本地 unseen 计数 |
| 12 | 更多动作表含搜索/AI/关联设备/刷新/取消 | 更多入口 |
| 13 | 搜索页提示 | 搜索空态 |
| 14 | 搜索 861 → 2 个结果 | 本地匹配 |
| 15 | 第一次返回只收键盘，搜索仍停留 | IME 返回 |
| 16 | 线程原文来自 /api/messages | 4 条测试消息 |
| 17 | 线程状态栏标 QA seed | seed 来源提示 |
| 18 | 输入栏空态有加号/贴纸/相机/麦克风 | Haze 玻璃输入栏 |
| 19 | 线程浮层有返回/视频/语音 | 浮动 header 胶囊 |
| 20 | 打开线程后未读不再含阿哲 | seen 写回 |
| 21 | 输入后发送按钮替换麦克风 | 两行输入态 |
| 22 | 失败后仅一个待发气泡且输入框清空 | 数字 8619001 节点数=1 |
| 23 | 待发对话框显示真实 not connected | /api/send HTTP 400 |
| 24 | 重试 attempts 递增到 1 并有下次时间 | outbox 状态机 |
| 25 | 移除后待发气泡消失 | 不残留假消息 |
| 26 | 更新 tab 我的状态 + 空状态 | 不伪造数据 |
| 27 | 通话 tab 还没有通话记录 | 不伪造 calls |
| 28 | 联系人 tab 还没有同步联系人 | 不伪造通讯录 |
| 29 | 设置 tab 显示桥/AI/诊断/版本 `0.7.0-compose · code 31` | 我 tab → iOS grouped 设置 |
| 30 | 关联设备页有真实 native 版本 + 桥状态 | `glassbridge 0.2.0 (android x86_64)` / `127.0.0.1:8788` |
| 31 | AI 审阅仍可达 | 旧入口 |
| 32 | 更新与诊断仍可达（`com.ctomall.ai · 0.7.0 · code 31`） | 旧入口 + 动态版本 |
| 33 | 新聊天页可见「最近聊天」 | 入口可达 |
| 34 | 当前 App pid 无 FATAL | 进程日志 |

## 截图（v0.7.0）

`148` 首页 · `149` 筛选动作表 · `150` 更多动作表 · `151a/151b` 搜索空态/结果 · `152` 线程 · `153` 未读筛选 · `154` 输入态 · `155` 待发 · `156` 待发对话框 · `157/158/159` 更新/通话/联系人 · `160` 设置 · `161` 关联设备真实 QR · `162/163` AI/关于 · `164` 新聊天 · `165` 玻璃顶栏细节裁切（见 `V0.7.0-LIQUID-GLASS.md`）。

## 未覆盖 / 仍需真实条件

- 本轮没有真实 `linked=true` 运行态回归（5554 仍是 v0.5.0，未升级）；QA 使用 QA seed。
- 没有真机 arm64 运行、FPS/功耗对比、Android 8-11 真实降级画面。
- 没有真实 AI key / GitHub OTA 实际下载安装。
- Haze 模糊没有 iOS 同帧对比；完整 AGSL 折射/色散未实现。
