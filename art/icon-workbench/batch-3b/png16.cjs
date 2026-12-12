'use strict';
const fs = require('fs');
const path = require('path');
const zlib = require('zlib');

const CRC_TABLE = new Uint32Array(256);
for (let n = 0; n < 256; n++) {
  let c = n;
  for (let k = 0; k < 8; k++) c = (c & 1) ? (0xedb88320 ^ (c >>> 1)) : (c >>> 1);
  CRC_TABLE[n] = c >>> 0;
}
function crc32(buf) {
  let c = 0xffffffff;
  for (let i = 0; i < buf.length; i++) c = CRC_TABLE[(c ^ buf[i]) & 0xff] ^ (c >>> 8);
  return (c ^ 0xffffffff) >>> 0;
}
function chunk(type, data) {
  const len = Buffer.alloc(4); len.writeUInt32BE(data.length, 0);
  const t = Buffer.from(type, 'ascii');
  const body = Buffer.concat([t, data]);
  const crc = Buffer.alloc(4); crc.writeUInt32BE(crc32(body), 0);
  return Buffer.concat([len, body, crc]);
}
function hexToRgba(hex) {
  if (!hex || hex === '.' || hex === ' ') return [0, 0, 0, 0];
  const s = hex.replace('#', '');
  if (s.length === 6) return [parseInt(s.slice(0,2),16), parseInt(s.slice(2,4),16), parseInt(s.slice(4,6),16), 255];
  if (s.length === 8) return [parseInt(s.slice(0,2),16), parseInt(s.slice(2,4),16), parseInt(s.slice(4,6),16), parseInt(s.slice(6,8),16)];
  throw new Error('Bad hex: ' + hex);
}
function writePng16(outPath, pixels) {
  if (pixels.length !== 256) throw new Error(`Expected 256 pixels for ${outPath}, got ${pixels.length}`);
  const raw = Buffer.alloc(16 * (1 + 16 * 4));
  let p = 0;
  for (let y = 0; y < 16; y++) {
    raw[p++] = 0; // filter None
    for (let x = 0; x < 16; x++) {
      const c = pixels[y * 16 + x];
      raw[p++] = c[0]; raw[p++] = c[1]; raw[p++] = c[2]; raw[p++] = c[3];
    }
  }
  const ihdr = Buffer.alloc(13);
  ihdr.writeUInt32BE(16, 0); ihdr.writeUInt32BE(16, 4);
  ihdr[8] = 8; ihdr[9] = 6; ihdr[10] = 0; ihdr[11] = 0; ihdr[12] = 0;
  const png = Buffer.concat([
    Buffer.from([137,80,78,71,13,10,26,10]),
    chunk('IHDR', ihdr),
    chunk('IDAT', zlib.deflateSync(raw, { level: 9 })),
    chunk('IEND', Buffer.alloc(0))
  ]);
  fs.mkdirSync(path.dirname(outPath), { recursive: true });
  fs.writeFileSync(outPath, png);
}
function renderGrid(outPath, palette, rows) {
  if (rows.length !== 16) throw new Error(`${outPath}: expected 16 rows, got ${rows.length}`);
  const pixels = [];
  for (let y = 0; y < 16; y++) {
    const r = rows[y];
    if (r.length !== 16) throw new Error(`${outPath} row ${y} length=${r.length}: "${r}"`);
    for (let x = 0; x < 16; x++) {
      const ch = r[x];
      if (ch === '.' || ch === ' ') pixels.push([0,0,0,0]);
      else {
        if (!palette[ch]) throw new Error(`${outPath}: missing palette key '${ch}' at (${x},${y})`);
        pixels.push(hexToRgba(palette[ch]));
      }
    }
  }
  writePng16(outPath, pixels);
}

module.exports = { writePng16, renderGrid, hexToRgba };
