# Ctomall AI v1.6.1-compose QA（会话操作持久化修复）

- 包：`com.ctomall.ai` · code **69** · `1.6.1-compose` · label Ctomall AI
- APK：`release/CtomallAI-v1.6.1-compose.apk` · **69,456,506 bytes** · SHA-256 `4d4f0e96af0ca8016dbce29de0ea2aeb91babd729d018a4ea1948af091afdfff`
- 签名：同 release 证书 `f6163de8…d6a78a3`；上一版 latest：v1.6.0-compose（code68）。

## 本版修复（v1.6.0 实测发现）

v1.6.0 在 5554 实测（v1.5.0→v1.6.0 真实 OTA，首次检查即发现、code68）：

- 打开 QA 群 chat（`OPEN_CHAT` 深链）初始 chips `置顶 / 免打扰 / 归档`；依次点按后 UI 即时回写：
  - 置顶 → `取消置顶 / 免打扰 / 归档`；logcat `native event CHAT_META_UPDATE kind=PIN`
  - 免打扰 → `取消置顶 / 取消免打扰 / 归档`；logcat `native event CHAT_META_UPDATE kind=MUTE`
  - 归档 → `取消置顶 / 取消免打扰 / 取消归档`（未见原生 ARCHIVE 日志，本地调用未失败）
- **但 force-stop 重启后 chips 回到 `置顶 / 免打扰 / 归档`，归档列表未保留该会话。**
- 根因：`WuppWhatsAppBridge.persistLocked()` 写 chat JSON 只写 id/name/lastText/lastTimestamp/isGroup，未写 `isPinned/isMuted/isArchived/isFavorite/unreadCount`；`loadSeedIfPresent()` 也未读这些字段。虽然在内存/UI 与原生事件回写正常，但加密 cache 落盘时丢失 flags。
- v1.6.1 修复：
  - `persistLocked()` chat JSON 增写 `isPinned/isMuted/isArchived/isFavorite/unreadCount`（仍整体加密 `CTENC1:`）。
  - `loadSeedIfPresent()` 构造 WebChat 时恢复 `isPinned/isMuted/isArchived/isFavorite/unreadCount`；旧 cache 无字段默认 false/0 向后兼容。
  - 其余保持 v1.6.0（pinChat/muteChat/archiveChat 调用、本地幂等回写、ChatsReplaced、chips、失败 Snackbar）。

## 验证

- release 构建成功；`:waweb:testDebugUnitTest` **26/26**；aapt2 确认 code69 / 1.6.1-compose。
- 待测/已追加：5554 v1.6.0→v1.6.1 真实 OTA；再次置顶/免打扰/归档 → force-stop 重启 → chips 保持取消态/归档区含该会话；取消归档/免打扰/置顶恢复初始并再次重启确认；回归 FGS/密文/映射。

## 限制/未验

- 服务端多设备同步是否成功未独立核实（本机原生 PIN/MUTE 回写事件已见；ARCHIVE 原生日志未见）。
- 其余既有：QR terminal 重置待用户真机；通知权限被拒/无定时唤醒；旧 seed/协议 DB/ring log 未加密；媒体仅占位；arm64/TalkBack 音频/真机性能环境限制；独立第三方客户端。
