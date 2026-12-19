# Ctomall AI · Android v0.1.0 预览版与在线升级

> 目标更新后的第一版可安装 APK：**Android 原生外壳 + 内置最终 H5 原型 + GitHub 在线一键升级**。
>
> 发布仓库：<https://github.com/ctomall/ctomall-ai> · Release：<https://github.com/ctomall/ctomall-ai/releases/tag/v0.1.0>

| 项 | 值 |
|---|---|
| 应用名 / 包名 | Ctomall AI / `com.ctomall.ai` |
| versionName / versionCode | `0.1.0` / `1` |
| APK 文件 | `release/CtomallAI-v0.1.0.apk`（不提交进 git，作为 Release 资产上传；本地保留） |
| 大小 | 349,274 bytes（约 341.1 KB） |
| SHA-256 | `f907707d0833d3461ff08c0b0652eb19f17487f25c5491b4259d14815ca21b69` |
| 下载 | <https://github.com/ctomall/ctomall-ai/releases/download/v0.1.0/CtomallAI-v0.1.0.apk> |
| 更新清单 | <https://github.com/ctomall/ctomall-ai/releases/latest/download/update.json> |
| minSdk / targetSdk | 26 (Android 8.0) / 35 (Android 15) |
| 签名 | APK Signature Scheme v2 + v3；RSA 3072；证书 SHA-256 `f6163de8add6e07da70f95dd6f187d0ad96a2a81285f1825fb6cc1c91d6a78a3` |
| 真机 / 模拟器验收 | Android 模拟器 sdk_gphone64_x86_64，Android 16 (API 36)，1170×2532（override） |

## 1. 这个 APK 是什么（以及不是什么）

**是什么：**

- 一个真正可安装的 Android 原生外壳（`MainActivity` 继承 `Activity`），沉浸式全屏承载 **完整 Ctomall AI 可交互原型**（`assets/www` 内置的 `index.html`、`app.js`、`data.js`、`styles.css`、字体）；
- 自带 **设计预览标识**：进入 App 后在顶部显示「设计预览 v0.1.0 · 演示数据，尚未接入真实 WhatsApp 桥」；桥接状态写「演示桥接 · 模拟在线」；首页 banner 让试用者不会误以为是已上线产品；
- 原生返回键接入 H5 状态机：先关 sheet → 退 screen → 回消息 tab → 再退出 App；
- 原生 **GitHub OTA**：启动自动检查 +「我的 → 检查更新」手动检查 → 若有新版显示更新说明与安装包大小 →「立即更新」下载 → SHA-256 校验 → 系统安装器 → 一键升级。
- 版本号动态读自 `PackageManager`，会显示在「我的 → 检查更新」副标题与 update.json 中。

**不是什么（必须说清楚）：**

- **不是已接入 whatsapp-rust 桥的生产版。** 本版只打包了 H5 设计原型，没有启动/依赖现有 `libglassbridge.so`，不能连接真实 WhatsApp，也不能收发真实消息；所有「桥接器在线 / 42 ms / 未读 / 草稿」都是设计演示状态。
- 没有真实 AI 调用；`deepseek-chat`、¥4.20 用量与依据引用都是演示数据。
- 不是纯 Compose 原生 UI 实现；本版是「原生 Android 壳 + WebView 设计预览」。生产化建议见 [ARCHITECTURE.md](./ARCHITECTURE.md) 第 3、10 节（Kotlin/Compose + JNI 直连 Rust 桥）。
- 首次启动不会请求任何危险权限；网络只用于 GitHub OTA 检查与下载。

## 2. 安装

1. 在 Android 手机（Android 8.0+）上打开下载链接，或把 `release/CtomallAI-v0.1.0.apk` 发送到手机。
2. 点击安装。如果系统提示「未知来源」，允许浏览器 / 文件管理器安装未知应用。
3. 启动 **Ctomall AI**。会看到带「设计预览 v0.1.0」横幅的首页。

也可以用 adb：

```powershell
adb install -r release\CtomallAI-v0.1.0.apk
adb shell am start -n com.ctomall.ai/.MainActivity
```

体验路径与浏览器原型一致（见 [README](../README.md) 的「30 秒走一遍」）。`我的 → 检查更新` 在安装版里会访问 GitHub；在浏览器原型里只给出一句「浏览器原型不联网」的 toast。

## 3. 在线更新（GitHub OTA）

### 用户侧

