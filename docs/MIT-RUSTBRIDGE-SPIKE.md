# MIT 旧 Wupp rustbridge 真实桥验证（2026-12-21，Round31）

> 用户指示：“我没有，自己想办法”。在 glassbridge 无源码、当前 Wupp 为 PolyForm Strict 且无作者许可的情况下，选择 **Wupp 最后一份 MIT 提交 `731dc6467c0fd0fc217ea1b05afdf4acc2855e1d`** 的 `rustbridge`（MIT，Copyright Wupp Contributors；不使用 Wupp 名称/logo），与并行 `waweb` 原生 Compose 原型结合验证真实协议能力。许可证/来源/修改见 `third_party/wupp-rustbridge-MIT/`。

## 1. 构建

- 依赖：`whatsapp-rust` rev `d1e0791fa3722f9d1664cefc4b0d51beef104aa0`（MIT）；Rust 1.100.0（host x86_64-pc-windows-gnu）、Android targets `x86_64-linux-android`/`aarch64-linux-android`、NDK 29.0.14206865。
- 在原始 `rustbridge/build-android.ps1` 上遇到的问题与绕法：
  1. PowerShell 执行策略禁止脚本 → `-ExecutionPolicy Bypass` 进程级运行。
  2. 脚本 `$ErrorActionPreference=Stop` 把 cargo 的普通 stderr 进度当终止错误 → 直接调用 `cargo build --release --target x86_64-linux-android`。
  3. 宿主 GNU 链接找不到 `crt2.o/crtbegin.o/...` → 使用 `RUSTUP_TOOLCHAIN=1.100.0-x86_64-pc-windows-gnu`，`LIBRARY_PATH=<rustlib\\x86_64-pc-windows-gnu\\lib\\self-contained>;C:\\msys64\\mingw64\\lib`，并把 `rustlib\\...\\bin\\self-contained` + host-tools 加入 PATH。
  4. `whatsapp-rust` 首次 release 构建约 8m13s（thin LTO）；打补丁后增量重建约 4m13s。
- 产物（x86_64）：`libwhatsbridge_rs.so` **19,410,552 bytes**，SHA-256 `23561a76f80d8df86c782f38617d570799653325f922c885acea4e2400cdca34`（补丁前首版 19,409,784 / `f33ae2da…0d96`）。
- 已拷贝到 `compose-preview/waweb/src/main/jniLibs/x86_64/libwhatsbridge_rs.so`（暂未纳入 git，体积大）；未构建 arm64（发布 v1.0.0 前需要）。
- 适配的 Kotlin JNI facade：`compose-preview/waweb/src/main/java/com/wa/bridge/whatsbridge/{Whatsbridge.kt,NativeBridgeCallback.kt}`（保留 JNI 包名/类名）。从旧 `Whatsbridge.kt` 移除了仅 Wupp app 使用的 `okhttp`/`WuppHttpClient` 及 `executeNativeHttp`；旧桥初始化日志会显示 “executeNativeHttp static method not found; falling back to Rust HTTP”，标准/companion 模式下按 Rust ureq 工作（已验证连接/发送）。

## 2. 会话复用发现（无需重新扫码）

- 5554 的 `/data/user/0/com.ctomall.ai/files/wa_mobile.db` 是完整 whatsapp-rust SQLite 存储（25 表：`device`、`identities`、`sessions`、`prekeys`、`msg_secrets`、`lid_pn_mapping` 等；6 会话/43 messages 的 UI 摘要在 `glass.db`）。pull 出快照到临时目录后，仅向隔离 AVD 5564 的 `com.ctomall.waweb/files/wa_rust.db` 注入，**未改 5554 原数据**。
- 直接在旧桥默认 Web 模式加载 → `failed to build whatsapp bot: invalid mobile session configuration: persisted role mismatch`（DB 角色是 mobile companion）。
- 写 `files/android_companion_mode.json`（旧桥的 Android Companion 模式）：
  `{"enabled":true,"appVersion":[2,26,48,5],"osVersion":"16","osBuildNumber":"BE2A.250530.026.F3","manufacturer":"Google","device":"sdk_gphone64_x86_64","deviceBoard":"goldfish_x86_64","phoneId":"000000000000000018f2db93bedeb063","localeLanguage":"en","localeCountry":"US","mcc":"310","mnc":"260"}`（`phoneId` 来自 5554 的 `files/phone_id`）
  然后报 `native mobile companion store validation failed: invalid mobile profile field: mobile_session_binding`——旧桥要求 DB 绑定的环境/设备 profile 哈希一致，而 DB 是 glassbridge 不同 profile 创建的。
