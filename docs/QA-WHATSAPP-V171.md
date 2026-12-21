# Ctomall AI v1.7.1-compose QA（真实 LoggedOut 401 自动切回 fresh QR）

- 包：`com.ctomall.ai` · code **71** · `1.7.1-compose` · label Ctomall AI
- APK：`release/CtomallAI-v1.7.1-compose.apk` · **69,472,890 bytes** · SHA-256 `6f4fa01ba30a5ee591dbdbb08949d9229c37726d3aa3277d352824d7f0bc430e`
- 签名：同 release 证书 `f6163de8…d6a78a3`；上一版 latest：v1.7.0-compose（code70）。

## 实测触发的真实场景（5554，2026-12-21 13:23）

- 在 v1.7.0 上准备实测消息操作、发送测试文本时，logcat 出现：
  - `nativeLog … Got LoggedOut connect failure, logging out: <failure reason=401 attrs=2 body=none>`
  - `nativeLog … Auto-reconnect disabled, shutting down.`
  - `nativeLog … Bot runner exited: Completed(AutoReconnectDisabled { … protocol_error: Some(ConnectFailure(LoggedOut)) })`
  - 发送失败 `send text failed: IQ request failed: client is not connected`（本地气泡 `Not sent`，重启后消失）
- 但**原生只通过 BRIDGE_LOG 文本报告该失败，没有向 Kotlin 回调发 `CONNECTION_STATE`/`LOGGED_OUT` 事件**；`linked` 仍为 true → UI 停在旧首页（不切 Link 页、不出二维码、刷新按钮不可见）。这正是用户反馈“不出二维码 / session halted by server verdict”的一个真实根因路径（服务端 401 LoggedOut）。
- 5554 的会话由此被 WhatsApp 服务端注销；继续真实账号出站测试需重新扫码配对（须用户协助）。

## v1.7.1 修复

- `WuppWhatsAppBridge.onNativeEvent` 的 `BRIDGE_LOG` 分支新增检测：
  - `loggedOut = msg.contains("Got LoggedOut connect failure") || msg.contains("ConnectFailure(LoggedOut)")`
  - `runnerExited = msg.contains("Bot runner exited")`
- 命中时：`linked=false`；若之前为 linked 则 emit `BridgeEvent.Error("session-logged-out")` + `BridgeEvent.ConnectionChanged(Disconnected, error="session-logged-out")`（WebUiState.isLinked=false → Compose 切 LinkDeviceScreen）。
- 对 LoggedOut 且本进程尚未自动恢复时（`@Volatile loggedOutRecoveryStarted`，`start()` 重置、`CONNECTED` 重置）：`legacyScope.launch { requestQr() }`；`requestQr` 的 terminal 分支（v1.4.0）执行 `logoutClient→shutdownClient→删除失效 wa_rust.db*/companion config→writeCompanionConfig→initClient→connectClient` → 生成全新 QR（保留本地 cache/seed/映射/ring；历史不丢）。
- 不会对普通 `Bot runner exited` 自动重置（只发断开状态，避免手动 stop 时递归/误删配对）；同一 LoggedOut 仅自动恢复一次，避免循环。
- 单测仍 **27/27**；release 构建成功；aapt2 确认 code71 / 1.7.1-compose。

## 验证（发布后追加）

- 待测：5554 v1.7.0→v1.7.1 真实 OTA（手动检查更新；会话 logged-out 状态下 UI 仍在旧首页，需确认 OTA 可用）；重启后 LoggedOut 再次被检测 → 自动 emit Disconnected → LinkDeviceScreen → 自动请求 fresh QR；UI 文本出现 `正在等待真实协议桥二维码…`/`刷新二维码`，二维码渲染；**不截图/不提交二维码本身（关联凭据隐私）**；验证本地 cache 10 chats/57 保留、wa_rust.db 重建、日志/发射事件；最终需用户扫码恢复真实出站能力。
- 待补：v1.7.0 消息操作的真实账号端到端（发送→👍→编辑→撤回）因 5554 会话被注销未完成；当前由单测（27/27）与 Demo bridge/UI 逻辑覆盖，待重新配对后用真实桥复测。

## 限制/未验

- 5554 会话 401 LoggedOut 后需用户重新扫码配对；未自动重连成功（服务端已注销，合法路径只有重配）。
- 若服务端原因为 ClientOutdated 405/TemporaryBan，fresh QR 仍可能出现但配对/连接被拒；需要日志。
- 真实消息操作的入站/出站协议级验证待重新配对；本版仅实时验证自动切 Link/fresh QR。
- 既有：通知权限被拒/无定时唤醒、旧协议 DB/seed/ring 未加密、媒体占位、arm64/TalkBack/真机性能环境限制、独立第三方客户端。
