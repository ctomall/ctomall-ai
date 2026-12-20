# 5554 真实账号端到端回归记录（2026-12-20，用户已授权）

> **结论：历史数据保留与 App 重连通过；真实发送/ACK 阻塞，v1.0.0 暂缓发布。** 
> 用户通过会话内确认明确选择：**“授权：在 5554 上保留数据升级并做真实回归”**（选项说明：允许安装候选 APK、先备份/保留数据，验证真实历史/接收/发送/ACK/断线重连；如必须清数据或无法回退需再次确认）。本次没有清数据、没有降级、没有删除任何会话或消息。

## 1. 测试对象与隐私边界

- 设备：`emulator-5554`（另一台已 linked 的 AVD，**不是 QA 机 5558**），`com.ctomall.ai`。
- 升级前版本：**v0.5.0-compose (code 29)**，`linked=true / status=open / hasQr=false`，包签名 `f6163de8…d6a78a3`（与候选 APK 相同）。
- 升级前 `/api/chats` 5 个会话：
  - **2 个真实会话**，JID 域都是 `@lid`（含原显示名 `ctomall-well` 的测试会话；另一会话有真实入站“你好测试”）。 
  - **3 个既有 QA seed 假会话**：`8613912345678@s.whatsapp.net`、`8613800138000@s.whatsapp.net`、`120363000000000001@g.us`（不是真实 WhatsApp 消息；非本次添加）。
- `ctomall-well` 升级前有 9 条历史：7 条 `fromMe=true`（`read=2`, `delivered=5`）、2 条入站；UI 显示“已关联设备”。
- 中继 job `pwsh-3aabb40f49c74b36` 与 host forward `18788→8788` 保留；真实手机号/JID/消息正文/截图不写入本仓库；私有截图保存在本机 `%TEMP%\ctomall-real-account\`（未入库）。
- 升级前应用数据备份（本机临时目录，未入库）：`C:\Users\sdkmgj\AppData\Local\Temp\ctomall-5554-pre-v085-data.tar.gz`，**691,799 bytes**，SHA-256 `555946d1158f0ea62bda41f4e0ca8be034704f1035f5ed652d7c47686a7a92f2`（含 `/data/user/0` 与 `/data/user_de/0/com.ctomall.ai`；旧 APK 另存在临时目录）。恢复方式：停 App 后以 root 解包回原数据目录；需用户确认才执行回滚。

## 2. 时间线与实际结果

| 步骤 | 版本 | 结果 |
|---|---|---|
| 备份 + 校验签名 | 旧 v0.5.0 code29 | 备份成功；旧/新签名一致；未 `pm clear` |
| 保留数据升级 | v0.8.5 code39 | `adb install -r` Success；**14 秒**后 linked/open；5 个会话、9 条历史、`read=2/delivered=5` 全保留 |
| 首次检查 UI | v0.8.5 code39 | **发现空名称 bug**：桥 `/api/chats` 的 `ctomall-well.name=null`，UI 显示字面量 **“null”**；消息仍在 |
| force-stop→重启 | v0.8.5 code39 | **16 秒**后 linked/open；历史仍在；name 仍为 null（不是首次连接的暂时现象） |
| 修复候选 | v1.0.0 候选 code40（仅名称回退改动） | 保留数据安装 Success；**18 秒**后 linked/open；UI 显示 `+61…` 回退，`literal null` 计数 0 |
| 真实发送/ACK 测试 | v0.8.5 / v1.0.0 候选（发送代码相同） | **阻塞**：`/api/send` 返回 `{"ok":true}`，但 `/api/messages` 不回写；见第 3 节 |
| 候选改名补丁 | **v0.8.6 code40** | 保留数据安装 Success；**18 秒**后 linked/open；5 个会话、9 条消息仍在；UI 空名称回退正常，无 “null” |
| 断线重连 | v0.8.5 / v0.8.6 | 两种重连证据：升级/force-stop 后 14–18 秒 relink；见第 4 节（未做真实长时断网） |

- 升级后 `/api/chats` 仍只有这 5 个会话；原始历史没有被清、没有被 seed 覆盖。
- 5554 结束时状态：**v0.8.6-compose (code 40)**，linked/open，数据保留；但本地 outbox 留有一条测试消息的 `sent` 状态（UI 显示“已交给桥”等待回写）。
- 回滚到 v0.5.0 需要停 App、解包备份并安装旧 APK；本次未执行，因为当前候选保留了历史且名称问题已修复。

## 3. 真实发送 / ACK：确认阻塞（不能算成功）

**测试 1：真实 UI 输入并点发送**（v1.0.0 候选，发送代码与 v0.8.6 相同）

- 在 `ctomall-well` 线程输入 `v1.0.0-real-account-regression-test` 并点发送。
- UI 立刻显示新气泡和“已交给桥”；`compose_preview_outbox.xml` 中该项 `state=sent`；提示“已交给本机桥发送。等待 /api/messages 回写；回执以桥为准。”
- 轮询 `/api/messages` **数分钟**：始终 **9 条**，没有该消息；`/api/chats` 的 `lastAt/lastText` 未变；ACK 未收到。重启 App、等待及网络测试后仍未回写。

**测试 2：直接 POST `/api/send`（绕过客户端）**

- `POST http://127.0.0.1:18788/api/send`，body `{"to":"<ctomall-well @lid>","text":"v1.0.0-real-account-regression-probe"}` → 返回 `{"ok":true}`；3 秒后 `/api/messages` 仍 9 条、无该文本。
- 自发送（`to` 换成 session `me` 的号码 JID，文本 `v1.0.0-self-regression-test`）→ 返回 `{"ok":true}`，但 `/api/chats` 仍 5 个，没有新会话/新消息。
- 诊断性非法收件人（`invalid-jid` 与不存在的号码，文本 `v1.0.0-invalid-probe`）→ HTTP 连接被异常关闭，session 短暂 `linked=true status=idle`，**约 6 秒后自行恢复 open**；未产生会话/消息。此探测仅用于定位，不作为发送成功证据，也不应视为接口设计合理。