- **自动检查**：App 启动约 2.2 秒后后台静默请求 `update.json`；发现 `versionCode > 当前` 时弹「发现新版本」。
- **手动检查**：底部「我的」→ 应用 →「检查更新」。已是最新版时 toast「已是最新版本 v0.1.0」；网络不可达时有错误对话框，不假装成功。
- **更新对话框**：标题「发现新版本 v…」，正文为 release notes、当前 → 最新版本、安装包大小，按钮「立即更新 / 稍后」。
- **下载**：ProgressDialog 显示进度；只允许 HTTPS，最多 6 次重定向；下载到 app-specific 外部目录 `Android/data/com.ctomall.ai/files/update-<versionCode>.apk`。**必须**通过 manifest 的 SHA-256 校验；不一致会删除临时文件并报错。
- **安装**：`ApkProvider`（无 AndroidX 的 ContentProvider，限定仅提供私有更新目录的 `update*.apk`）通过 `content://com.ctomall.ai.apk/...` 交给系统安装器，`grantUriPermissions` + `ClipData`。
- **未知来源授权**：Android 8+ 若未允许「安装未知应用」，会先打开系统授权页；授权完成回到 App 时 `onResume` 会自动继续安装已下载的包，不需要重新检查或重新下载。
- **清单地址**已烧录在 `Updater.UPDATE_URL`：`https://github.com/ctomall/ctomall-ai/releases/latest/download/update.json`。`latest` 指向 GitHub 上最新的非草稿、非预发布 Release；清单与 APK 都作为 Release 资产。

### 清单格式

`update.json`（与既有 Ctomall OTA 兼容）：

```json
{
  "versionCode": 1,
  "versionName": "0.1.0",
  "size": 349274,
  "sha256": "f907707d0833d3461ff08c0b0652eb19f17487f25c5491b4259d14815ca21b69",
  "apkUrl": "https://github.com/ctomall/ctomall-ai/releases/download/v0.1.0/CtomallAI-v0.1.0.apk",
  "notes": "…",
  "publishedAt": "2026-12-19T22:18:36+08:00"
}
```

### 发布下一个版本（一步一版本）

1. 更新 H5 / Android 代码与 `CHANGELOG.md`，把 `VersionCode` +1、`VersionName` 按语义化版本递增；
2. 构建：
   ```powershell
   powershell -NoProfile -ExecutionPolicy Bypass -File android\build.ps1 -VersionCode 2 -VersionName 0.1.1 -Notes "这一版改了什么"
   ```
3. 产物 `release/CtomallAI-v0.1.1.apk` 与 `android/build/last-build.json`（version / size / sha256）会产生；
4. 按同样结构写 `update.json`（`apkUrl` 指向 `.../releases/download/v0.1.1/CtomallAI-v0.1.1.apk`），提交并推送；
5. 用 `gh release create v0.1.1 release\CtomallAI-v0.1.1.apk update.json --repo ctomall/ctomall-ai --title "v0.1.1" --notes-file CHANGELOG-NOTES.txt` 创建 Release（或使用仓库的 `tools/publish-android.ps1`）。

旧版 App 下次启动（或手动点检查更新）读取 latest 清单 → 下载校验 → 安装。**签名密钥必须保持不变**：`android/signing/ctomall-ai-release.jks` 与 `keystore.properties` 不进 git（`.gitignore`），请单独保管并备份；丢失后无法对已安装用户做覆盖升级。

## 4. 从源码构建

不需要 Gradle / AndroidX / npm；只需要 Windows PowerShell、JDK 17（`JAVA_HOME`）、Android SDK（`ANDROID_HOME`，build-tools 36.0.0 与 platforms/android-36）。

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File android\build.ps1 -VersionCode 1 -VersionName 0.1.0
```

工程结构：

```
android/
├── AndroidManifest.xml            包名 / 版本 / 权限（INTERNET, ACCESS_NETWORK_STATE, REQUEST_INSTALL_PACKAGES）
├── build.ps1                      aapt2 → javac → d8 → 打 zip → zip 路径修正 → zipalign → apksigner
├── java/com/ctomall/ai/
│   ├── MainActivity.java          WebView、沉浸式全屏、返回键桥、更新对话框/下载进度
│   ├── Updater.java               HTTPS 清单获取、重定向、下载、SHA-256、未知来源授权、install intent
│   └── ApkProvider.java           仅提供私有更新目录 update*.apk 的 ContentProvider
├── res/                           strings / colors / style / mipmap-xxxhdpi 图标
├── assets/www/                    build 时从仓库根 index.html + assets 复制（gitignore）
├── signing/                       本地发布签名密钥（gitignore；勿上传）
└── build/                         构建中间产物（gitignore）
```

构建脚本的细节（都是踩过的坑）：

- **aapt2 在 Windows 上会把 assets 的路径写成反斜杠**（例如 `assets/www\index.html`）；WebView 的 `file:///android_asset/www/index.html` 因此得到 `ERR_FILE_NOT_FOUND`。`tools/fix-zip-paths.mjs` 在 APK 打好之后只改 local / central header 的文件名字节（反斜杠 → 正斜杠，长度不变），保留原有压缩方式与 `resources.arsc` 的 stored + 4 字节对齐，再 zipalign。**不要用 .NET ZipArchive 解压重压全部条目**——那会把 `resources.arsc` 压缩，Android 15 安装会报 `requires resources.arsc ... stored uncompressed`。
- 沉浸式必须在 `setContentView` 之后调用 `getWindow().getInsetsController()`；在 `onCreate` 最开头调用会在 Android 16 触发 `DecorView` NPE（我们在模拟器上遇到并修复）。
- 构建脚本包含中文，必须保存为 **UTF-8 with BOM**，否则 Windows PowerShell 5 会按 ANSI 解析而报语法错误。
- 目前只带一个 xxxhdpi mipmap 图标；launcher 会缩放。

