// QA-only in-memory bridge for exercising outbox auto-flush / ACK mapping.
// It is NOT WhatsApp and it is not used by the APK. It mimics the subset of
// whatsapp-rust bridge HTTP that the real inbox calls and identifies itself
// with `mock: true` in /api/session, which the H5 UI shows as "QA Mock".
//
// Usage: node tools/mock-bridge.mjs [port=8788]
// Then (with the app not yet in realinbox):
//   adb reverse tcp:8788 tcp:8788
// and open 我的 -> 真实消息（桥内） via the UI / WebView CDP.
import http from "node:http";

const PORT = Number(process.argv[2] || 8788);
const LONG = process.argv.slice(3).includes("long");
const JID = "8613912345678@s.whatsapp.net";
const NAME = "阿哲";
const t0 = Date.now();
let seq = 0;
const messages = [
  { id: "mock-in-1", chat: JID, fromMe: false, ts: t0 - 900000, text: "周五的票买好了", status: "" },
  { id: "mock-out-1", chat: JID, fromMe: true, ts: t0 - 860000, text: "几点场？", status: "read" },
  { id: "mock-in-2", chat: JID, fromMe: false, ts: t0 - 820000, text: "19:40，万达 6 号厅", status: "" },
  { id: "mock-out-2", chat: JID, fromMe: true, ts: t0 - 780000, text: "行，我提前半小时到", status: "read" }
];
const longChats = LONG ? Array.from({ length: 16 }, (_, index) => {
  const n = String(index + 1).padStart(2, "0");
  const lines = [
    "这是 QA 长列表的测试摘要，不是真实 WhatsApp 消息。",
    "滚动内容应该穿过底部 Liquid Glass 栏并被实时模糊。",
    "Haze 长列表验收 · 仅用于检查底部玻璃的流光效果。",
    "暗色模式下，同样的内容应当显示深色卡片与浅色文字。"
  ];
  return {
    jid: `qa-long-${n}@demo.invalid`,
    name: `QA 长列表 ${n}`,
    lastAt: t0 - 15000 - index * 210000,
    lastText: lines[index % lines.length],
    count: index % 3 === 0 ? (index % 4) + 1 : 0
  };
}) : [];

function chatList() {
  return [chatSummary(), ...longChats].sort((a, b) => b.lastAt - a.lastAt);
}

function publicMessage(m) {
  return {
    id: m.id, chat: m.chat, from: m.chat, fromMe: m.fromMe, ts: m.ts,
    type: "conversation", text: m.text, status: m.status || "",
    media: null, mediaUrl: null, name: null, reactions: []
  };
}

function chatSummary() {
  const last = messages[messages.length - 1];
  return {
    jid: JID, name: NAME,
    lastAt: last ? last.ts : 0,
    lastText: last ? last.text : "",
    count: messages.filter((m) => m.chat === JID).length
  };
}

function sendJson(res, status, body) {
  const bytes = Buffer.from(JSON.stringify(body));
  res.writeHead(status, {
    "content-type": "application/json; charset=utf-8",
    "content-length": bytes.length,
    "cache-control": "no-store"
  });
  res.end(bytes);
}

function readBody(req) {
  return new Promise((resolve) => {
    let text = "";
    req.on("data", (c) => { text += c; if (text.length > 65536) req.destroy(); });
    req.on("end", () => resolve(text));
    req.on("error", () => resolve(""));
  });
}

const server = http.createServer(async (req, res) => {
  const url = new URL(req.url, "http://127.0.0.1");
  console.log(`[${new Date().toISOString().slice(11, 23)}] ${req.method} ${url.pathname}${url.search}`);
  if (req.method === "GET" && url.pathname === "/api/session") {
    return sendJson(res, 200, {
      session: {
        id: "me", status: "open", hasQr: false, linked: true, mock: true,
        storeKind: "mock", storeMode: "mock", storeBytes: 0,
        net: "mock qa bridge", me: { id: JID, number: "8613912345678", name: "阿哲 (QA Mock)" }
      },
      chats: chatList().length, messages: messages.length, mock: true
    });
  }
  if (req.method === "GET" && url.pathname === "/api/chats") {
    return sendJson(res, 200, { chats: chatList(), mock: true });
  }
  if (req.method === "GET" && url.pathname === "/api/messages") {
    const chat = url.searchParams.get("chat") || "";
    const long = longChats.find((item) => item.jid === chat);
    if (long) {
      return sendJson(res, 200, {
        chat,
        messages: [publicMessage({
          id: `long-${chat}`, chat, fromMe: false, ts: long.lastAt, text: long.lastText, status: ""
        })],
        mock: true
      });
    }
    const list = messages.filter((m) => !chat || m.chat === chat).sort((a, b) => a.ts - b.ts);
    return sendJson(res, 200, { chat, messages: list.map(publicMessage), mock: true });
  }
  if (req.method === "POST" && url.pathname === "/api/send") {
    const body = JSON.parse((await readBody(req)) || "{}");
    const to = String(body.to || "");
    const text = String(body.text || "");
    if (!to || !text) return sendJson(res, 400, { error: "to and text required" });
    if (text.includes("FAIL")) return sendJson(res, 400, { error: "mock forced failure" });
    const now = Date.now();
    const msg = {
      id: "mock-out-" + (++seq) + "-" + now,
      chat: to, fromMe: true, ts: now, text, status: "delivered"
    };
    messages.push(msg);
    console.log(`[${new Date().toISOString().slice(11, 23)}] accepted ${msg.id} -> delivered; read in 5s if polled`);
    setTimeout(() => {
      if (msg.status === "delivered") msg.status = "read";
      console.log(`[${new Date().toISOString().slice(11, 23)}] ACK read ${msg.id}`);
    }, 5000);
    return sendJson(res, 200, { ok: true, id: msg.id, state: "delivered" });
  }
  if (req.method === "GET" && url.pathname === "/api/health") {
    return sendJson(res, 200, { ok: true, mock: true, messages: messages.length });
  }
  return sendJson(res, 404, { error: "not found" });
});

server.listen(PORT, "127.0.0.1", () => {
  console.log(`mock bridge listening on 127.0.0.1:${PORT} (QA ONLY — NOT WHATSAPP)`);
});
