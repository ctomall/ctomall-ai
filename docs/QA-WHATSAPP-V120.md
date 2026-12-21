# Ctomall AI v1.2.0-compose QA（READ-after-restart 闭环 + manifest CDN cache-bust）

- 包：`com.ctomall.ai` · code **60** · `1.2.0-compose` · label Ctomall AI
- APK：`release/CtomallAI-v1.2.0-compose.apk` · **69,423,654 bytes** · SHA-256 `744785cb1fa1b7a0ea7517fd3a0aeecfe481214336de3189f96b3d5e78f51a7d`
- 签名：与 v1.1.3/v1.1.2/…/v0.8.17 相同 release 证书 `f6163de8…d6a78a3`
- 上一版 latest：v1.1.3-compose（code59）。

## 本版改动

1. **manifest CDN 旧缓存修复**
   - 新增 `OtaUrl.kt` 的 `withManifestCacheBust(manifestUrl, nonce)`：给 `update.json` 请求追加 `cb=<timestamp>`（已有查询串用 `&`，保留 `#fragment`）。
   - `PreviewUpdater.check(context, manifestUrl)` 每次检查使用 `withManifestCacheBust(manifestUrl, System.currentTimeMillis())` 请求；解析仍以原 manifestUrl 为基准解析 apkUrl。
   - 背景：此前发布 v1.1.0/v1.1.1 后首次检查更新，`https://github.com/.../releases/latest/download/update.json` 因 GitHub CDN 短时旧缓存仍返回旧 code（v1.1.1 首次检查显示“已是最新 1.0.3”，约 1 分钟后重试才拿到 code57）；`?cb=` 实测可立即返回最新。
   - 单测 `OtaUrlTest`：3 项（无查询/已有查询/带 fragment）；总单测 **12/12**（OtaUrlTest 3 + ReceiptRulesTest 4 + WebClientStoreTest 5）。
2. **版本**：`versionCode 60 / versionName 1.2.0-compose`；其余保持 v1.1.3（映射持久化、回执规则/测试、ring log、fresh QR/真实桥/自动旧历史导出等）。

## 验证

### 构建/单测
- `:waweb:assembleRelease` 成功；`:waweb:testDebugUnitTest` **12/12**；`aapt2` 确认 code60 / 1.2.0-compose。

### READ-after-restart 最终闭环（5554，v1.1.3 数据）
- 新消息 `v1.1.3 read-after-restart 1110`（本地 id `local-233a2941-3552-4994-8166-f430d7365bf3`，serverId `3EB09C216E6C680E1D9998`）cache 状态由 delivered → **read**（cache 6 chats/48 msgs）。
- ring log：`RECEIPT type=READ chat=120363432714286222@g.us isPrimaryActive=false ids=["3EB09C216E6C680E1D9998"] sender=8613370968882@s.whatsapp.net`（epoch 1797822991767）。
- 重启前已落盘 `ctomall_server_ids_v1.json`，重启日志 `server id map loaded mappings=1`；本地 id 经映射正确升 read。此前 `测试` READ、live 入站 `安排`、skip 根因均已验证。
- 结论：**真实 READ 回执 + 重启后本地消息 READ 映射已端到端验证完成**。

### 真实应用内 OTA（5554，v1.1.3 code59 → v1.2.0 code60）

- **注意**：v1.1.3 是修复前二进制（无 cb 参数）。发布后立刻在 v1.1.3 上第一次检查更新，仍命中 GitHub latest 短时旧缓存，显示“已是最新（当前 1.1.3）”；等待约 1 分钟后重试（同一面板再点检查更新）成功显示 `发现新版本 1.2.0-compose` + notes → `下载并安装 1.2.0-compose` → SHA/大小校验 → 系统安装器 `Update` → `App installed / Open`。
- 启动后：**`versionName=1.2.0-compose`（code60）**；`server id map loaded mappings=1` → `cache loaded … chats=6 messages=48` → `CONNECTED loggedIn=true deviceSlot=35`；本地 id 新消息 `local-233a…` 仍为 **read**；首页顶部 `Ctomall 11:10 v1.1.3 read-after-restart 1110`。截图 `screenshots/v120-updater-available-real.png`、`screenshots/v120-ota-after-upgrade.png`。
- 结论：v1.1.3→v1.2.0 真实 OTA 通过；cache-bust 修复不能帮助旧 v1.1.3 二进制首次检查（需重试），从 v1.2.0+ 起生效。

### cache-bust 行为实测（v1.2.0 + logging mock manifest）

- 本地 mock 服务返回 versionCode 61 / `1.2.1-mock`（apkUrl 指向当前包，仅用于检查；未下载安装）；通过临时 prefs `manifestUrl=http://127.0.0.1:8799/update.json` + adb reverse 让 v1.2.0 检查。
- 服务端 `requests.log`：**`/update.json?cb=1797823339763`**（确认 v1.2.0 发出带时间戳的 cache-bust 查询）。
- 5554 真实 UI：检查更新 → `发现新版本 1.2.1-mock` + notes（`OtaUrlTest` 与真实请求一致）。
- 测后已 force-stop、删除 override prefs、取消 reverse、停止 mock，并重启回默认 GitHub 更新源（v1.2.0、cache 6/48、CONNECTED）。

## 遗留（环境限制，不声称完成）

- arm64 真机、TalkBack 实际音频朗读、真机性能基准（环境限制）；自动旧历史导出仅旧 app 升级、含旧 QA seed；少量 demo 仅 proto；独立第三方客户端，非 WhatsApp 官方产品。
- 修复前的 `v1.0.1 test 0925` 因当时未持久化映射仍保留 delivered。
