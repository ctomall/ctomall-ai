// Local-only live QR viewer for the embedded whatsapp-rust bridge.
// It proxies the current /api/qr.png and /api/session from the adb-forwarded
// loopback port (default 18788) so a static screenshot becoming stale does not
// stop the user from scanning. No external network listener.
//
// Usage: node tools/qr-live-server.mjs [listenPort=8790] [bridgePort=18788]
import http from "node:http";

const listenPort = Number(process.argv[2] || 8790);
const bridgePort = Number(process.argv[3] || 18788);
const bridgeHost = "127.0.0.1";

function bridgeGet(path, res, contentType) {
  const req = http.get({ host: bridgeHost, port: bridgePort, path, timeout: 4000 }, (upstream) => {
    if (upstream.statusCode !== 200) {
      res.writeHead(upstream.statusCode || 502, { "content-type": "text/plain; charset=utf-8", "cache-control": "no-store" });
      upstream.resume();
      res.end(`bridge returned HTTP ${upstream.statusCode}`);
      return;
    }
    res.writeHead(200, {
      "content-type": contentType || upstream.headers["content-type"] || "application/octet-stream",
      "cache-control": "no-store, no-cache, must-revalidate",
      "pragma": "no-cache"
    });
    upstream.pipe(res);
  });
  req.on("timeout", () => req.destroy(new Error("timeout")));
  req.on("error", (error) => {
    if (!res.headersSent) res.writeHead(502, { "content-type": "text/plain; charset=utf-8" });
    res.end(`bridge unavailable: ${error.message}`);
  });
}

const html = `<!doctype html>
<html lang="zh-CN">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>WhatsApp 配对二维码 · 实时</title>
<style>
  * { box-sizing: border-box; }
  html, body { margin: 0; min-height: 100%; background: #f4f7f4; color: #16261f; font-family: system-ui, -apple-system, "Segoe UI", "Microsoft YaHei", sans-serif; }
  main { width: min(94vw, 560px); margin: 0 auto; padding: 26px 0 32px; }
  .brand { display: flex; align-items: center; gap: 10px; color: #0b6b4f; font-weight: 800; font-size: 21px; letter-spacing: -.5px; }
  .dot { width: 10px; height: 10px; border-radius: 50%; background: #e0a13a; flex: none; }
  .dot.live { background: #1dab61; }
  h1 { margin: 18px 0 8px; font-size: 30px; line-height: 1.17; letter-spacing: -1px; }
  p { margin: 6px 0; color: #52655a; line-height: 1.65; font-size: 15px; }
  .card { margin-top: 20px; padding: 18px; background: #fdfffb; border: 1px solid #dce7df; border-radius: 26px; box-shadow: 0 14px 40px rgba(16, 48, 32, .08); }
  .qrwrap { display: flex; justify-content: center; background: #fff; border-radius: 18px; padding: 8px; }
  img { width: min(78vw, 400px); height: min(78vw, 400px); object-fit: contain; image-rendering: pixelated; display: block; background: #fff; }
  .status { margin-top: 14px; display: flex; align-items: center; justify-content: space-between; gap: 12px; font-size: 13px; color: #52655a; }
  .pill { padding: 5px 10px; border-radius: 999px; background: #fff3d6; color: #795215; font-weight: 600; }
  .pill.ok { background: #d9fdd3; color: #0b6b4f; }
  code { overflow-wrap: anywhere; font-size: 12px; color: #6d7f74; }
  ol { margin: 16px 0 0; padding-left: 21px; color: #32483d; line-height: 1.8; font-size: 15px; }
  .hint { padding: 12px 14px; background: #eef7ef; border-radius: 14px; margin-top: 16px; font-size: 13px; color: #405649; }
  .warn { margin-top: 14px; font-size: 12px; color: #738479; }
</style>
</head>
<body>
<main>
  <div class="brand"><span id="dot" class="dot"></span>WhatsApp 本机桥 · 实时二维码</div>
  <h1>等待手机扫描</h1>
  <p>打开手机上的 WhatsApp → <b>已关联的设备</b> → <b>关联设备</b>，扫描下面的二维码。</p>
  <div class="card">
    <div class="qrwrap"><img id="qr" alt="当前 WhatsApp 配对二维码" src="/qr.png?t=0"></div>
    <div class="status"><span id="state" class="pill">正在读取桥状态…</span><span id="updated">—</span></div>
  </div>
  <ol>
    <li>此页每秒重新读取当前二维码，过期会自动换成新的。</li>
    <li>请扫描<b>此刻屏幕上</b>的二维码；旧截图在轮换后会失效。</li>
    <li>扫码成功后，此页会显示「已关联」；请勿把二维码发给别人。</li>
  </ol>
  <div class="hint">这是只绑定 127.0.0.1 的本地实时查看页；二维码来自内嵌 whatsapp-rust 0.9.0 的 <code>/api/qr.png</code>，未登录前 <code>linked=false</code>。</div>
  <p class="warn">非官方、与 Meta 无关联的本地测试。请只使用专用测试 WhatsApp 账号；扫码即表示将这台设备关联到该账号。</p>
</main>
<script>
(function () {
  const img = document.getElementById('qr');
  const state = document.getElementById('state');
  const dot = document.getElementById('dot');
  const updated = document.getElementById('updated');
  let ticks = 0;
  function refreshQr() {
    const next = new Image();
    next.onload = function () { img.src = next.src; updated.textContent = '更新于 ' + new Date().toLocaleTimeString(); };
    next.onerror = function () { updated.textContent = '二维码读取失败，重试中…'; };
    next.src = '/qr.png?t=' + Date.now();
  }
  async function refreshState() {
    try {
      const r = await fetch('/session?t=' + Date.now(), { cache: 'no-store' });
      const j = await r.json();
      const s = j.session || {};
      ticks++;
      if (s.linked === true) {
        state.textContent = '已关联 · WhatsApp 已连接';
        state.className = 'pill ok';
        dot.className = 'dot live';
      } else if (s.hasQr === true) {
        state.textContent = '等待扫码 · linked=false · ' + (s.status || 'qr');
        state.className = 'pill';
        dot.className = 'dot';
      } else {
        state.textContent = '桥在线但未生成二维码 · status=' + (s.status || '');
        state.className = 'pill';
        dot.className = 'dot';
      }
    } catch (e) {
      state.textContent = '本地桥暂不可达，重试中…';
      state.className = 'pill';
      dot.className = 'dot';
    }
  }
  refreshQr();
  refreshState();
  setInterval(refreshQr, 1000);
  setInterval(refreshState, 1000);
})();
</script>
</body>
</html>`;

const server = http.createServer((req, res) => {
  const path = (req.url || "/").split("?")[0];
  if (path === "/" || path === "/index.html") {
    res.writeHead(200, {
      "content-type": "text/html; charset=utf-8",
      "cache-control": "no-store, no-cache, must-revalidate"
    });
    res.end(html);
    return;
  }
  if (path === "/qr.png") {
    bridgeGet("/api/qr.png", res, "image/png");
    return;
  }
  if (path === "/session") {
    bridgeGet("/api/session", res, "application/json; charset=utf-8");
    return;
  }
  res.writeHead(404, { "content-type": "text/plain; charset=utf-8" });
  res.end("not found");
});

server.listen(listenPort, "127.0.0.1", () => {
  console.log(`live WhatsApp QR viewer: http://127.0.0.1:${listenPort}/ -> bridge ${bridgeHost}:${bridgePort}`);
});
