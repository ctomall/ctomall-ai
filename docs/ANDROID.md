# Ctomall AI · Android v0.2.0 · 真实桥接与在线升级

> 当前可安装 APK：**Android 原生外壳 + 内置最终 H5 原型 + 真实 whatsapp-rust 内嵌桥（扫码 / 状态）+ GitHub 在线一键升级**。
>
> 发布仓库：<https://github.com/ctomall/ctomall-ai> · Release：<https://github.com/ctomall/ctomall-ai/releases/tag/v0.2.0> · 真桥实测：[V0.2-BRIDGE.md](./V0.2-BRIDGE.md)

| 项 | 值 |
|---|---|
| 应用名 / 包名 | Ctomall AI / `com.ctomall.ai` |
| versionName / versionCode | `0.2.0` / `3` |
| APK 文件 | `release/CtomallAI-v0.2.0.apk`（不提交进 git；本地保留并作为 Release 资产上传） |
| 大小 | 9,020,738 bytes（约 8.6 MiB；含两套 ABI 的真实桥 .so） |
| SHA-256 | `b53f8567d1156f1a70346d43fc18b59004a3ae0e54346e38401f245531cec61f` |
| 下载 | <https://github.com/ctomall/ctomall-ai/releases/download/v0.2.0/CtomallAI-v0.2.0.apk> |
| 更新清单 | <https://github.com/ctomall/ctomall-ai/releases/latest/download/update.json> |
| minSdk / targetSdk | 26 (Android 8.0) / 35 (Android 15) |
| 签名 | APK Signature Scheme v2 + v3；RSA 3072；证书 SHA-256 `f6163de8add6e07da70f95dd6f187d0ad96a2a81285f1825fb6cc1c91d6a78a3`（与 v0.1.0 相同） |
| 实测设备 | Android 模拟器 sdk_gphone64_x86_64，Android 16 (API 36)，1170×2532（override） |

## 1. 这个 APK 是什么（以及不是什么）

**是什么：**

- 真正可安装的 Android 原生外壳（`MainActivity` 继承 `Activity`）；`assets/www` 内置完整 **Ctomall AI 可交互 H5 原型**（`index.html` / `app.js` / `data.js` / `styles.css` / 字体）。
- **v0.2 新增：真实 whatsapp-rust 内嵌桥**：打包既有 `libglassbridge.so`（arm64-v8a + x86_64）+ JNI `com.glass.chat.WaNative`、`StoreKey`、`BridgeApi`；新增 `com.ctomall.ai.BridgeService` 前台服务（`dataSync`），桥 HTTP 只监听本机 `127.0.0.1:8788`。
- 「我的 → WhatsApp 真实桥接 → 连接真实 WhatsApp」：打开 `livebridge` 页面，显示真实桥版本（自报 `glassbridge 0.1.0`）、状态、网络、SQLite 加密存储、原生回包；显示 `/api/qr.png` 的**真实配对二维码**，约每 1.6 秒刷新（QR 轮换会换图）。见截图 [31-apk-v020-me-entry.png](../screenshots/31-apk-v020-me-entry.png) · [32-apk-v020-real-qr.png](../screenshots/32-apk-v020-real-qr.png)。
- 顶部 banner 改成了「**真实桥接 v0.2.0 · 扫码 / 状态为真；会话与 AI 仍为演示数据**」。真实桥页面底部再次说明边界。
- 原生返回键接入 H5 状态机：先关 sheet → 退 screen → 回消息 tab → 再退出 App。
- 原生 **GitHub OTA**：启动自动检查 +「我的 → 检查更新」手动检查 → 更新说明与大小 →「立即更新」→ 下载进度 → SHA-256 校验 → 系统安装器 → 覆盖升级。
- 版本号动态读自 `PackageManager`，显示在「我的 → 检查更新」与 update.json 中。

**不是什么（必须说清楚）：**

