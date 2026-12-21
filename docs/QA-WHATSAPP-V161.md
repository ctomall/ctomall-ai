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
- **5554 v1.6.0→v1.6.1 真实 OTA**：首次检查即发现 `1.6.1-compose`（iterations=0）→ 安装器 Update → **code69**（`versionName=1.6.1-compose`）。
- 打开 QA 群初始 chips `置顶 / 免打扰 / 归档`；依次点按 → `取消置顶 / 免打扰 / 归档` → `取消置顶 / 取消免打扰 / 归档` → `取消置顶 / 取消免打扰 / 取消归档`；logcat 再次收到 `CHAT_META_UPDATE kind=PIN`、`kind=MUTE`。
- **force-stop 重启（OPEN_CHAT 深链打开）**：16s 后 `cache loaded 10 chats/57`、CONNECTED；chips = **`取消置顶 / 取消免打扰 / 取消归档`**（持久化修复生效，不再复位）。返回列表：顶部显示 `Archived / 1 archived`，QA 群从主列表隐藏（`screenshots/v160-archive-list.png` 含真实联系人列表，未提交）。
- **恢复初始**：再次打开该群，依次 `取消归档` → `取消免打扰` → `取消置顶`，chips 依次变为 `取消置顶 / 取消免打扰 / 归档` → `取消置顶 / 免打扰 / 归档` → `置顶 / 免打扰 / 归档`；logcat 收到 `CHAT_META_UPDATE kind=ARCHIVE`、`kind=MUTE`（取消归档/免打扰的原生回写事件）；返回列表 `Archived/归档` 行消失（0 归档）。
- **最终 force-stop 重启**：chips = `置顶 / 免打扰 / 归档`（初始状态）；`server id map loaded mappings=1`、`cache loaded 10 chats/57`、CONNECTED、FGS `isForeground=true foregroundId=41`；两文件仍 `CTENC1:` 密文（cache `CTENC1:CbH1ohN…`、mapping `CTENC1:fRmsmtl…`）。
- 结论：会话操作前端 chip→Store→`WhatsAppBridge`→真实 Wupp `pinChat/muteChat/archiveChat` 调用、即时 UI 回写、原生 PIN/MUTE/ARCHIVE 事件回写（原生事件在打开归档/取消归档时实际到达）、加密 cache 持久化与重启恢复、归档列表与恢复初始均实测通过；5554 保持 QA 群初始 flags。

## 限制/未验

- 服务端多设备同步是否成功未独立核实（本机原生 PIN/MUTE 回写事件已见；ARCHIVE 原生日志未见）。
- 其余既有：QR terminal 重置待用户真机；通知权限被拒/无定时唤醒；旧 seed/协议 DB/ring log 未加密；媒体仅占位；arm64/TalkBack 音频/真机性能环境限制；独立第三方客户端。
