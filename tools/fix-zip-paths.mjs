// aapt2 on Windows may write APK asset names with backslashes
// ("assets\www\index.html"). Zip and Android AssetManager require forward
// slashes. This rewrites only the filename fields in local and central headers
// (same byte length), preserving compression, resources.arsc alignment data
// and every payload byte.
import fs from "node:fs";

const file = process.argv[2];
if (!file) {
  console.error("usage: node tools/fix-zip-paths.mjs <apk>");
  process.exit(2);
}
const buf = fs.readFileSync(file);

let eocd = -1;
for (let i = buf.length - 22; i >= Math.max(0, buf.length - 65557); i -= 1) {
  if (buf.readUInt32LE(i) === 0x06054b50) {
    eocd = i;
    break;
  }
}
if (eocd < 0) throw new Error("EOCD not found");
const total = buf.readUInt16LE(eocd + 10);
const cdSize = buf.readUInt32LE(eocd + 12);
const cdOffset = buf.readUInt32LE(eocd + 16);
if (cdOffset === 0xffffffff || total === 0xffff) {
  throw new Error("ZIP64 archives are not supported by this tiny helper");
}

let p = cdOffset;
const localOffsets = [];
let renamed = 0;
for (let i = 0; i < total; i += 1) {
  if (buf.readUInt32LE(p) !== 0x02014b50) throw new Error("bad central directory signature");
  const nameLen = buf.readUInt16LE(p + 28);
  const extraLen = buf.readUInt16LE(p + 30);
  const commentLen = buf.readUInt16LE(p + 32);
  const localOffset = buf.readUInt32LE(p + 42);
  const nameStart = p + 46;
  for (let j = 0; j < nameLen; j += 1) {
    if (buf[nameStart + j] === 0x5c) {
      buf[nameStart + j] = 0x2f;
      renamed += 1;
    }
  }
  localOffsets.push(localOffset);
  p = nameStart + nameLen + extraLen + commentLen;
}
if (p - cdOffset !== cdSize) {
  throw new Error(`central directory size mismatch: ${p - cdOffset} vs ${cdSize}`);
}

for (const off of localOffsets) {
  if (buf.readUInt32LE(off) !== 0x04034b50) throw new Error("bad local header signature");
  const nameLen = buf.readUInt16LE(off + 26);
  const nameStart = off + 30;
  for (let j = 0; j < nameLen; j += 1) {
    if (buf[nameStart + j] === 0x5c) buf[nameStart + j] = 0x2f;
  }
}
fs.writeFileSync(file, buf);
console.log(`zip paths normalized: ${renamed} backslash(es) replaced`);
