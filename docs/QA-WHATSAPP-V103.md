# Ctomall AI v1.0.3-compose QA（无障碍矩阵 + 性能基线 + arm64 等效验证）

- 包：`com.ctomall.ai` · code **55** · `1.0.3-compose` · label Ctomall AI
- APK：`release/CtomallAI-v1.0.3-compose.apk` · **69,423,654 bytes** · SHA-256 `5586ab971d2ba2e954f7b3254668a3375ea5518eb3b423d52b70a62faca8f0bf`
- 签名：与 v1.0.2/v1.0.1/v1.0.0/v0.8.17 相同 release 证书 `f6163de8…d6a78a3`
- 上一版 latest：v1.0.2-compose（code54）。

## v1.0.3 改动

- 搜索输入框 `BasicTextField` 增加可访问语义：`Modifier.semantics { contentDescription = stringResource(R.string.search_chats) }`（占位文案 “Search or start a new chat”）；此前 uiautomator 中该 EditText 无 desc/hint。
- 版本升至 `versionCode 55 / versionName 1.0.3-compose`；其余功能保持 v1.0.2（真实模式 RealAccountSheet、检查更新、自动旧历史导出、MIT 真实桥、bridge_events_ring.log）。
- 本次未修改性能路径；基线用于后续版本对比。

## 无障碍矩阵（在 5554 上以 v1.0.2 code54 的同一 UI 运行；v1.0.3 额外含搜索框语义修复）

1. **大字体 font_scale=1.3**（`settings put system font_scale 1.3`，冷启）：
   - 首页：`Ctomall AI`、搜索/筛选、6 个会话名/预览/时间/双勾全部完整，无截断重叠。截图 `screenshots/v103-a11y-font13-home.png`。
   - 群聊：header、`Unknown contact/Phase 0 real group message test 2026-12-20` 气泡换行正常、双勾/时间、输入栏可见。截图 `screenshots/v103-a11y-font13-chat.png`。
   - 关于/更新面板：标题/版本/协议桥文案/检查更新/关闭可见。截图 `screenshots/v103-a11y-font13-account-sheet.png`。
2. **深色模式**（`cmd uimode night yes`，冷启）：首页为深色背景+高对比文字/筛选选中态/会话/双勾；群聊页面同步深色。截图 `screenshots/v103-dark-home.png`、`screenshots/v103-dark-chat.png`。已恢复 `night no`。
3. **减弱动效**（animator_duration_scale/transition_animation_scale/window_animation_scale = 0，冷启）：首页正常显示、无 FATAL；已恢复 1。截图 `screenshots/v103-reduced-motion-home.png`。
4. **TalkBack**：5554 安装有 `com.google.android.marvin.talkback` + `com.google.android.tts`；启用 `TalkBackService` + `accessibility_enabled=1`，处理了 Android 13 通知权限弹框 “Allow Android Accessibility Suite to send you notifications?”；`dumpsys accessibility` 显示 `Bound services: TalkBack` 且 `Enabled services` 含 TalkBackService；app 首页正常显示；在首页触控后绿色 TalkBack 焦点框出现在右上 “New chat” 图标（截图 `screenshots/v103-talkback-focus.png`）。测试后已禁用并恢复设置。
   - **限制**：未做音频监听/录屏，不能声称实际“听见”TTS 朗读；只验证 TalkBack 绑定、app 可访问树、焦点框与语义。
5. **语义审计**（uiautomator dump，TalkBack 关闭）：首页 clickable 容器均含子节点文本/desc（`New chat`、`More options`、`Unread/Favorites/Groups`、各会话行）；聊天页关键图标按钮有 desc（`Back/Video call/Voice call/More options/Emoji/Attach/Voice message`，输入文字后出现 `Send`）。唯一缺口搜索 `EditText` 无 desc/hint，**v1.0.3 已修复**（待发布后界面再核对）。

## 性能基线（5554 软件 GPU 模拟器，仅作回归基线；不是真机性能承诺）

- 冷启动 `am start -W`（3 次，已连接+缓存 6 会话/44 消息；force-stop 后）：
  - `TotalTime`: **2153 / 2329 / 2529 ms**；`WaitTime`: 2157 / 2352 / 2532 ms。
- 空闲 meminfo（启动后约 15s）：
  - Java Heap **5,784 KB**（PSS 33,628）；Native Heap **12,700 KB**（PSS 13,952）；**TOTAL PSS 61,552 KB**；TOTAL RSS **171,932 KB**；SWAP PSS 209 KB；Views 8；Activities 1；WebViews 0。