- **不是已接通真实会话 / AI 的生产版。** 本版只打通真实配对二维码与桥接状态；**没有扫码登录**，`linked=false`，因此没有真实 chats/messages、历史同步、发送、ACK 或 outbox 的验证。消息页的 6 个会话、客户、通话、AI 草稿与依据引用仍是演示数据。
- 没有真实 AI 调用；`deepseek-chat`、¥4.20 用量与依据引用仍是演示。
- 仍是「Java 原生壳 + WebView H5」；真实桥通过 JNI + 回环 HTTP 使用，**不是 Compose 原生 UI**。
- 真实库是旧 whatsapp-rust 基线（自报 `glassbridge 0.1.0`，whatsapp-rust commit `d1e0791…`），**不是 0.9.x**。升库仍待接。
- arm64 库已打进 APK，但本轮只在 x86_64 模拟器实测；没有实体手机验证。
- 权限：`INTERNET`、`ACCESS_NETWORK_STATE`、`REQUEST_INSTALL_PACKAGES`、`FOREGROUND_SERVICE`、`FOREGROUND_SERVICE_DATA_SYNC`、`POST_NOTIFICATIONS`。没有存储 / 相机 / 麦克风权限；前台服务只在用户点「连接真实 WhatsApp」后启动。Android 13+ 首次会询问通知权限（拒绝不影响桥接本身）。
- 明文 HTTP 只对 `127.0.0.1` / `localhost` 放行（`res/xml/network_security_config.xml`）；其余仍 HTTPS。OTA 下载只认 HTTPS GitHub Release。

## 2. 安装与体验

1. 在 Android 手机（Android 8.0+）上打开下载链接，或把 `release/CtomallAI-v0.2.0.apk` 发送到手机。
2. 点击安装；若系统提示「未知来源」，允许浏览器 / 文件管理器安装未知应用。
3. 启动 **Ctomall AI**：先看到带真实桥接提示的 H5 首页；`我的 → 检查更新` 在安装版里会访问 GitHub，在浏览器原型里只给出一句「浏览器原型不联网」的 toast。
4. 点底部「**我的**」→「**连接真实 WhatsApp**」：若已装 v0.1.1 或更早版本，直接在旧版上覆盖安装即可（同一签名）。同意通知权限后进入「真实桥接」页面，查看真实状态与二维码。

adb 覆盖安装：

```powershell
adb install -r release\CtomallAI-v0.2.0.apk
adb shell pm grant com.ctomall.ai android.permission.POST_NOTIFICATIONS   # Android 13+，可选；也可在系统弹窗里允许
adb shell am start -n com.ctomall.ai/.MainActivity
```

真实二维码需要设备能访问 WhatsApp 网关（`g.whatsapp.net:443`）。模拟器里原生 socket 不读 Android HTTP 代理，若直连握手不通，本轮 QA 用了：

```powershell
node tools\whatsapp-relay.mjs 9443 7897
adb -s emulator-5554 root
adb -s emulator-5554 reverse tcp:9443 tcp:9443
adb -s emulator-5554 shell iptables -t nat -A OUTPUT -p tcp --dport 443 -j DNAT --to-destination 127.0.0.1:9443
adb -s emulator-5554 shell iptables -t nat -A OUTPUT -p tcp --dport 5222 -j DNAT --to-destination 127.0.0.1:9443
```

这只是 QA 的本机网络垫片（宿主代理 `127.0.0.1:7897`），**不编进 APK**。测试结束后删除 DNAT 规则、`adb reverse --remove tcp:9443`、结束 relay。普通可直连 WhatsApp 的手机不需要它。

## 3. 真实桥怎么接的

```
H5 livebridge 页面（WebView）
  ↓ window.CtomallNative.*  (JavascriptInterface，调用在 WebView JS 线程)
MainActivity.NativeBridge
  ├─ WaNative.version()              → "glassbridge 0.1.0 (android x86_64)"
  ├─ WaNative.status()               → {"status":"qr","hasQr":true,"net":"tcp ok …","messages":0}
  ├─ WaNative.start(dir, 8788)        → 由 BridgeService 的后台线程调用
  └─ BridgeApi.GET /api/session, /api/qr.png (127.0.0.1:8788 回环)
      ↓
BridgeService（前台 dataSync 服务）
  ├─ StoreKey.hex(context)             Android Keystore AES-GCM 包裹数据密钥
  └─ WaNative.start(filesDir, 8788)    libglassbridge.so → whatsapp-rust + SQLite + HTTP
```

