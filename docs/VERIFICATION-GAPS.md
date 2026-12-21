# 未完成验证项与外部依赖（截至 v1.1.1-compose，2026-12-21）

## 已完成并可复核

- 发布链：v1.0.0 code52 → v1.0.1 code53 → v1.0.2 code54 → v1.0.3 code55 → v1.1.0 code56 → **v1.1.1 code57**（GitHub latest）；每版 APK/update.json 与签名一致。
- 真实应用内 OTA：v1.0.2→v1.0.3、v1.0.3→v1.1.0、v1.1.0→v1.1.1 均在 5554 实测通过（发现版本/说明/下载/SHA-256/系统安装器 Update/Open/数据保留/CONNECTED）。
- 真实账号（5554，测试群/测试直聊）：发送达到 Delivered；真实 DELIVERED 回执的 altChatJid 映射准确；重启持久化/重连；旧聊天历史自动导出（旧 glass.db/Keystore → seed 6 chats/43 msgs 并自动显示）。
- 真实 READ_SELF 事件被 ring log 捕获并据此修复 v1.1.1（不再误当对方已读）。
- 无障碍（font_scale 1.3/深色/animator=0/TalkBack 焦点+语义）、性能基线、arm64 ELF/符号/NEEDED 静态等效。

## 尚未验证（需要外部条件）

1. **真实对方 READ 回执**
   - 现状：只抓到本账号主设备的 `READ_SELF`；向 ctomall-well 发 DM 得到 DELIVERED，但 80s 内未 READ；发到测试群的消息也停在 delivered。
   - 需要：测试对方账号打开会话阅读（或一个能配合回复的真实账号）；届时 `bridge_events_ring.log` 应出现 `receiptType=READ`、`isPrimaryActive=false`，对应消息状态应升为 Read（v1.1.1 已修复解析/定位）。
2. **真实对方新入站文本进 UI**
   - 现状：5554 无新入站消息；之前 v1.0.0 首次 OTA 的 15 条 `MESSAGE_UPSERT` 被跳过（当时无诊断日志，之后不重放）；字段审查已确认与 MIT 源码一致，跳过可能为空 body/already seen，但未确认。
   - 需要：对方回复一条文本；v1.1.0 起 ring log 记录 MESSAGE_UPSERT 摘要与 skip 原因（no id/no chat/empty body/already seen），据此可定位与修复。
3. **新用户真实 QR 实际扫码配对**
   - 现状：fresh release 已生成并显示真实 QR；未用第二部真实手机/WhatsApp 账号扫码完成“配对→历史同步→发送”。
   - 需要：一部已登录 WhatsApp 的真实手机对 fresh release QR 扫码；本环境只有 5554 已登录测试账号与已关闭的隔离模拟器，无法完成。
4. **TalkBack 实际语音输出**
   - 现状：TalkBack 服务已启用/绑定、焦点绿框与语义审计通过；无音频监听，不声称实际听到朗读。
   - 需要：人工在真机听读或音频捕获。
5. **arm64 真机运行**
   - 现状：仅 ELF64 AArch64/符号/NEEDED 静态验证；环境仅 x86_64 系统镜像。
   - 需要：arm64 Android 真机/系统镜像安装运行。
6. **性能真机基准**：当前仅 5554 软件 GPU 模拟器基线（冷启 2.15–2.53s、PSS 61.5MB、gfxinfo 样本含 uiautomator 开销），不是真机流畅度评估。

## 下一步建议

- 若用户能配合：在测试对方手机打开 ctomall-well/测试群读消息并回复一条文本；或用第二部手机扫描 fresh release QR 完成配对。随后用 5554 的 ring log 与 UI 验证 READ、新入站映射，必要时发布下一补丁版（新 code）。
- 否则代码侧可继续做非验证性优化/清理，但上述 1–3 项无法在单账号/单设备条件下诚实验证。
