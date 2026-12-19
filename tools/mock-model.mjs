// QA-only OpenAI-compatible chat-completions stub for the real AI draft flow.
// It is deterministic, does no model inference, and is NOT shipped in the APK.
// It returns a JSON draft using only the last source quote the app sent.
//
// Usage: node tools/mock-model.mjs [port=8791]
// Then: adb reverse tcp:8791 tcp:8791
// Configure the app: endpoint http://127.0.0.1:8791/v1/chat/completions,
// model qa-mock, any local QA API key.
import http from "node:http";

const PORT = Number(process.argv[2] || 8791);
let reqSeq = 0;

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
    req.on("data", (c) => { text += c; if (text.length > 262144) req.destroy(); });
    req.on("end", () => resolve(text));
    req.on("error", () => resolve(""));
  });
}

const server = http.createServer(async (req, res) => {
  const path = new URL(req.url, "http://127.0.0.1").pathname;
  console.log(`[${new Date().toISOString().slice(11, 23)}] ${req.method} ${path}`);
  if (req.method !== "POST" || !path.includes("chat/completions")) {
    return sendJson(res, 404, { error: { message: "mock-model: not found" } });
  }
  const auth = String(req.headers["authorization"] || "");
  if (!auth.startsWith("Bearer ") || auth.length < 10) {
    console.log(`[${new Date().toISOString().slice(11, 23)}] 401 missing Bearer auth`);
    return sendJson(res, 401, { error: { message: "mock-model: Bearer key required" } });
  }
  console.log(`[${new Date().toISOString().slice(11, 23)}] auth=Bearer present`);
  let body;
  try { body = JSON.parse((await readBody(req)) || "{}"); }
  catch (_) { return sendJson(res, 400, { error: { message: "invalid json body" } }); }
  if (!body.messages || !Array.isArray(body.messages)) {
    return sendJson(res, 400, { error: { message: "messages[] required" } });
  }
  const user = [...body.messages].reverse().find((m) => m && m.role === "user");
  let context = null;
  try { context = JSON.parse(user ? String(user.content || "") : ""); } catch (_) {}
  const sources = context && Array.isArray(context.sources) ? context.sources : [];
  const last = sources[sources.length - 1];
  const quote = last ? String(last.quote || "").replace(/\s+/g, " ").trim() : "";
  if (context && context.messages && context.messages.some((m) => String(m.text || "").includes("BADJSON"))) {
    return sendJson(res, 200, {
      id: "chatcmpl-qa-" + (++reqSeq), object: "chat.completion", model: body.model || "qa-mock",
      choices: [{ index: 0, message: { role: "assistant", content: "not valid json" }, finish_reason: "stop" }]
    });
  }
  const reply = quote
    ? "收到，就按「" + quote + "」来安排；有变化我会提前告诉你。"
    : "收到，我先确认一下，稍后回复你。";
  const draft = {
    reply,
    evidence: last ? [{ id: String(last.id), quote: String(last.quote) }] : [],
    risk: "QA Mock 模型输出，不是实际 DeepSeek 推理；时间与承诺需人工确认。",
    needsReview: true
  };
  sendJson(res, 200, {
    id: "chatcmpl-qa-" + (++reqSeq),
    object: "chat.completion",
    model: body.model || "qa-mock",
    choices: [{ index: 0, message: { role: "assistant", content: JSON.stringify(draft) }, finish_reason: "stop" }],
    usage: { prompt_tokens: 0, completion_tokens: 0, total_tokens: 0 }
  });
  console.log(`[${new Date().toISOString().slice(11, 23)}] answered with source=${last ? last.id : "none"}`);
});

server.listen(PORT, "127.0.0.1", () => {
  console.log(`mock model listening on 127.0.0.1:${PORT} (QA ONLY — NOT AI INFERENCE)`);
});
