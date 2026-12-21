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
- 待测：v1.3.0→v1.3.1 真实应用内 OTA；启动后 `ctomall_server_ids_v1.json` 前缀应为 `CTENC1:`（cache 保持密文）；force-stop 重启后 mapping loaded=1、cache 10 chats/55、CONNECTED、FGS；性能对比（冷启/内存/gfxinfo）与最终 QA。

## 已知限制（沿用 v1.3.0）

- 旧 seed/wa_rust.db/wa_mobile.db/glass.db、ring log 未加密（app-private、无备份）；媒体仅占位；用户真机 server-verdict 日志未取得（ClientOutdated 405 可能需 appVersion/桥升级）；通知权限拒绝/force-stop 恢复未验；arm64 真机、TalkBack 实际音频、真机性能环境限制；独立第三方客户端。
