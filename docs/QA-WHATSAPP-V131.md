# Ctomall AI v1.3.1-compose QA（加密迁移修复维护版）

- 包：`com.ctomall.ai` · code **64** · `1.3.1-compose` · label Ctomall AI
- APK：`release/CtomallAI-v1.3.1-compose.apk` · **69,440,122 bytes** · SHA-256 `594cf06e3354d48d75a529c0fd6d7d27f4bc9b51dc04cafd133c39153325630d`
- 签名：与 v1.3.0/v1.2.2/…/v0.8.17 相同 release 证书 `f6163de8…d6a78a3`
- 上一版 latest：v1.3.0-compose（code63）。

## 本版修复（v1.3.0 实测发现）

v1.3.0 在 5554 实测（v1.2.2→v1.3.0 真实 OTA，首次检查即发现 1.3.0、code63；`server id map loaded mappings=1`、`cache loaded 10 chats/55`、CONNECTED、FGS）时确认：

- `ctomall_cache_v1.json` 已自动从明文迁移为密文：`CTENC1:hRdZaXSM+…`，14907B；force-stop 重启后成功解密加载 10 chats/55、CONNECTED。
- **但 `ctomall_server_ids_v1.json` 仍是旧明文**（158B，前缀 `{"serverToLocal":`）：`loadServerIdsLocked()` 只读明文并加载，没有像 cache 那样回写加密。
- v1.3.1 修复：`loadServerIdsLocked()` 成功解析后，若 `!LocalSecretCodec.isEncrypted(stored)` 则立即 `persistServerIdsLocked()` 重写为 `CTENC1:` 密文；解密失败仍保持文件不动。其余保持 v1.3.0。

## 验证

- release 构建成功；`:waweb:testDebugUnitTest` **22/22**；aapt2 确认 code64 / 1.3.1-compose。
- **v1.3.0→v1.3.1 真实应用内 OTA**：首次检查即发现 `1.3.1-compose`（iterations=0）→ 安装器 Update → **code64**。首次启动：`cache loaded 10 chats/55`、CONNECTED；**两文件均密文**：`ctomall_cache_v1.json`=`CTENC1:hRdZaXSM…` 14907B，`ctomall_server_ids_v1.json`=`CTENC1:fRmsmtlz…` 255B（mapping 从旧明文自动迁移加密成功）。force-stop 重启：`server id map loaded mappings=1` → `cache loaded 10 chats/55` → CONNECTED；FGS `isForeground=true foregroundId=41`；账号面板 `v1.3.1-compose`。截图 `screenshots/v131-updater-available-real.png`、`v131-account-after-ota.png`。
- **v1.3.1 性能对比（同 5554 软件 GPU 模拟器/uiautomator）**：冷启 TotalTime **5836 / 4683 / 6424 ms**（v1.0.3 基线 2153–2529ms）；TOTAL PSS **62,793KB**（基线 61,552KB）；gfxinfo **25 帧 / 23 janky**、p50 133ms、p90 1100ms、p95 1100ms、p99 1150ms（基线 35帧/29 janky、p50 77ms/p90 550ms/p95 700ms/p99 950ms）。较基线冷启更慢（此时真实 cache 10 chats/55、FGS、通知、加密；模拟器波动）；主线程加密加载为嫌疑之一 → 由 v1.3.2 优化并复测。

## 已知限制（沿用 v1.3.0）

- 旧 seed/wa_rust.db/wa_mobile.db/glass.db、ring log 未加密（app-private、无备份）；媒体仅占位；用户真机 server-verdict 日志未取得（ClientOutdated 405 可能需 appVersion/桥升级）；通知权限拒绝/force-stop 恢复未验；arm64 真机、TalkBack 实际音频、真机性能环境限制；独立第三方客户端。