**判定**：

- 不能宣称真实发送成功、送达或已读；能确认的只有“桥接 HTTP 返回 ok”。消息可能已交给桥的发送队列，但没有 `/api/messages` 回写、没有 ACK，原因为 **原生桥 `/api/send`（尤其 `@lid` 目标）**，客户端无法在本轮用现有代码修复。
- 因此 **v1.0.0 不发布**；v0.8.6 只发布空名称回退修复，UI 仍会如实显示“已交给桥”，不伪造送达/已读。
- 真实收件人是否实际收到该测试文本**未证实**；请把它当作可能已发给真实联系人。若需要，请用户在真实手机核对；不要重复发送。

## 4. 真实接收 / 断线重连

- **真实历史（通过）**：9 条既有历史（含 2 条入站、7 条出站回执）在升级/重连后完整显示；2 条真实会话都在。
- **真实新接收（未验证）**：本轮没有第二台真实手机向该账号发新消息；只看到历史入站，不能宣称验证了“新消息实时接收”。
- **重连（通过，范围有限）**：App 升级后 14 秒、force-stop→启动 16 秒、v1.0.0→v0.8.6 后 18 秒恢复 linked/open；历史未丢；旧 `linked` 会话未重新扫码。
- **长时网络中断（未完成）**：`cmd connectivity airplane-mode enable` 后 3 秒 session 仍 open；`after_disable` 后系统 Connectivity 显示 MOBILE NR CONNECTED + VALIDATED（`ping` ICMP 不通，但真实 HTTP 会话 open）。此测试没有造成可观察的断线，不能当“网络断线重连”证据；只算 App/桥重启重连证据。
- 测试结束 5554 仍 linked/open，中继与 forward 18788 保留。

## 5. 结论 / v1.0.0 门槛

- **已完成（授权范围内）**：保留数据升级 v0.5.0→v0.8.5→v1.0.0 候选→v0.8.6；真实历史保留；App/桥重启重连；发现并修复客户端空名称 UI bug（v0.8.6）。
- **阻塞 v1.0.0**：真实 `/api/send` 只返回 ok，不回写 `/api/messages`、无 ACK，真实发送/送达/已读无法验证；需要原生桥修复/定位（`@lid` 收件人、send API 实现或对端映射）。
- **仍未验证**：真实新入站消息、真实 AI provider、真机硬件 GPU/耗电、Android 8–11/arm64、字体 1.5/2.0、TalkBack 逐句验收。
- **v0.8.6** 为当前 stable latest 候选（名称回退补丁）；v1.0.0 暂缓，待原生发送阻塞修复后再跑真实发送/ACK、完整 QA 与 v0.8.6→v1.0.0 OTA。

## 6. Round 11 追加取证（2026-12-20，同一次授权范围内）

- 只读分析 `libglassbridge.so`：内嵌 Web UI 的 `sendMessage()` 普通发送调用 `POST /api/session/send`（期望 `data.message`），引用发送用 `POST /api/quote`；但路由字符串表只有 `/api/send`，没有 `/api/session/send`。
- 5554 上实测：`POST /api/session/send` → **404**；`POST /api/quote`（合法 `@lid` + 引用既有消息）→ `{"ok":true}` 但 `/api/messages` 仍 9 条、无回写；测试脚本 catch 分支误发的 `/api/send` `{"to":<@lid>,"text":"x"}` 也是 ok 无回写。
- 新增测试文本：`v1.0.1-session-send-regression-test`（404，未发送）、`x`（ok 无回写）、`v1.0.1-quote-send-regression-test`（ok 无回写）；同样**无法确认真实送达、请勿重复发送**。
- 本轮结束状态：5554 仍 v0.8.6 code40，linked=true/open，chats=5，真实测试会话 9 条，本地 outbox 仅 Round 10 UI 测试的 `sent` 项；未清数据。
- 详细二进制证据与路由表：[BRIDGE-SEND-INVESTIGATION-2026-12-20.md](BRIDGE-SEND-INVESTIGATION-2026-12-20.md)。结论：包装层/路由不自洽且发送不生效，客户端无法修复；需原生源码或新 `.so`。

## 7. Round 12 追加（v0.8.7，未发送新消息）

- 在 5554 上保留数据安装 v0.8.7 code41（Success，17 秒后 linked/open，5 会话、真实测试会话 9 条历史仍在），**没有调用 `/api/send`、没有新发消息**。
- 打开真实测试会话后，Round 10 的 UI 测试项 `v1.0.0-real-account-regression-test` 由 outbox `sent` 自动过期成 `unconfirmed`；UI 唯一显示“未确认送达 · 点击查看或移除”，点开为“发送未确认”对话框（说明 ok 不代表送达，按钮再试一次/移除/关闭），已关闭未再试/未移除。私有截图 `%TEMP%\ctomall-real-account\v087-unconfirmed-bubble.png` 未入库。
- 结论：客户端不再把无回写的 ok 长期呈现为“已交给桥”；原生发送阻塞不变，v1.0.0 仍暂缓。QA 证据：[QA-WHATSAPP-IOS-V087.md](QA-WHATSAPP-IOS-V087.md)。
