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
- 结果发布后追加（本轮预期走真实 GitHub latest：发现 1.2.0-compose → 下载/校验 → 安装器 Update → Open → code60、cache 6/48、CONNECTED）。

## 遗留（环境限制，不声称完成）

- arm64 真机、TalkBack 实际音频朗读、真机性能基准（环境限制）；自动旧历史导出仅旧 app 升级、含旧 QA seed；少量 demo 仅 proto；独立第三方客户端，非 WhatsApp 官方产品。
- 修复前的 `v1.0.1 test 0925` 因当时未持久化映射仍保留 delivered。
