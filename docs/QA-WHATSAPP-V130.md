# Ctomall AI v1.3.0-compose QA（最终加固：缓存/映射加密 + 通知锁屏隐私 + 性能对比）

- 包：`com.ctomall.ai` · code **63** · `1.3.0-compose` · label Ctomall AI
- APK：`release/CtomallAI-v1.3.0-compose.apk` · **69,440,122 bytes** · SHA-256 `8ef52f10f89347462aed61bdbe6c0e7c10f2e914d0932d3c498f7e4a3ae48b14`
- 签名：与 v1.2.2/v1.2.1/…/v0.8.17 相同 release 证书 `f6163de8…d6a78a3`
- 上一版 latest：v1.2.2-compose（code62）。

## 本版改动（隐私加固）

1. **本地缓存与服务端↔本地 id 映射加密落盘**（`LocalSecretCodec.kt`）：
   - 密钥：复用 Android Keystore 保护的既有 `StoreKey.hex(context)`（alias `glass_store_key`，32B 数据密钥；不再以明文存密钥）。
   - 算法：AES-256-GCM（12B SecureRandom IV，128-bit tag）；文件格式 `CTENC1:` + Base64(IV + ciphertext/tag)（java.util.Base64，兼容 JVM 单测）。
   - `persistLocked()` / `persistServerIdsLocked()` 写入加密文本；`loadSeedIfPresent()` / `loadServerIdsLocked()` 读取时解密。
   - **旧明文迁移**：读取到无 `CTENC1:` 前缀的旧 cache/映射照常解析，并在加载时立即 `persistLocked()` 重写为密文；旧 `ctomall_seed_v1.json` 仅作首次迁移来源保留（seed 本身仍为旧桥导出的明文，位于 app-private；cache 建立后以 cache 为准）。
   - 解密失败（密钥异常/文件损坏）：只记录日志并保持文件原样，不删除/不覆盖；无明文回退写入。
   - 测试 `LocalSecretCodecTest` 4 项：加解密往返、随机 IV 不同密文、错密钥/篡改失败（null）、旧明文原样识别。
2. **通知锁屏隐私**：`BridgeNotifier.notifyIncoming/notifyRead` 增加 `setVisibility(VISIBILITY_PRIVATE)` + `setPublicVersion(...)` 通用脱敏版本（“有新消息”/“有新的已读回执”），锁屏不直接显示消息内容。常驻通知保持“正在保持 WhatsApp 连接”。
3. `versionCode 63 / versionName 1.3.0-compose`；其余保持 v1.2.2（媒体占位、server-verdict 重初始化恢复、FGS/通知、cache-bust、回执规则、自动历史迁移等）。
4. 未加密而保留的本地数据：旧 `ctomall_seed_v1.json`（迁移源）、`wa_rust.db`/`wa_mobile.db`/`glass.db`（真实协议/旧桥数据，app-private，`allowBackup=false`）；`bridge_events_ring.log` 只存 MESSAGE_UPSERT/RECEIPT 摘要（id/chat 标识、类型、正文长度，不存正文），≤256KB 轮转，本次未加密。这些限制如实记录。

## 验证

- 构建：`:waweb:assembleRelease` 成功；`:waweb:testDebugUnitTest` **22/22**（新增 LocalSecretCodecTest 4；OtaUrlTest 3 + BridgeRecoveryTest 2 + MediaPlaceholderTest 4 + ReceiptRulesTest 4 + WebClientStoreTest 5）；aapt2 确认 code63 / 1.3.0-compose。
- 5554 旧版明文 cache/映射已备份到 host（2026-12-21 11:43，前缀 `{`）。
- **v1.2.2→v1.3.0 真实应用内 OTA**：v1.2.2 含 cb，发布后首次检查即发现 `1.3.0-compose`（iterations=0）→ 安装器 Update → code63；启动后 `server id map loaded mappings=1`、`cache loaded … chats=10 messages=55`、CONNECTED；`ctomall_cache_v1.json` 自动迁移为密文 **`CTENC1:hRdZaXSM…`**（14907B）；force-stop 重启后仍解密加载 10 chats/55、mapping=1、CONNECTED、FGS。截图 `screenshots/v130-updater-available-real.png`、`v130-account-after-ota.png`。
- **发现遗漏**：v1.3.0 首次加载后 `ctomall_server_ids_v1.json` 仍为旧明文（158B，`{"serverToLocal":`）；由 v1.3.1 修复（见 QA-V131）。
- 通知隐私：VISIBILITY_PRIVATE + publicVersion 代码已入版；v1.3.0 窗口内未触发新的后台通知，未将字段验证声称为已完成。

## 已知限制

- 旧 seed/协议 DB/ring log 未加密（app-private；无备份）。
- 真实媒体仅占位；未下载/播放真实媒体；用户真机 server-verdict 日志未取到，ClientOutdated 405 可能需 appVersion/桥升级；通知权限拒绝/force-stop 恢复未验；arm64 真机、TalkBack 实际音频、真机性能环境限制；独立第三方客户端。