## 5. 验收记录

- APK 用 `aapt2 dump badging`：`package: name='com.ctomall.ai' versionCode='1' versionName='0.1.0'`，`minSdkVersion:'26'`，`targetSdkVersion:'35'`，label `Ctomall AI`。
- `apksigner verify --verbose --print-certs`：v2 true、v3 true，1 个 signer `CN=Ctomall AI…`；证书 SHA-256 见上。
- 安装到两套模拟器之一（`emulator-5554`，Android 16 / API 36，x86_64），`am start` 返回 `Status: ok`、`LaunchState: COLD`。
- 启动截图：[25-apk-inbox.png](../screenshots/25-apk-inbox.png)（带 preview banner，WebView 正常渲染、字体与图标正常）；点底部 AI： [26-apk-ai-review.png](../screenshots/26-apk-ai-review.png)。
- 启动后 logcat 无 FATAL；按系统返回键从「我的」回到消息 tab，仍在 `MainActivity`（H5 的 `handleBack` 被原生调用）。
- 在模拟器里点「我的 → 检查更新」，2 秒内出现原生 toast「**已是最新版本 v0.1.0**」——证明它成功读取了 GitHub Release 的 `releases/latest/download/update.json`，并把版本号与已安装包比较；截图：[27-apk-update-latest.png](../screenshots/27-apk-update-latest.png)。
- **OTA 端到端实测（临时 v0.1.1）**：用同一签名密钥构建 `versionCode=2 / versionName=0.1.1`（内容与 0.1.0 一致，仅版本号不同），临时以 Release `v0.1.1` 发布（含 `CtomallAI-v0.1.1.apk` 与 `update.json` 资产）。模拟器上已装 v0.1.0 的 App 点「检查更新」→ 出现「**发现新版本 v0.1.1**」对话框（[29-apk-update-available.png](../screenshots/29-apk-update-available.png)）→「立即更新」→ 进度下载 → SHA-256 校验 → 系统安装器「Do you want to update this app?」（[30-apk-installer.png](../screenshots/30-apk-installer.png)）→「Update」→ `dumpsys package` 显示 `versionCode=2 / versionName=0.1.1` → 重新启动后 preview banner 显示 `v0.1.1`（[28-apk-after-ota-v0.1.1.png](../screenshots/28-apk-after-ota-v0.1.1.png)）。**完整升级链路通过。**
- 验证完成后已删除临时 `v0.1.1` Release 与 tag，GitHub Latest 回到 `v0.1.0`；模拟器上留下的 v0.1.1 只是测试证据。测试期间曾遇到新 Release 资产刚替换时的一次短暂 HTTP 404：手动检查弹出「检查更新失败」；重试即成功。自动检查失败时按设计静默不打扰；启动 2.2 秒后的自动弹窗路径本轮没有单独截图（与手动检查共用 fetch / 比较 / 弹窗代码）。
- 验证环境细节：模拟器设备时间与宿主同步；下载通过 HTTPS 并跟随 GitHub 重定向；因为本次临时版本只是 versionCode 升级，签名指纹必须与 v0.1.0 一致，否则 Android 会拒绝覆盖安装——实际安装成功说明签名一致。
- 浏览器版 H5 的 56 条断言仍全部通过（`docs/QA.md`）。

## 6. 下一版（路线）

`v0.1.0` 是设计预览版。真正接桥的版本计划：

1. 把现有 `F:/ai-ctomall/bridge-rs`（whatsapp-rust 0.7.3 基线）升级到 0.9.x 并 pin commit；先在模拟器 / 备用号验证 MobileCompanion 配对、历史同步、文本收发与 ACK。
2. Android 原生 UI 从 Compose 开始替换 WebView（消息列表 + 会话 + AI 草稿卡优先），复用同一 Rust 桥与本地事件流。
3. 将 H5 的演示数据换成真实 DB 投影；删除「设计预览 / 演示桥接」banner；增加真实桥接状态、outbox 幂等与断线补发。
4. 接入 Model Gateway 与证据校验；任何未批准草稿都不能发出去。
5. 每次发布保持相同的 `versionCode` 单调递增与签名，以便现有 GitHub OTA 直接升级到 v0.2、v0.3……

注意：接真桥后 `usesCleartextTraffic` 等设置需要重新审查（本版只使用 HTTPS OTA；真实桥是 Rust TCP 层，不经过 WebView）。`v0.1.0` 的 WebView 预览壳不是最终安全边界。