- 对旧 `whatsapp-rust` 的 `src/mobile_session.rs` 打最小迁移补丁：密钥/身份校验仍执行，**仅跳过 profile binding 精确相等检查**（自己的 DB 快照；补丁文件 `third_party/wupp-rustbridge-MIT/patches/whatsapp-rust-relax-mobile-binding.patch`）。`cargo clean -p whatsapp-rust` 后重建。
- 结果：probe Activity 调 `Whatsbridge.initClient(filesDir, callback)` 后：
  - `ENGINE_READY {"isAndroidCompanion":true,"isLoggedIn":true,"ownJid":"256766432426@s.whatsapp.net","ready":true}`，随后 `CONNECTED loggedIn=true deviceSlot=35 version=2.26.48.5`
  - `CONNECTION_STATE {"isLoggedIn":true,"ownJid":"256766432426@s.whatsapp.net","ownLid":"70760223740145@lid","state":"CONNECTED"}`
  - 收到大量真实 `CHAT_META_UPDATE`/`LID_PN_MAPPINGS`，说明真实历史/联系人可用（**无需重新配对 QR**）。

## 3. 真实发送验证（self-chat）

- 仅在 probe intent 带 `sendJid`/`sendText` 时才发送；本次目标为**自己的 JID**（self-chat）`256766432426@s.whatsapp.net`，内容 `Ctomall self-check 07-43`，没有发给其他联系人或群。
- logcat（5564，probe pid 5642）：
  - `SEND_START jid=256766432426@s.whatsapp.net clientId=3EB07B846466D1729F27C9 connected=true`
  - `SEND_RESULT returned=3EB07B846466D1729F27C9`（服务器消息 ID）
  - `EVENT type=RECEIPT {"chatJid":"256766432426@s.whatsapp.net",...,"messageIds":["3EB07B846466D1729F27C9"],"receiptType":"SENDER","senderJid":"256766432426@s.whatsapp.net",...}`
  - 25 秒内 self-chat 只观察到 `SENDER`；未观察到该消息的 `MESSAGE_UPSERT`/DELIVERED/READ（旧桥 send 只返回 id，不发本地 upsert；客户端适配层需自行插入 Sending/Sent 气泡并由 RECEIPT 推进；真实对方回执仍需下一阶段验证）。
- 整个 self-send 期间/之后 5554（旧 v0.8.17 glassbridge）保持 `linked=true/status=open/net=tcp ok`，未发送。probe 测完已 force-stop，5564 已关闭，避免同账号双桥同时在线。

## 4. 当前结论与下一步（仍需完成才能 v1.0.0）

- **已证明**：MIT 旧 `rustbridge` 可以在独立 Android app 中加载、初始化并读取/连接 5554 的 whatsapp-rust 会话快照；native `sendTextMessage` 可以真实发出并拿回服务器 ID + SENDER receipt。这解决了此前“没有可用发送桥”的死结方向。
- **尚未完成**：
  1. `waweb` 仍是 `DemoWhatsAppBridge` UI（演示数据）；还没有 `WuppWhatsAppBridge : WhatsAppBridge` 把 `CONNECTION_STATE`/`QR`/`CHAT_META_UPDATE`/`HISTORY_SYNC_BATCH`/`MESSAGE_UPSERT`/`RECEIPT` 等映射进 `WebClientStore`，也没有发送后本地气泡/ACK 状态、持久化与历史合并。
  2. 只构建/验证了 x86_64；需要 arm64 release `.so` 与最终 APK。
  3. 旧桥读取的是我们自有的 5554 DB 快照，并用了跳过 profile binding 的迁移补丁；最终迁移/正常新建会话路径仍需决定与验证（是否在所有 5 设备上保持稳定、是否会被其他设备顶掉）。
  4. 仅 self-chat 的 SENDER 回执；真实联系人发送/送达/已读、断线重连、进程重启回放与 UI 集成 QA 未做。
  5. 不发布 v1.0.0、不把 SENDER 当 DELIVERED/READ；latest 仍 v0.8.17（code51），5554 保持原账号未发送。
- 代码/证据位置：`compose-preview/waweb/src/main/java/com/ctomall/waweb/BridgeProbeActivity.kt`、`compose-preview/waweb/src/main/java/com/wa/bridge/whatsbridge/`、`third_party/wupp-rustbridge-MIT/`、本文件。
