# Ctomall AI v1.11.1-compose QA（群资料 UI 接桥闭环）

- 包：`com.ctomall.ai` · code **76** · `1.11.1-compose`
- APK：`release/CtomallAI-v1.11.1-compose.apk` · **69,505,658 bytes** · SHA-256 `c03917cd017a7553f385df79e5e261f34adc6b3839fa801188fa0c6356ddc94e`
- 签名：同 release 证书 `f6163de8…d6a78a3`；上一版 latest：v1.11.0-compose（code75）。

## 本版改动

- Store（`WebClientStore.kt`）：`WebUiState` 新增 `groupSummary/groupSummaryLoading/groupSummaryError`；`loadGroupSummary(groupJid)`（防重入，清空旧结果，`bridge.fetchGroupSummary`→成功放 summary；失败/空结果写错误提示）；`clearGroupSummary()`。
- ChatScreen：新增 `groupSummary/groupSummaryLoading/groupSummaryError/onLoadGroupInfo/onCloseGroupInfo` 参数；`ChatActionStrip` 在群聊时新增 **`群资料` chip**（selected=面板打开）；点击打开 `GroupInfoSheet` 并调用 `onLoadGroupInfo`。
- `GroupInfoSheet`（ModalBottomSheet + 垂直滚动）：加载中 `正在通过协议桥加载群资料…`；成功显示群名（subject 回退 chat.name）、`N 位成员 · M 位管理员`、简介、HorizontalDivider、成员 JID 列表（前 60 位，管理员 PillBadge）、超过 60 提示；失败显示错误 + `重试`；底部 `关闭`。
- WebApp 两处 ChatScreen（宽屏/compact）传入 Store 状态与 `loadGroupSummary(activeChat.id)` / `clearGroupSummary` 回调。
- 测试：`WebClientStoreTest.groupSummaryLoadsThroughBridgeAndClearResetsState`（配置 RecordingBridge.groupSummaryResult → load → state 断言 → clear）；总 **35/35**。
- `versionCode 76 / 1.11.1-compose`。

## ui-motion
- 本版不新增动效（一次只做一个）；沿用已有 `LocalReduceMotion`/`ReactionSummary`/`WaBottomNav`；群资料面板使用 Material3 ModalBottomSheet 默认过渡。

## 验证
- release 构建成功；单测 **35/35**；aapt2 确认 code76 / 1.11.1-compose。
- 5554 仍停 fresh QR（未重配）→ 群资料 chip/sheet 运行时与真实 `getGroupInfoJson` 调用未实测；本轮 `adb install -r` v1.11.1 → `Success`，`versionName=1.11.1-compose`、UI `Link Ctomall AI` + fresh QR ImageView、FGS `isForeground=true`；应用内 OTA 未测。
- 限制：群成员仅显示 JID，未解析联系人名/头像；最多显示 60 位；仅群聊显示 chip；真实 bridge 调用因未登录未验证；v1.7–v1.10 未验项延续。