- `android/java/com/glass/chat/{WaNative,StoreKey}.java` 与 `ui/BridgeApi.java` 来自既有 Ctomall 工程，包名保持 `com.glass.chat` 是因为 JNI 符号名固定为 `Java_com_glass_chat_WaNative_*`。
- 页面把桥的真实性写死：只有 `REAL_BRIDGE = Boolean(NATIVE && typeof NATIVE.startRealBridge === "function")` 才显示真实入口；浏览器 H5 点入口只会得到「真实桥接只在 Android APK 内可用」的 toast。
- 状态轮询：`status` / `/api/session` / `/api/qr.png` 一起刷新；只有状态签名变化时才重绘 DOM。签名包含**完整 QR data URL**（不是长度），因为二维码轮换后 PNG 字节数可能相同。
- 真实桥页面显示真实状态、版本、`sqlite · encrypted`、网络探测与原生 JSON 回包，并显式写「上面消息页与 AI 仍使用演示数据，v0.3 再把真实消息流接进来」。
- 启动方式：用户在「我的」点击入口 → `NATIVE.startRealBridge()` → `BridgeService.start()` → 前台通知 → `WaNative.setStoreKey` → `WaNative.start`。**不会在 App 冷启动时自动启动桥 / 拨号。**

### 真桥验收摘要（详细：[V0.2-BRIDGE.md](./V0.2-BRIDGE.md)）

- 安装自 v0.1.1 (code 2) 覆盖到 v0.2.0 (code 3)；`dumpsys package` 显示 `versionCode=3 versionName=0.2.0`；签名指纹与 v0.1.0 一致。
- logcat：`Load .../lib/x86_64/libglassbridge.so ...: ok`、`CtomallAI: embedded bridge version: glassbridge 0.1.0 (android x86_64)`，无 FATAL。
- `/api/session` 从 `status=idle` 变为 `status=qr, hasQr=true, linked=false, storeKind=sqlite, storeMode=encrypted, storeBytes=4096, net="tcp ok 202.160.130.118:443"`。桥日志：`companion session ready` → `qr received (239 chars)`。
- App 真实二维码（截图 32）约每 1.6 秒刷新；`/api/qr.png` SHA-256 在约 28 秒后变化，App 截图随之变化。
- **没有扫码**：当前环境没有可用测试账号，故 `linked=false`、真实 chats/messages 为空；不宣称已登录或已接通会话。

## 4. 在线更新（GitHub OTA）

### 用户侧

- **自动检查**：App 启动约 2.2 秒后后台静默请求 `update.json`；发现 `versionCode > 当前` 时弹「发现新版本」。
- **手动检查**：底部「我的」→ 应用 →「检查更新」。已是最新版时 toast「已是最新版本 v…」；网络不可达时有错误对话框，不假装成功。
- **更新对话框**：标题「发现新版本 v…」，正文是 release notes、当前 → 最新版本、安装包大小，按钮「立即更新 / 稍后」。
- **下载**：ProgressDialog 显示进度；只允许 HTTPS，最多 6 次重定向；下载到 app-specific 外部目录 `Android/data/com.ctomall.ai/files/update-<versionCode>.apk`。**必须**通过清单的 SHA-256 校验；不一致会删除临时文件并报错。
- **安装**：`ApkProvider`（无 AndroidX 的 ContentProvider，仅提供私有更新目录的 `update*.apk`）通过 `content://com.ctomall.ai.apk/...` 交给系统安装器，`grantUriPermissions` + `ClipData`。
- **未知来源授权**：Android 8+ 若未允许「安装未知应用」，会先打开系统授权页；授权完成回到 App 时 `onResume` 会自动继续安装已下载的包，不需要重新检查或重新下载。
- **清单地址**已烧录在 `Updater.UPDATE_URL`：`https://github.com/ctomall/ctomall-ai/releases/latest/download/update.json`。`latest` 指向 GitHub 上最新的非草稿、非预发布 Release；清单与 APK 都作为 Release 资产。

### 清单格式（当前 v0.2.0）

```json
{
  "versionCode": 3,
  "versionName": "0.2.0",
  "size": 9020738,
  "sha256": "b53f8567d1156f1a70346d43fc18b59004a3ae0e54346e38401f245531cec61f",
  "apkUrl": "https://github.com/ctomall/ctomall-ai/releases/download/v0.2.0/CtomallAI-v0.2.0.apk",
  "notes": "v0.2.0：内嵌真实 whatsapp-rust 桥（glassbridge .so）+ 真实扫码二维码 / 状态页；会话与 AI 仍为演示。",
  "publishedAt": "…"
}
```

### 已验证的 OTA

