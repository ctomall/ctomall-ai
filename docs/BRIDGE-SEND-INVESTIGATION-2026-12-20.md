# 原生桥发送路径取证（2026-12-20，Round 11）

> 对象：`libglassbridge.so`（glassbridge 0.2.0）与已获用户授权、仍 linked/open 的 5554 真实账号。
> 结论：**`/api/send` 是当前二进制唯一注册的发送路由，但返回 `{"ok":true}` 后既不回写 `/api/messages`、也不产生 ACK；内嵌 Web UI 依赖的 `/api/session/send` 在二进制里是 404。发送功能在原生包装层就是坏的，客户端无法靠换字段/换路由修复。** 本轮没有发布新版本，latest 仍 v0.8.6。

## 1. 二进制分析（只读）

仓库仅含预编译库，没有 `glassbridge` Rust 源码或 `Cargo.toml`：

| ABI | 路径 | bytes | SHA-256 |
|---|---|---:|---|
| x86_64 | `android/jniLibs/x86_64/libglassbridge.so` | 10,565,768 | `e43e67b30bcee6c64563c797fda031d47cf0e99fb08a0871b0c3834f6f78ae3f` |
| arm64-v8a | `android/jniLibs/arm64-v8a/libglassbridge.so` | 8,599,752 | `fc88c9d85dca8248f6a1c2d3de83c8bc643d77eefddbe08473044a1d668a3f91` |

本机 `C:\Users\sdkmgj\.cargo\registry` 只有 `whatsapp-rust 0.8.0/0.9.0` 等依赖；`.cargo\git\checkouts` 也无 `/api/send` 实现；无法在不获取原生源码/新 `.so` 的情况下重编译修复。

### 内嵌 Web UI 的实际调用（x86_64 `.so` 内嵌 JS 字符串）

`sendMessage(event)`：

```js
const data = quoteTarget
  ? await api('/api/quote', { method: 'POST', body: JSON.stringify({ chat, text, quotedId, quotedText, quotedSender }) })
  : await api('/api/session/send', { method: 'POST', body: JSON.stringify({ to: state.activeChat, text }) })
...
if (data.message && !state.messages.some((item) => item.id === data.message.id)) {
  state.messages.push(data.message)
  renderMessages(); scrollToEnd()
}
```

- 普通发送用 **`POST /api/session/send`**，期望返回 `data.message`；
- 引用发送用 **`POST /api/quote`**；
- 二进制路由字符串表（x86_64 偏移 ~707855）只列出 `/api/send`（以及 `/api/quote`、`/api/session`、`/api/messages` 等），**没有 `/api/session/send`**。
- 因此内嵌 UI 与当前原生路由表不自洽；旧 App/文档使用的 `/api/send` 虽存在，却没有真正的消息回写。

## 2. 5554 实测（v0.8.6 code40，用户已授权真实发送范围）

测试前：`linked=true status=open`，`/api/chats` 5 个，`/api/messages`（真实测试会话 `ctomall-well`，`@lid`，名称为 null）9 条。

| 请求 | 响应 | `/api/messages` | 结论 |
|---|---|---:|---|
| `POST /api/send` `{to:<@lid>,text:"v1.0.0-real-account-regression-probe"}` | `{"ok":true}` | 仍 9 条，无该文本 | 接受 ok 但不发送/不回写 |
| `POST /api/session/send` `{to:<@lid>,text:"v1.0.1-session-send-regression-test"}` | **HTTP 404** | 无变化 | 内嵌 UI 路由在当前 .so 中不存在 |
| `POST /api/send` fallback `{to:<@lid>,text:"x"}`（测试脚本 catch 分支触发） | `{"ok":true}` | 仍 9 条 | 再次 ok 无回写 |
| `POST /api/quote` `{chat:<@lid>,text:"v1.0.1-quote-send-regression-test",quotedId,quotedText,quotedSender}` | `{"ok":true}` | 仍 9 条，无该文本 | 引用发送也 ok 无回写 |
| `POST /api/send` 到自己号码 `{to:<me 号码JID>,text:"v1.0.0-self-regression-test"}`（Round 10） | `{"ok":true}` | 未产生新会话/新消息 | 自发送也不生效 |
| `POST /api/send` 非法/不存在收件人（Round 10 诊断） | 连接异常关闭；session `idle`→约 6s 后 `open` | 无 | 校验/错误处理不健壮；非有效证据 |

- Round 10 真实 UI 发送的 `v1.0.0-real-account-regression-test` 仍在 outbox 中 `state=sent`，UI 显示“已交给桥”等待回写；多分钟后仍无回写。
- 以上所有测试文本（包括 `"x"`、`v1.0.1-*`）均**未得到 `/api/messages` 回显**；不能确认是否真正送达真实联系人，**请勿再重复发送**。
- 本轮结束后 5554 仍：`linked=true status=open`、chats=5、ctomall-well messages=9、net tcp ok；App **v0.8.6-compose (code 40)**，数据未清、设备未回滚；outbox 只新增 Round 10 的本地 `sent` 项（直接 HTTP 探测不改本地 outbox）。

## 3. 结论与下一步

1. **原生桥缺陷 / 包装层未完成**：当前 `.so` 的发送路由与内嵌 UI 不匹配；`/api/send`、`/api/quote` 都只回 ok，不做真实发送或回写。**v1.0.0 不能发布**，v0.8.6 保持 latest。
2. 需要原生桥源码（`glassbridge` 包装层）或提供修复后的 `.so`：
   - 统一 Web UI 与实际路由（实现 `/api/session/send` 或让 UI 调用 `/api/send`）；
   - 让有效发送返回 `message` 并在后续 `/api/messages` 回写、状态 delivered/read；
   - 非法收件人返回明确 4xx，不异常断连；
   - 重新生成 x86_64/arm64 两个 ABI，更新 `getBridgeVersion`/包。
3. 原生修复并重新构建前，不建议再做真实发送探测；继续用 QA Mock（`tools/mock-bridge.mjs`）验证客户端 UI/Outbox 逻辑，真实账号不再发送。
4. 修复 `.so` 后重跑：5554 保留数据升级、真实发送/ACK/重连、正常/font13/anim0/dark QA、v0.8.6→v1.0.0 真实 latest OTA，再考虑 v1.0.0。
