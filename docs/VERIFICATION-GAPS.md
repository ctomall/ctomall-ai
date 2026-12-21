# 验证状态与剩余缺口（截至 v1.1.1-compose，2026-12-21 更新）

## 已在真实账号/真实手机协助下完成

- 版本链：v1.0.0 code52 → v1.0.1 code53 → v1.0.2 code54 → v1.0.3 code55 → v1.1.0 code56 → **v1.1.1 code57**（GitHub latest）；每版 APK/update.json 与签名一致。
- 真实应用内 OTA：v1.0.2→v1.0.3、v1.0.3→v1.1.0、v1.1.0→v1.1.1 均在 5554 实测通过。
- 5554 真实已登录会话：发送 test group/DM → Delivered；真实 DELIVERED altChatJid 回执定位正确；重启持久化/重连；旧聊天历史自动导出（旧 glass.db/Keystore → seed 6 chats/43 msgs 自动显示）。
- 真实 READ_SELF 事件捕获并据此修复 v1.1.1（不再误当对方 Read）。
- **用户用真实手机扫描 fresh v1.1.1 QR 成功（2026-12-21 10:24）**：隔离 5564 全新安装→QR显示→扫码→`515 expected after pairing`→`CONNECTED loggedIn=true deviceSlot=37`；详见 `QA-WHATSAPP-V111-FRESH-PAIR.md`。
- **fresh 配对后真实入站验证**：HISTORY_SYNC_BATCH=4；new chat=11、new message=225（fromMe=false **108 条真实对方入站** / fromMe=true 117）；cache 11 chats/225 msgs 并显示 UI。
- **跳过 MESSAGE_UPSERT 根因确认**：18 条 skip 全为 empty_body（UNKNOWN/PTT/IMAGE/AUDIO/TEXT空正文），无字段名/no-id/no-chat/already-seen 问题；文本 MVP 有意跳过空正文媒体/协议。Round8 进一步确认 UNKNOWN/fromMe 空 body 含 app-state key-share 协议消息（BadMac 瞬态重试后 `Processed app state key share: 1 stored, 0 failed`），不是用户文本丢失。
- 无障碍（font_scale 1.3/深色/animator=0/TalkBack 焦点+语义）、性能基线、arm64 ELF/符号/NEEDED 静态等效。

## 剩余未验证（较少，不声称完成）

1. **实时对方 READ 回执事件**
   - 现状：5554 的测试 DM 停在 delivered；5564 fresh 历史同步带出 outgoing read=113 的历史状态，但本次窗口没有 native RECEIPT type=READ 实时事件；Round10 用户 resume 后，5554 收到本账号另一设备发出的 live 文本 `测试`（群，fromMe=true）并映射进 cache/UI，peer 实时回 DELIVERED，但仍无 READ；READ_SELF（群/主设备）与 peer_msg 均正确忽略。
   - 需要：测试对方在测试会话（如 ctomall-well，61496147103902@lid）真实读取一条新发出的测试消息，使 5554/5564 收到 `RECEIPT type=READ`（isPrimaryActive=false）；v1.1.1 已修复 READ_SELF 与 altChatJid 定位，届时检查 ring log 与 UI 状态。Round11 复查仍无 READ；抽取 receiptStatusFor 后的源码 compileReleaseKotlin 通过，单测 8/8。
2. **arm64 真机运行**：环境仅 x86_64 系统镜像；已完成 ELF64 AArch64/符号/NEEDED 静态验证，未真机。
3. **TalkBack 实际音频朗读**：已验证启用/绑定/焦点框/语义；无音频监听，未声称听见朗读。
4. **真机性能基准**：目前仅 5554 软件 GPU 模拟器基线（冷启 2.15–2.53s、PSS 61.5MB、gfxinfo 含 uiautomator 开销），不是真机评估。

## 隐私说明

- fresh 配对同步了真实账号的联系人与消息；仓库只记录聚合数量/事件类型/状态，**不含真实联系人号码、姓名、消息正文，也未提交 fresh-paired 原始截图/缓存/完整日志**。
- 5564 已在验证后关闭；5554 保留为已登录测试/验证设备（v1.1.1 code57）。
