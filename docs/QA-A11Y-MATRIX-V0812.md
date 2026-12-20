# v0.8.12-compose 追加验证矩阵（大字体 / 减弱动效 / 系统深色 / Dock 语义）

- 被测应用：`com.ctomall.ai` / **v0.8.12-compose (code 46)** · APK 33,703,140 bytes · SHA-256 `9ecf9ea23cfc5b789a0b7debb2d42e73fe8fccb27cf8f40f4a713cb72a59c3df`
- 设备：`emulator-5558`（QA AVD，`whaleness-clean`，只读/wipe-data 启动）；5554 保持 linked/open、不参与本矩阵。
- 脚本：`tools/qa-whatsapp-ios-v0812.ps1`（36 断言；版本 0.8.12/code46）。
- 本轮只追加验证，**未发布新版本**；latest 仍为 v0.8.12-compose。曾试验把 Dock 项改 `Modifier.selectable` 并构建本地 v0.8.13，但验证无可见差异后已回退代码并删除本地 APK，未 commit / 未 release。

## 结果总览

| 条件 | 命令参数 | 结果 | 截图目录 |
|---|---|---|---|
| 大字体 font_scale 1.3 | `settings put system font_scale 1.3`，亮色，animator=1.0 | **36/36**，无 FATAL | `docs/a11y-eval/font13-v0812/`（20 PNG，590–608 含 593a/b） |
| 减弱动效 animator=0 | `settings put global animator_duration_scale 0`，font_scale 1.0，亮色 | **36/36**，无 FATAL | `docs/a11y-eval/anim0-v0812/`（20 PNG） |
| 系统深色 night=yes | `cmd uimode night yes`，font_scale 1.0，animator=1.0 | **36/36**，无 FATAL | `docs/a11y-eval/dark-v0812/`（20 PNG） |

每组均先 `adb install -r` v0.8.12 APK，再执行 `qa-whatsapp-ios-v0812.ps1 -Fresh -ScreenshotDir ...`；每轮清空 QA App 数据并重新 seed 3 个 QA 会话（非真实消息），与 5554 真实账号完全隔离。

## 视觉抽查

- **font13 首页**（`font13-v0812/590-apk-v0812-ios-inbox.png`）：底部白色胶囊 Dock 的 `聊天 / 通话 / AI 助手 / 联系人 / 我` 均在各自栏位内，无重叠/截断；未读角标仍贴图标右上；橙色 AI 圆钮位于中央；列表内容未压到文字。
- **font13 线程**（`font13-v0812/594-apk-v0812-ios-thread.png`）：顶栏胶囊（返回、阿哲、QA seed 副标题、视频/通话）无溢出；QA 提示条自然换行两行、右侧“桥接”未挤出；输入栏占位/麦克风/相机正常；消息气泡与时间可读。
- **深色首页**（`dark-v0812/590-apk-v0812-ios-inbox.png`）：Dock 仍为不透明白胶囊 + 黑色选中态 + 橙色 AI 圆钮；列表/背景为深色；无黑块或穿透。
- **深色线程**（`dark-v0812/594-apk-v0812-ios-thread.png`）：顶栏与输入栏为浅色 frosted chrome（深色文字），消息区/键盘区深色；此前 v0.8.10 的“顶栏/输入栏黑色”修复继续成立。
- animator=0 主要验证折叠缩放/转场不阻塞功能；截图与亮色常规版一致，无额外视觉变化。

## Dock 语义/无障碍节点审计（UI Automator，深色首页）

证据 XML：`docs/a11y-eval/dock-v0812-home-ui.xml`（从 5558 v0.8.12 深色首页 dump）。

- 底部 Dock 容器 bounds `[65,2124][1015,2313]`；五项横向分布。
- 当前选中项“聊天”：bounds `[70,2124][258,2313]`，`focusable=true`、`selected=true`；UI Automator 对当前选中项显示 `clickable=false`。
- 其余四项：“通话” `[258,2124][446,2313]`、中央 AI 助手 `[467,2111][614,2258]`、“联系人” `[634,2124][822,2313]`、“我” `[822,2124][1010,2313]`，均为 `clickable=true`、`selected=false`。
- 可见文字节点：`聊天` `[136,2235][193,2274]`、`通话` `[324,2235][381,2274]`、`联系人` `[686,2235][771,2274]`、`我` `[903,2235][931,2274]`；未读角标节点 `content-desc="2 条未读"`（深色 QA 当时状态）。
- 中央 AI 按钮：外层可点击节点 bounds `[467,2111][614,2258]`；其内图标节点 `content-desc="AI 助手"`、bounds `[505,2149][576,2220]`；QA 通过 `Tap-Desc "AI 助手"` 成功打开 AI 审阅页（607 截图）。
- **说明**：本轮曾把“选中项 clickable=false”当回归并试改 `Modifier.selectable`；重新安装后 dump 显示同样 `focusable=true/selected=true/clickable=false`（未选中项仍 clickable=true），说明是选中 Tab 的呈现差异而非可复现回归；已回退该试验，不发布 v0.8.13。
- **限制**：没有真机 TalkBack 逐句朗读/焦点遍历测试（仅 UI Automator 语义节点与 QA 点击）；若需严格验收，应补真机或带 TalkBack 的 AVD 走查。

## 结论与下一步

- v0.8.12 在 font13、animator=0、系统深色三种条件下均 36/36，无 FATAL；Dock/顶栏/输入栏视觉与语义抽查未发现新问题。
- 已补齐 `docs/a11y-eval/{font13,anim0,dark}-v0812/` 三套 20 张截图与 Dock XML 证据。
- **5554 追加观察（未发送）**：矩阵跑完后真实账号继续收到外部入站批量测试消息（`/api/chats` 仍 6 个会话但 unread 大增、`/api/session` 计数上涨；非本轮或本 App 发送）。此时首页首屏最初未显示 `ctomall-well`，误以为名称再次被污染；核对 `compose_chat_names.xml` 仍保存 `ctomall-well`，`compose_preview_cache` 中 6 个会话含最新 `ctomall-well`，向下滑动列表后该行正常出现（位于视口上方）。原因是 `LazyColumn` 以 JID key 维持滚动锚点，新入站把会话插到顶部时视口仍停在旧首项；不是名称记忆或数据丢失。未改动自动滚顶行为。
- 原生 `glassbridge 0.2.0` 发送/ACK 阻塞未变；v1.0.0 仍不发布。真实账号 5554 只做只读/UI 回归，未发送新消息。
