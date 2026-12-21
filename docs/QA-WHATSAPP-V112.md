# Ctomall AI v1.1.2-compose QA（维护版：回执规则 + 回归测试同步进发行）

- 包：`com.ctomall.ai` · code **58** · `1.1.2-compose` · label Ctomall AI
- APK：`release/CtomallAI-v1.1.2-compose.apk` · **69,423,650 bytes** · SHA-256 `6d65d47b2b0e5bc8d10dc76ef8884d3b33cb6bab1f6e945d5ad123f8fdb2b9f5`
- 签名：与 v1.1.1/v1.1.0/v1.0.x/v0.8.17 相同 release 证书 `f6163de8…d6a78a3`
- 上一版 latest：v1.1.1-compose（code57）。

## 本版改动（无用户可见行为变化）

- 将 v1.1.1 中修复的 `READ_SELF` 语义固化为纯规则 `ReceiptRules.kt`：`receiptStatusFor(receiptType)` → `READ→Read`、`DELIVERED→Delivered`、`SENDER→Sent`、`READ_SELF/PLAYED_SELF/peer_msg/未知→null`；`onReceipt` 使用该函数。
- 新增 `ReceiptRulesTest` 3 项（peer READ、own-device READ_SELF/PLAYED_SELF、DELIVERY/SENDER/unknown peer_msg）；连同 `WebClientStoreTest` 5 项，单测共 **8/8** 通过。
- 版本升至 `versionCode 58 / versionName 1.1.2-compose`；v1.1.0/v1.1.1 的 ring log（含 skip 分支）、v1.0.3 无障碍/性能/arm64 静态、v1.0.2 更新器/UI 清理、v1.0.1 自动旧历史导出、v1.0.0 MIT 真实桥全部保留。
- 目的：让源码（含回归测试锁定的规则抽取）与发行二进制一致；不新增功能、不改变 UI。

## 验证

- `:waweb:assembleRelease` 成功；`:waweb:testDebugUnitTest` **8/8**（ReceiptRulesTest 3 + WebClientStoreTest 5）；`aapt2` 确认 code58 / 1.1.2-compose。
- 5554（v1.1.1 code57 → 发布后真实应用内 OTA）验证见下（发布后追加）。
- 实时对方 READ 仍未观察到：发布前 5554 ring 21 条无 `RECEIPT type=READ`；`测试` 与 `v1.1.1 DM test 1004` 仍 delivered；cache 6/46。历史同步中的 outgoing read=113 状态与 `ReceiptRulesTest` 覆盖了 READ 映射；实时 READ 事件仍需对方手机实际读取。

## 遗留（不声称完成）

- 实时对方 READ 事件（需 ctomall-well 对方手机实际读取测试消息）。
- arm64 真机、TalkBack 实际音频、真机性能基准（环境限制）。
- 自动旧历史导出仅旧 app 升级、含旧 QA seed；少量 demo 仅 proto；独立第三方客户端。

## 发布后真实应用内 OTA（5554，v1.1.1 code57 → v1.1.2 code58）

- 5554 真实 UI More options → 检查更新（真实 GitHub latest）→ 发现 `1.1.2-compose` + release notes → 下载并安装 → SHA/大小校验 → 系统安装器 Update → Open → `versionName=1.1.2-compose`（code58）。
- 启动后 cache 6 chats/47 msgs（已包含随后到达的真实 live 入站 `安排`）、native CONNECTED；OTA 同时印证真实 READ/入站证据，详见 [QA-WHATSAPP-V113.md](QA-WHATSAPP-V113.md)。
- 截图 `screenshots/v112-updater-available-real.png`、`screenshots/v112-ota-after-upgrade.png`。