- v0.1.0 检查线上 latest → toast「已是最新版本 v0.1.0」；之后临时发布 v0.1.1（versionCode 2，内容同 v0.1.0）→ 发现更新 → 立即更新 → 下载进度 → SHA-256 → 系统安装器 → Update → `dumpsys` 显示 versionCode 2 / 0.1.1 → 重开 banner 显示 v0.1.1。临时 Release / tag 验证后撤下（截图 28 / 29 / 30）。
- 测试期间新 Release 资产刚替换时曾出现一次短暂 HTTP 404，手动重试即成功；自动检查失败时静默不打扰。
- 本版 v0.2.0 已通过 GitHub Release 发布，Latest 清单与 APK 均从 `releases/latest/download/...` 实际下载校验过。

### 发布下一个版本（一步一版本）

1. 更新 H5 / Android 代码与 `CHANGELOG.md`，`VersionCode` +1、`VersionName` 按语义化版本递增；**current=3 / 0.2.0**；
2. 构建：
   ```powershell
   powershell -NoProfile -ExecutionPolicy Bypass -File android\build.ps1 -VersionCode 4 -VersionName 0.2.1 -Notes "这一版改了什么"
   ```
3. 产物 `release/CtomallAI-v0.2.1.apk` 与 `android/build/last-build.json`（version / size / sha256）会产生；
4. 运行 `powershell -NoProfile -ExecutionPolicy Bypass -File tools\publish-android.ps1 -Tag v0.2.1`：脚本写 `update.json` 并提交推送，创建 / 更新 GitHub Release，上传 APK 与 update.json；
5. 旧版 App 下次启动（或手动点检查更新）读取 latest 清单 → 下载校验 → 安装。**签名密钥必须保持不变**：`android/signing/ctomall-ai-release.jks` 与 `keystore.properties` 不进 git（`.gitignore`），请单独保管并备份；丢失后无法对已安装用户做覆盖升级。

## 5. 从源码构建

不需要 Gradle / AndroidX / npm；只需要 Windows PowerShell、JDK 17（`JAVA_HOME`）、Android SDK（`ANDROID_HOME`，build-tools 36.0.0 与 platforms/android-36）。

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File android\build.ps1 -VersionCode 3 -VersionName 0.2.0 -Notes "v0.2.0…"
```

工程结构：

```
android/
├── AndroidManifest.xml            包名 / 版本 / 权限 / networkSecurityConfig / BridgeService
├── build.ps1                      aapt2 → javac → d8 → 打 zip（含 jniLibs）→ zip 路径修正 → zipalign → apksigner
├── java/com/ctomall/ai/
│   ├── MainActivity.java          WebView、沉浸式全屏、返回键桥、更新、NativeBridge（真桥 JNI / 回环 API）
│   ├── BridgeService.java         v0.2 真实桥前台服务（dataSync）
│   ├── Updater.java               HTTPS 清单获取、重定向、下载、SHA-256、未知来源授权、install intent
│   └── ApkProvider.java           仅提供私有更新目录 update*.apk 的 ContentProvider
├── java/com/glass/chat/           JNI 原包名：WaNative.java / StoreKey.java / ui/BridgeApi.java
├── jniLibs/arm64-v8a/libglassbridge.so  真实 whatsapp-rust 内嵌桥（7.93 MB）
├── jniLibs/x86_64/libglassbridge.so      同上 x86_64（9.66 MB；模拟器用）
├── res/xml/network_security_config.xml 只对 127.0.0.1 / localhost 放行明文 HTTP
├── res/                           strings / colors / style / mipmap-xxxhdpi 图标
├── assets/www/                    build 时从仓库根 index.html + assets 复制（gitignore）
├── signing/                       本地发布签名密钥（gitignore；勿上传）
└── build/                         构建中间产物（gitignore）
```

构建脚本的细节（都是踩过的坑）：

- **aapt2 在 Windows 上会把 assets 的路径写成反斜杠**（例如 `assets/www\index.html`）；WebView 的 `file:///android_asset/www/index.html` 因此得到 `ERR_FILE_NOT_FOUND`。`tools/fix-zip-paths.mjs` 在 APK 打好之后只改 local / central header 的文件名字节（反斜杠 → 正斜杠，长度不变），保留原有压缩方式与 `resources.arsc` 的 stored + 4 字节对齐，再 zipalign。**不要用 .NET ZipArchive 解压重压全部条目**——那会把 `resources.arsc` 压缩，Android 15 安装会报 `requires resources.arsc ... stored uncompressed`。
- **JNI 库必须用 `android:extractNativeLibs="true"`**，本轮从 `jniLibs/<abi>/libglassbridge.so` 以 `lib/<abi>/…` 压入；`d8` 只编译 Java，不打包 .so，别忘在 `classes.dex` 后追加 zip entry。
- **Android 9+ 默认禁明文 HTTP**，`BridgeApi` 访问 `http://127.0.0.1:8788` 会报 `Cleartext HTTP traffic to 127.0.0.1 not permitted`。不要全局打开 `usesCleartextTraffic`；用 `networkSecurityConfig` 只放行 loopback。这是 v0.2 真桥页面第一次启动时踩到并修的坑。
- 真实桥首次握手在模拟器上需要网络可达 `g.whatsapp.net:443`；若 native socket 无法直连，见第 2 节 QA relay（不编进 APK）。
- 沉浸式必须在 `setContentView` 之后调用 `getWindow().getInsetsController()`；在 `onCreate` 最开头调用会在 Android 16 触发 `DecorView` NPE。
- 构建脚本包含中文，必须保存为 **UTF-8 with BOM**，否则 Windows PowerShell 5 会按 ANSI 解析而报语法错误。文档 / H5 非 BOM UTF-8 请用 Node fs / apply_patch 编辑，别用 PowerShell 5 的 Get-Content/Set-Content 重写。
- 目前只带一个 xxxhdpi mipmap 图标；launcher 会缩放。