- gfxinfo（reset 后执行 首页→More options→返回→打开测试群→返回；包含 uiautomator dump 开销）：
  - Total frames rendered **35**；Janky frames **29 (82.86%)**（legacy 35/100%）；50th 77ms / 90th 550ms / 95th 700ms / 99th 950ms；Number Missed Vsync 13。
  - 解释：模拟器软件 GPU + uiautomator dump 阻塞 + 小样本，数值不代表真机流畅度；本轮只建立基线，没有声称性能提升。后续版本应对同样操作序列复测对比。

## arm64 等效验证（静态/打包；无 arm64 系统镜像/AVD，未真机运行）

- APK 内 `lib/arm64-v8a/`：`libwhatsbridge_rs.so` **16,797,040 bytes**、`libglassbridge.so` **8,599,752 bytes**、androidx graphics path 9,952 bytes；`lib/x86_64/` 对应 19,410,552 / 10,565,768 / 10,104 bytes。
- `llvm-readelf -h/-d`：
  - arm64 `libwhatsbridge_rs.so`：ELF64 / DYN / **AArch64**；NEEDED `liblog.so, libdl.so, libm.so, libc.so`（无缺失 libc++_shared）。
  - arm64 `libglassbridge.so`：ELF64 / DYN / **AArch64**；NEEDED `libdl.so, libm.so, libc.so`。
  - x86_64 对应为 ELF64 / DYN / Advanced Micro Devices X86-64，NEEDED 同上。
- `llvm-nm -D --defined-only` 符号核对：arm64 `libwhatsbridge_rs.so` 导出 `Java_com_wa_bridge_whatsbridge_Whatsbridge_nativeInitClient`、`…nativeRequestOlderMessages`；arm64 `libglassbridge.so` 导出 `Java_com_glass_chat_WaNative_nativeStart`（x86_64 同名符号亦在）。
- 环境中 `system-images/android-36/google_apis` 仅 `x86_64`，AVD 均为 x86_64；**arm64 真机运行未验证**，仅完成等效静态/打包验证。

## 尚未验证 / 限制（延续）

- 真实对方新入站文本/READ 仍未验证；15 条跳过 `MESSAGE_UPSERT` 根因未取到；`bridge_events_ring.log` 待自然入站。
- 新用户真实 QR 实际扫码配对未完成（显示 QR 已验证）。
- TalkBack 实际语音输出未监听；arm64 真机未跑；独立第三方客户端，非 WhatsApp 官方产品。
- 真实新版本应用内 OTA（v1.0.2→v1.0.3）发布后补测；本版先记录了 v1.0.2 的 mock Available→下载→校验→安装器 path。

## 发布后真实应用内 OTA（v1.0.2 code54 → v1.0.3 code55，5554）

- 发布 v1.0.3-compose latest 后，5554 仍为 v1.0.2-compose（保留数据，manifestUrl 无 mock override，走真实 GitHub latest）。
- 5554 真实 UI：More options → 检查更新 → **发现新版本 1.0.3-compose** + 完整 release notes → `下载并安装 1.0.3-compose` → 下载/大小/SHA 校验通过 → 系统安装器 `Do you want to update this app? Cancel / Update` → 点 **Update** → 约 4s 后 `App installed. Done / Open` → 点 **Open**。
- 启动后：`versionName=1.0.3-compose`（code55）；`cache loaded from=ctomall_cache_v1.json chats=6 messages=44`；native `CONNECTED loggedIn=true deviceSlot=35`；首页 6 会话保留（`Ctomall 09:23 v1.0.1 test 0925` 等）。
- 截图 `screenshots/v103-updater-available-real.png`（可用版本）、`screenshots/v103-ota-after-upgrade.png`（升级后首页）。
- 结论：**从 v1.0.2 通过应用内“检查更新”真实在线升级到 GitHub latest v1.0.3 的完整链路（发现/说明/下载/校验/系统安装/新版本启动）已实测通过**。
- v1.0.3 语义核对：uiautomator 中搜索 EditText 内子节点 View 带 `content-desc="Search or start a new chat"`；EditText 节点本身 desc/hint 仍空（Compose 把 semantics 放在子节点；TalkBack 可聚焦该语义节点）。测试后已恢复 font_scale 1.0、动画缩放 1、TalkBack 关闭。
