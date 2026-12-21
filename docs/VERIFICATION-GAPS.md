# 验证状态与剩余缺口（截至 v1.1.3-compose，2026-12-21 更新）

## 已在真实账号/真实手机协助下完成

- 版本链：v1.0.0 code52 → v1.0.1 code53 → v1.0.2 code54 → v1.0.3 code55 → v1.1.0 code56 → **v1.1.1 code57**（GitHub latest）；每版 APK/update.json 与签名一致。
- 真实应用内 OTA：v1.0.2→v1.0.3、v1.0.3→v1.1.0、v1.1.0→v1.1.1 均在 5554 实测通过。
- 5554 真实已登录会话：发送 test group/DM → Delivered；真实 DELIVERED altChatJid 回执定位正确；重启持久化/重连；旧聊天历史自动导出（旧 glass.db/Keystore → seed 6 chats/43 msgs 自动显示）。
- 真实 READ_SELF 事件捕获并据此修复 v1.1.1（不再误当对方 Read）。
- **用户用真实手机扫描 fresh v1.1.1 QR 成功（2026-12-21 10:24）**：隔离 5564 全新安装→QR显示→扫码→`515 expected after pairing`→`CONNECTED loggedIn=true deviceSlot=37`；详见 `QA-WHATSAPP-V111-FRESH-PAIR.md`。
- **fresh 配对后真实入站验证**：HISTORY_SYNC_BATCH=4；new chat=11、new message=225（fromMe=false **108 条真实对方入站** / fromMe=true 117）；cache 11 chats/225 msgs 并显示 UI。
- **真实世界实时对方 READ 回执（2026-12-21 11:00:47）**：`RECEIPT type=READ chat=群 isPrimaryActive=false sender=8613370968882 ids=[…, 3AFA8BC5…]`；`测试` cache/UI 由 delivered→**read**。同时收到真实 live 对方入站 `安排`（fromMe=false）→cache 47、UI 群聊显示。
- **v1.1.2/v1.1.3 发布与真实 OTA**：v1.1.2（code58 回执规则/8 项测试）从 v1.1.1 OTA 成功；v1.1.3（code59 serverId↔localId 映射持久化）从 v1.1.2 OTA 成功（5554，cache 6/47→48、CONNECTED）。
- **v1.1.3 映射持久化**：发送新消息 `v1.1.3 read-after-restart 1110` → `ctomall_server_ids_v1.json` 落盘（local-233a… ↔ 3EB09C21…）→ force-stop 重启日志 `server id map loaded mappings=1` → cache 6/48、CONNECTED。
- **跳过 MESSAGE_UPSERT 根因确认**：18 条 skip 全为 empty_body（UNKNOWN/PTT/IMAGE/AUDIO/TEXT空正文），无字段名/no-id/no-chat/already-seen 问题；文本 MVP 有意跳过空正文媒体/协议。Round8 进一步确认 UNKNOWN/fromMe 空 body 含 app-state key-share 协议消息（BadMac 瞬态重试后 `Processed app state key share: 1 stored, 0 failed`），不是用户文本丢失。
- 无障碍（font_scale 1.3/深色/animator=0/TalkBack 焦点+语义）、性能基线、arm64 ELF/符号/NEEDED 静态等效。

## 剩余未验证（较少，不声称完成）

1. **v1.1.3 持久化映射后的 READ-after-restart 最终确认**
   - 现状：v1.1.3 已发送新消息 `v1.1.3 read-after-restart 1110`（local-233a… ↔ 3EB09C21…）并落盘映射；重启后 `server id map loaded mappings=1`；但等待 90s 对方尚未 READ 该新消息（仍 delivered）。此前实时对方 READ 回执（`测试`→read）已验；本次只差“重启后收到该新消息的 READ→本地消息状态变 read”的最终一步。
   - 需要：对方手机在测试群读取 `v1.1.3 read-after-restart 1110` 或回复；随后 5554 ring log 应出现 `RECEIPT type=READ … ids=["3EB09C216E6C680E1D9998"]`，cache 本地 id local-233a… 应由 delivered→read（经持久化 serverToLocal 映射）。Round14：新增 `resolveReceiptLocalId` 纯函数与第 4 项 ReceiptRulesTest（单测 9/9，compileReleaseKotlin 通过；行为等同 v1.1.3 未重发）；5554 ring 33 条仍无新消息 READ。
2. **arm64 真机运行**：环境仅 x86_64 系统镜像；已完成 ELF64 AArch64/符号/NEEDED 静态验证，未真机。
3. **TalkBack 实际音频朗读**：已验证启用/绑定/焦点框/语义；无音频监听，未声称听见朗读。
4. **真机性能基准**：目前仅 5554 软件 GPU 模拟器基线（冷启 2.15–2.53s、PSS 61.5MB、gfxinfo 含 uiautomator 开销），不是真机评估。

## 隐私说明

- fresh 配对同步了真实账号的联系人与消息；仓库只记录聚合数量/事件类型/状态，**不含真实联系人号码、姓名、消息正文，也未提交 fresh-paired 原始截图/缓存/完整日志**。
- 5564 已在验证后关闭；5554 保留为已登录测试/验证设备（v1.1.1 code57）。
