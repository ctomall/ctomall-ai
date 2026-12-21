# Ctomall AI v1.3.2-compose QA（冷启动优化维护版）

- 包：`com.ctomall.ai` · code **65** · `1.3.2-compose` · label Ctomall AI
- APK：`release/CtomallAI-v1.3.2-compose.apk` · **69,440,126 bytes** · SHA-256 `6c63bd6bd122e01d15fd78a33cb4ac516f7fe86ff16d56fc1aa0bd01c0a8c864`
- 签名：同 release 证书 `f6163de8…d6a78a3`；上一版 latest：v1.3.1-compose（code64）。

## 本版改动（冷启动优化）

- v1.3.1 性能对比（同一 5554 软件 GPU 模拟器）：冷启 TotalTime **4693–6424 ms**（v1.0.3 基线 2153–2529 ms）；TOTAL PSS 62,793KB（基线 61,552KB）；gfxinfo 25帧/23 janky、p50 133ms/p90 1100ms（基线 35帧/29 janky、p50 77ms/p90 550ms）。归因之一：`WuppWhatsAppBridge.start()` 在首帧前主线程执行 `loadServerIdsLocked()`（Keystore 解密映射）、`BridgeKeepAliveService.start()`、`ensureSessionMigration()`、`loadSeedIfPresent()`（Keystore 解密 cache + JSON + 加密重写）。
- v1.3.2：把上述工作整体移入 `withContext(Dispatchers.IO)`（仍先 `emit(Starting)`；锁内 loadServerIds；迁移/FGS/seed 均在 IO；随后原生 initClient 仍在原 IO 块），避免阻塞首帧/主线程。行为、顺序与数据格式不变（仍加密 cache/映射、FGS/通知、回退逻辑）。
- `versionCode 65 / 1.3.2-compose`；其余保持 v1.3.1。

## 验证

- release 构建；`:waweb:testDebugUnitTest` 通过（22 项）；aapt2 code65 确认。
- 待测：v1.3.1→v1.3.2 真实 OTA；相同方法复测冷启/内存/gfxinfo，对比 v1.3.1 与 v1.0.3 基线；密文文件仍加载 10 chats/55、mapping=1、CONNECTED。

## 已知限制（沿用）

- 旧 seed/协议 DB/ring log 未加密（app-private、无备份）；媒体仅占位；用户真机 server-verdict 日志未取得；通知被拒/force-stop 恢复未验；arm64 真机/TalkBack 音频/真机性能环境限制；独立第三方客户端。