## 6. 验收记录

### v0.2.0（当前）

- `aapt2 dump badging`：`versionCode='3' versionName='0.2.0'`，minSdk 26 / targetSdk 35；`apksigner verify --verbose` v2/v3 true，签名证书与 v0.1.0 相同。
- 覆盖安装自 v0.1.1（code 2）；启动、Me tab、真实桥接页、原生返回键均正常；logcat 无 FATAL。
- 真桥：bridge version `glassbridge 0.1.0 (android x86_64)`；`WaNative.start` 启动回环 API；`/api/session` 依次经过 `idle` → `qr` 并出现 `hasQr=true`；`/api/qr.png` 返回真实二维码，约 28 秒后字节 hash 变化且 App 重绘；详细数据与截图见 [V0.2-BRIDGE.md](./V0.2-BRIDGE.md)。
- 浏览器 H5：56 条断言仍全部通过（`docs/QA.md`），0 console error，390×844 与 375×667 无横向溢出。
- 没有做真实扫码 → 未验证真实连接 / 历史同步 / 收发 / ACK；没有实体 arm64 手机验证。

### v0.1.0 / OTA 历史验证

- `0.1.0 (1)`，349,274 bytes；`aapt2` / `apksigner` 通过；模拟器启动、截图、AI tab、返回键、手动检查更新均通过。
- v0.1.0 → 临时 v0.1.1 的完整 OTA 链路（发现 → 下载 → 校验 → 系统安装器 → 升级）通过；截图 28 / 29 / 30。
- v0.2.0 已在同一通道上发布；旧版 App 可从 Manifest 读到新版本并走同一 OTA 升级。

## 7. 下一版（路线）

`v0.2.0` 打通了真实的扫码二维码与状态。接下来：

1. 接到桥的 `/api/chats`、`/api/messages`、`/api/send`、`/api/session/pair`：历史同步、文本收发、ACK、去重与幂等 outbox；先在专用测试号验证。
2. 把 `whatsapp-rust` 从当前旧基线升级到 0.9.x 并 pin commit；再验证 MobileCompanion 历史同步、文本 / 媒体与回执。
3. 将 H5 的演示会话换成真实数据库投影，删除「演示数据」边界；接真实 AI 草稿（读数证据 / 人工批准 / 无发送工具权限）。
4. Compose 原生 UI 替换 WebView；保留同一签名、versionCode 单调递增与 GitHub OTA 通道。

注意：真实桥的凭据 / 数据库只在本机；当前没有多坐席云端桥。发布前务必重新完成非官方协议合规与账号风险提示。真实桥窗口在 `BridgeService` 启动后一直保持前台服务通知；v0.3 需要补上断开 / 重新配对 / 退出清理与更完整的错误恢复。
