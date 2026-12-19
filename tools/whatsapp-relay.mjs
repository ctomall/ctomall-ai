// Emulator-only QA relay for the real embedded WhatsApp bridge.
//
// The emulator's native sockets cannot read Android's HTTP proxy. During
// v0.2 verification we redirect emulator tcp/443 + tcp/5222 to this host
// relay (adb reverse tcp:9443 tcp:9443 + iptables DNAT) and tunnel through the
// host's HTTP proxy.
//
// Unlike a normal TLS SNI relay, whatsapp-rust's MobileCompanion transport
// starts with a WhatsApp Noise prologue rather than a TLS ClientHello. So:
//   - if the first bytes are a TLS ClientHello, route by SNI (curl, WebView...)
//   - otherwise fall back to g.whatsapp.net:443 (the only raw-TCP TLS-less
//     destination we expect on this test emulator).
//
// Usage: node tools/whatsapp-relay.mjs [listenPort=9443] [proxyPort=7897]
import net from "node:net";

const listenPort = Number(process.argv[2] || 9443);
const proxyPort = Number(process.argv[3] || 7897);
const FALLBACK_HOST = "g.whatsapp.net";
const FALLBACK_PORT = 443;

function parseSni(buffer) {
  try {
    if (buffer.length < 5 || buffer[0] !== 0x16) return null;
    let offset = 5;
    if (buffer[offset] !== 0x01) return null;
    offset += 4 + 2 + 32;
    const sessionLen = buffer[offset];
    offset += 1 + sessionLen;
    if (offset + 2 > buffer.length) return null;
    const cipherLen = buffer.readUInt16BE(offset);
    offset += 2 + cipherLen;
    const compLen = buffer[offset];
    offset += 1 + compLen;
    if (offset + 2 > buffer.length) return null;
    const extLen = buffer.readUInt16BE(offset);
    offset += 2;
    const end = Math.min(buffer.length, offset + extLen);
    while (offset + 4 <= end) {
      const type = buffer.readUInt16BE(offset);
      const len = buffer.readUInt16BE(offset + 2);
      offset += 4;
      if (type === 0x0000) {
        let p = offset + 2;
        const nameType = buffer[p];
        p += 1;
        if (nameType !== 0) return null;
        const nameLen = buffer.readUInt16BE(p);
        p += 2;
        if (p + nameLen > buffer.length) return null;
        return buffer.toString("utf8", p, p + nameLen);
      }
      offset += len;
    }
    return null;
  } catch {
    return null;
  }
}

function tag() {
  return new Date().toISOString().slice(11, 23);
}

const server = net.createServer((client) => {
  client.setNoDelay(true);
  let buffered = Buffer.alloc(0);
  let routed = false;
  let timer = null;
  let upstream = null;

  const route = (host, port, reason) => {
    if (routed) return;
    routed = true;
    if (timer) clearTimeout(timer);
    console.log(`${tag()} route ${host}:${port} (${reason}, ${buffered.length} bytes)`);
    upstream = net.connect(proxyPort, "127.0.0.1");
    upstream.setNoDelay(true);
    let handshake = Buffer.alloc(0);
    let connected = false;
    upstream.on("connect", () => {
      upstream.write(
        `CONNECT ${host}:${port} HTTP/1.1\r\nHost: ${host}:${port}\r\nProxy-Connection: keep-alive\r\n\r\n`
      );
    });
    upstream.on("data", (data) => {
      if (connected) {
        client.write(data);
        return;
      }
      handshake = Buffer.concat([handshake, data]);
      const split = handshake.indexOf("\r\n\r\n");
      if (split < 0) return;
      const head = handshake.subarray(0, split).toString();
      if (!head.startsWith("HTTP/1.1 200") && !head.startsWith("HTTP/1.0 200")) {
        console.log(`${tag()} proxy denied ${host}: ${head.split("\r\n")[0]}`);
        cleanup();
        return;
      }
      connected = true;
      const rest = handshake.subarray(split + 4);
      if (rest.length) client.write(rest);
      if (buffered.length) upstream.write(buffered);
      buffered = Buffer.alloc(0);
      upstream.removeAllListeners("data");
      upstream.on("data", (d) => client.write(d));
      client.removeAllListeners("data");
      client.on("data", (d) => upstream.write(d));
    });
    upstream.on("error", (e) => {
      console.log(`${tag()} upstream error ${e.message}`);
      cleanup();
    });
    client.on("error", () => cleanup());
    client.on("close", () => cleanup());
    function cleanup() {
      client.destroy();
      if (upstream) upstream.destroy();
    }
  };

  const onData = (chunk) => {
    if (routed) return;
    buffered = Buffer.concat([buffered, chunk]);
    const host = parseSni(buffered);
    if (host) {
      route(host, 443, "tls-sni");
      return;
    }
    // Give a TLS ClientHello a fair chance to arrive in pieces, then treat
    // non-TLS traffic as WhatsApp Noise. Do not wait for 16 KB (Noise sends
    // a much smaller first flight and waits for the server).
    if (!timer) {
      timer = setTimeout(() => {
        if (!routed && buffered.length > 0) route(FALLBACK_HOST, FALLBACK_PORT, "raw-whatsapp");
      }, 350);
    }
  };
  client.on("data", onData);
  client.on("error", () => client.destroy());
});

server.listen(listenPort, "127.0.0.1", () => {
  console.log(`${tag()} whatsapp relay listening on 127.0.0.1:${listenPort} -> proxy 127.0.0.1:${proxyPort}; raw fallback ${FALLBACK_HOST}:${FALLBACK_PORT}`);
});
