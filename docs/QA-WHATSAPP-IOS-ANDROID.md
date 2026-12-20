# iOS Liquid Glass 风格 Android 客户端 · 自动验收（v0.6.0-compose）

- 设备：`emulator-5556`，Android 16 x86_64，1080×2400，density 420；应用 `com.ctomall.ai` / code 30 / `0.6.0-compose`。
- 脚本：[`tools/qa-whatsapp-ios-android.ps1`](../tools/qa-whatsapp-ios-android.ps1)（PowerShell 5.1，UTF-8 BOM）。`-Fresh` 只清空 **5556** 上的 App 数据并注 QA seed；5554 的 linked 会话未动。
- 测试 forward：`18789 -> 8788`；运行后已移除，避免和 5554 的 `18788 -> 8788` 冲突。

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass -Force
.\tools\qa-whatsapp-ios-android.ps1 -Serial emulator-5556 -ForwardPort 18789 -Fresh
```

最后一次结果：**`QA SUMMARY: 34 assertions passed`**，当前 App 进程无 `FATAL EXCEPTION`。

> 输入说明：Gboard 当前为中文拼音，`input text "wa test queued"` 会被输入法转成「哇test」。测试改用纯数字 `8619001` 来验证发送状态机；这不是应用把文本改坏。

## 断言明细（34）

| # | 断言 | 覆盖点 |
|---:|---|---|
| 1 | 主包进程存在 | pid 存在 |
| 2 | 顶部居中标题 + 更多 / 新聊天按钮 | 2026 最新 iOS 首页头部 |
| 3 | iOS 状态行：我的状态 / 本机桥 | 两个状态圆及映射 |
| 4 | iOS 搜索胶囊「搜索或向 AI 提问」 | 非 Material 搜索框 |
| 5 | 筛选只有 全部 / 未读 两个 chip + 筛选按钮 | 2026-11 最小化筛选；群组移入动作表 |
| 6 | 无文字五图标浮动底栏 | 更新 / 通话 / 联系人 / 聊天 / 我 |
| 7 | seed 来源在列表中被明确标注 | 未关联设备 ≠ 真实消息；每行 seed |
| 8 | 列表底部端到端加密提示 | 白底 + 绿字 footer |
| 9 | 筛选动作表有 全部 / 未读 / 群组 / 取消 | iOS action sheet |
| 10 | 群组筛选只剩 设计组 | `@g.us` JID |
| 11 | 未读筛选包含 3 个初始会话 | 本地 unseen 计数 |
| 12 | 更多动作表包含 搜索聊天 / AI 审阅 / 关联设备 / 刷新聊天 / 取消 | `…` 菜单 |
| 13 | 搜索页提示「搜索联系人、会话摘要或 JID」 | 搜索空态 |
| 14 | 搜索 `861` 命中 2 个会话（阿哲+妈妈，排除设计组） | 本地 name/lastText/jid 匹配 |
| 15 | 第一次返回只收键盘，搜索仍停留 | IME 返回行为 |
| 16 | 线程原文来自 `/api/messages` | 4 条测试消息原文 |
| 17 | 线程状态栏标注 QA seed | `QA seed · 非真实消息` + 黄色提示条 |
| 18 | iOS 统一输入栏空态有 加号 / 贴纸 / 相机 / 麦克风 + 输入消息 | 浮动机玻璃输入条 |
| 19 | 线程浮层有 返回 / 视频 / 语音 | 玻璃圆钮/胶囊 |
| 20 | 打开线程后未读不再包含阿哲 | 本地 seen 写回 |
| 21 | 输入后发送按钮替换麦克风 | 两行输入态（上文本 / 下动作） |
| 22 | 失败后仅一个待发气泡且输入框清空 | 文本节点 `8619001` 数量=1 |
| 23 | 待发对话框显示桥真实 not connected 错误 | `/api/send` HTTP 400 |
| 24 | 重试后 attempts 递增到 1 并有下次重试时间 | outbox 状态机 |
| 25 | 移除后待发气泡消失 | 不残留假消息 |
| 26 | 更新 tab：我的状态 + 空状态 | 不伪造状态/频道 |
| 27 | 通话 tab：还没有通话记录 | 不伪造 calls |
| 28 | 联系人 tab：还没有同步联系人 | 不伪造通讯录 |
| 29 | 设置 tab：桥 / AI / 诊断 / 版本 `0.6.0-compose · code 30` | 「我」圆形头像 tab |
| 30 | 关联设备页有真实 native 版本与桥状态 | `glassbridge 0.2.0 (android x86_64)`、`127.0.0.1:8788` |
| 31 | AI 审阅仍可达 | 旧功能入口 |
| 32 | 更新与诊断仍可达（`com.ctomall.ai · 0.6.0 · code 30`） | 旧功能入口 + 动态版本 |
| 33 | 新聊天页可见「最近聊天」 | 入口可达 |
| 34 | 当前 App 进程无 `FATAL EXCEPTION` | `logcat --pid` |

## 截图（`screenshots/`）

- `131-apk-v060-ios-inbox.png` — 首页
- `132-apk-v060-ios-filter-sheet.png` — 筛选动作表
- `133-apk-v060-ios-actionsheet.png` — 更多动作表
- `134a-apk-v060-ios-search-empty.png` / `134b-apk-v060-ios-search-results.png`
- `135-apk-v060-ios-thread.png` — 线程
- `136-apk-v060-ios-unread-filter.png`
- `137-apk-v060-ios-composer-typing.png` — 新聊天栏输入态
- `138-apk-v060-ios-queued.png` / `139-apk-v060-ios-queued-dialog.png`
- `140-apk-v060-ios-updates.png` / `141-apk-v060-ios-calls.png` / `142-apk-v060-ios-contacts.png`
- `143-apk-v060-ios-settings.png`
- `144-apk-v060-ios-bridge-setup.png` — 5556 自动进入 `status=qr` 的真实 QR
- `145-apk-v060-ios-ai-review.png` / `146-apk-v060-ios-about.png`
- `147-apk-v060-ios-new-chat.png`

## 未覆盖 / 仍需真实条件

- 无真正 `linked=true` 的 v0.6.0 运行态数据回归；QA 全程 mock seed。5554 的 v0.5.0 linked 会话保留未动。
- 真实历史同步、真实发送成功、ACK、断线重连；真实 AI provider key；GitHub OTA 实际下载安装；arm64 真机。
- 无 iOS 设备同帧像素对比；Liquid Glass 半透明/描边/阴影为 Compose 近似，非系统级实时模糊。
- 真实世界照片头像、官方字体/壁纸、贴纸/媒体/语音/通话/状态/联系人发布均不在范围。
