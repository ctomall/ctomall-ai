# Ctomall AI v1.14.1 / /ui-motion — Demo(proto) 运行时验收（不依赖重新配对）

- 目的：5554 release 会话被 401 注销后等待扫码期间，用独立 `-Pproto=true` 构建（appId `com.ctomall.waweb`，DemoWhatsAppBridge）在 5554 与 release 并存安装，真实运行 UI 层；**不触碰 release 数据/会话，不代表真实 WhatsApp 协议验证**。
- 构建：`:waweb:assembleRelease -Pproto=true` 成功；aapt2 `com.ctomall.waweb` code1 / 0.1.0-webproto；adb install -r Success（独立包名并存）。
- 测后：`adb uninstall com.ctomall.waweb` Success；release `com.ctomall.ai` 仍为 v1.14.1-compose、MainActivity 回前台；仅提交 Demo 固定数据截图 `screenshots/v1150-proto-bottom-nav.png`。

## 运行时结果（2026-12-21 14:4x–14:5x，emulator-5554）

1. 首次启动通知权限弹窗 → 点 Allow；Demo QR 页显示 `Explore demo chats` → 点击进入 demo → 首页/会话列表。
2. **底部导航真实显示**（uiautomator bounds，底部 y≈2307–2436）：
   - icon content-desc `聊天` bounds [162,2307][228,2373]；label `聊天` [162,2388][228,2436]
   - `更新` icon [555,2310][615,2370]；label [552,2388][618,2436]
   - `设置` icon [945,2310][1005,2370]；label [942,2388][1008,2436]
   - 截图 `screenshots/v1150-proto-bottom-nav.png`（demo fixtures，无真实联系人）。
3. 点击 `更新`（真实 AnimatedContent 过渡执行，无 FATAL）→ UpdatesPane 文本：`更新`、`Ctomall AI · v0.1.0-webproto（code 1）`、自动检查说明、`自动检查发现新版本 1.14.1-compose`（proto code=1 小于线上 code82，属预期）、`检查更新`、Wupp 声明。
4. 点击 `设置` → SettingsPane 文本：`设置`、`Ctomall AI`、`v0.1.0-webproto`、协议桥说明、`联系人`/`同步联系人`、`自动更新`、`通知与隐私`、`关于`；底部仍有 `聊天`/`更新`/`设置`。
5. 点击 `聊天` → 回到会话列表（`Ctomall AI / All / Unread / 聊天 / 更新 / 设置`）。logcat grep `FATAL EXCEPTION|AndroidRuntime.*com.ctomall` 无结果。
6. 打开 Demo `Maya Chen` 会话，长按右侧（自己发出）消息菜单真实显示：`Reply`、`Copy`、`👍 表情反应`、`撤回`、`编辑`、`删除（仅本地）`。
   - 点 `👍 表情反应` → Demo 桥 MessageChanged 回写 → 气泡底部出现 `👍`（Reaction Pop 运行时执行，无崩溃）。
   - 再次长按 → 点 `编辑` → 弹窗显示 `编辑消息`、EditText 预填 `Absolutely. Same place as last time?`、`保存`/`取消` → 点取消关闭。
   - 再次长按 → 点 `撤回` → Demo 桥回写 → 气泡显示 `此消息已撤回`（bounds [858,1151][1116,1213]）。无 FATAL。
7. 未在 Demo 中验证：真实系统选图/选文件（Demo bridge sendMedia 返回失败）、真实媒体下载/语音播放、群资料（Demo fetchGroupSummary=null 显示错误/重试）、真实联系人/号码查询（Demo 空实现）、真实应用内 OTA 安装（proto 版本更新面板不应安装）。

## 结论与边界
- 本轮为**真实设备运行验证**：底部导航三 tab 显示/切换、UpdatesPane、SettingsPane、消息长按菜单、编辑弹窗、Demo 反应回写显示、撤回占位均实际渲染/交互且无崩溃；`/ui-motion` Bottom Tab Pop 与 Tab 内容切换代码路径在切换时实际执行。
- **仍不等同于真实协议 E2E**：真实 WhatsApp 出站/入站、媒体下载/发图/文件/语音、群资料/姓名、真实 OTA 需 release 重新配对后验证（未验项保持记录）。
