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
  const body = Buffer.concat([Buffer.from(type, 'ascii'), data]);
  const crc = Buffer.alloc(4); crc.writeUInt32BE(crc32(body), 0);
  return Buffer.concat([len, body, crc]);
}
function hex(s) {
  const h = s.replace('#', '');
  return [parseInt(h.slice(0,2),16), parseInt(h.slice(2,4),16), parseInt(h.slice(4,6),16), 255];
}
function writePng64(outPath, buf) {
  const raw = Buffer.alloc(64 * (1 + 64 * 4));
  let p = 0;
  for (let y = 0; y < 64; y++) {
    raw[p++] = 0;
    for (let x = 0; x < 64; x++) {
      const i = (y * 64 + x) * 4;
      raw[p++] = buf[i]; raw[p++] = buf[i+1]; raw[p++] = buf[i+2]; raw[p++] = buf[i+3];
    }
  }
  const ihdr = Buffer.alloc(13);
  ihdr.writeUInt32BE(64, 0); ihdr.writeUInt32BE(64, 4);
  ihdr[8] = 8; ihdr[9] = 6;
  const png = Buffer.concat([
    Buffer.from([137,80,78,71,13,10,26,10]),
    chunk('IHDR', ihdr),
    chunk('IDAT', zlib.deflateSync(raw, { level: 9 })),
    chunk('IEND', Buffer.alloc(0))
  ]);
  fs.mkdirSync(path.dirname(outPath), { recursive: true });
  fs.writeFileSync(outPath, png);
}

function buildGrocer(zombie) {
  const buf = new Uint8Array(64 * 64 * 4);
  const set = (x, y, c) => {
    if (x < 0 || x >= 64 || y < 0 || y >= 64 || !c) return;
    const i = (y * 64 + x) * 4;
    buf[i] = c[0]; buf[i+1] = c[1]; buf[i+2] = c[2]; buf[i+3] = c[3];
  };
  const clear = (x, y) => { const i = (y * 64 + x) * 4; buf[i]=buf[i+1]=buf[i+2]=buf[i+3]=0; };

  // Palette: Jade-olive Cantonese grocer vest + warm cream-linen apron + dark brown hemp sash + brass/red ledger detail
  const P = zombie ? {
    // Weathered/grimy infected palette
    vHi: hex('#6A855C'), vMid: hex('#526B46'), vSh: hex('#3D5233'), vDk: hex('#293822'),
    aHi: hex('#CFC39D'), aMid: hex('#B5A782'), aSh: hex('#948663'), aDk: hex('#6E6246'),
    bHi: hex('#78553A'), bMid: hex('#593D28'), bDk: hex('#3B2617'),
    red: hex('#8F2F24'), gold: hex('#B89644'), stain: hex('#465435')
  } : {
    // Clean vibrant Cantonese shopkeeper palette (preserving mod's #638755 & #E1D0A3 identity!)
    vHi: hex('#789E68'), vMid: hex('#638755'), vSh: hex('#4B6B3F'), vDk: hex('#354F2B'),
    aHi: hex('#F2E5BE'), aMid: hex('#E1D0A3'), aSh: hex('#C4B082'), aDk: hex('#99855B'),
    bHi: hex('#8C603E'), bMid: hex('#6B462B'), bDk: hex('#472C19'),
    red: hex('#B8382A'), gold: hex('#E0B652'), stain: null
  };

  // 1. HAT LAYER HEADBAND: texOffs(32, 0), box 8x10x8 -> Right(32..39), Front(40..47), Left(48..55), Back(56..63), v=8..9 (above eyes v=11..12!)
  for (let u = 32; u <= 63; u++) {
    set(u, 8, (u % 4 === 0) ? P.aHi : P.aMid);
    set(u, 9, P.aSh);
  }
  // Front headband jade-green shop emblem center (u=43..44, v=8..9) & back knot tails (u=59..61, v=9..11)
  set(43, 8, P.vMid); set(44, 8, P.vHi);
  set(43, 9, P.vDk);  set(44, 9, P.vMid);
  set(59, 10, P.aMid); set(60, 10, P.aSh);
  set(59, 11, P.aSh);  if (!zombie) set(61, 11, P.aMid);
  if (zombie) { clear(35, 8); clear(51, 9); set(46, 9, P.stain); }

  // 2. INNER BODY COLLAR & UNDERSHIRT: texOffs(16, 20), box 8x12x6 -> Right(16..21), Front(22..29), Left(30..35), Back(36..43), v=26..37
  for (let v = 26; v <= 36; v++) {
    for (let u = 16; u <= 43; u++) {
      set(u, v, (v < 29) ? P.vMid : P.vSh);
    }
  }
  // V-neck cream undershirt visible at front neck (u=24..27, v=26..29)
  set(24, 26, P.aSh); set(25, 26, P.aHi); set(26, 26, P.aHi); set(27, 26, P.aSh);
  set(25, 27, P.aMid); set(26, 27, P.aMid);
  set(25, 28, P.aSh);  set(26, 28, P.aSh);

  // 3. OUTER JACKET / VEST & APRON: texOffs(0, 38), box 8x20x6 -> Right(0..5), Front(6..13), Left(14..19), Back(20..27), v=44..61
  // Top shoulder faces of jacket: u=6..13, v=38..43
  for (let v = 38; v <= 43; v++) {
    for (let u = 6; u <= 13; u++) {
      if (u <= 8 || u >= 11) set(u, v, P.vMid);
    }
  }
  // Upper jade-green shopkeeper vest (v=44..51 across all 4 faces u=0..27)
  for (let v = 44; v <= 51; v++) {
    for (let u = 0; u <= 27; u++) {
      const isFront = (u >= 6 && u <= 13);
      const isSide = (u <= 5 || (u >= 14 && u <= 19));
      let c = isSide ? P.vSh : P.vMid;
      if (v === 44) c = P.vHi;
      if (v === 50) c = P.vDk;
      set(u, v, c);
      // Open V-collar on front of vest (u=9..10, v=44..46)
      if (isFront && (u === 9 || u === 10) && v <= 46) clear(u, v);
    }
  }
  // Apron straps on front chest (u=7 & u=12, v=45..50)
  for (let v = 45; v <= 50; v++) {
    set(7, v, P.aMid); set(12, v, P.aMid);
  }
  // Apron bib on front chest (u=8..11, v=47..50)
  for (let v = 47; v <= 50; v++) {
    for (let u = 8; u <= 11; u++) {
      set(u, v, (v === 47) ? P.aHi : P.aMid);
    }
  }

  // Waist hemp/leather belt sash wrapping all around at v=51..52 (leaves hip cleanly framed for vanilla profession_level gem!)
  for (let u = 0; u <= 27; u++) {
    set(u, 51, P.bHi);
    set(u, 52, P.bMid);
  }
  // Brass clasp at front center waist (u=9..10, v=51..52)
  set(9, 51, P.gold); set(10, 51, P.gold);
  set(9, 52, P.bDk);  set(10, 52, P.bDk);

  // Lower skirt/hem of vest on sides & back (v=53..57, u=0..5 and u=14..27) + side slits so Villager base robe peeks below v=58!
  for (let v = 53; v <= 56; v++) {
    for (let u = 0; u <= 27; u++) {
      if (u >= 6 && u <= 13) continue;
      set(u, v, (v === 56) ? P.vDk : P.vSh);
    }
  }

  // Full Cantonese Grocer cream-linen front apron below waist (u=6..13, v=53..60) + wrap edges at u=5, u=14
  for (let v = 53; v <= 60; v++) {
    set(5, v, P.aDk); set(14, v, P.aDk);
    for (let u = 6; u <= 13; u++) {
      let c = P.aMid;
      if (u === 6) c = P.aHi;
      if (u === 13 || v === 60) c = P.aSh;
      if (v === 60 && (u === 6 || u === 13)) c = P.aDk;
      set(u, v, c);
    }
  }
  // Front apron pocket (u=8..11, v=55..58) with red-and-gold Cantonese shop tally / ledger tag sticking out at v=54!
  set(9, 54, P.red); set(10, 54, P.gold);
  for (let u = 8; u <= 11; u++) set(u, 55, P.aDk);
  for (let v = 56; v <= 58; v++) {
    set(8, v, P.aSh); set(9, v, P.aHi); set(10, v, P.aMid); set(11, v, P.aDk);
  }

  // 4. SHORT SHOULDER SLEEVE CUFFS (shared upper-arm region u=44..59, v=26..29 for both Villager & Zombie Villager!)
  for (let v = 26; v <= 29; v++) {
    for (let u = 44; u <= 59; u++) {
      set(u, v, (v === 29) ? P.aMid : (v === 26 ? P.vHi : P.vMid));
    }
  }

  // 5. ZOMBIE TATTERS, RIPS & GRIME (authentic Mojang zombie_villager distress!)
  if (zombie) {
    // Jagged torn apron bottom hem & ripped shoulder/side holes
    clear(6, 60); clear(7, 60); clear(7, 59);
    clear(11, 60); clear(12, 60);
    clear(5, 59); clear(5, 60); clear(14, 60);
    clear(2, 56); clear(17, 56); clear(22, 56); clear(23, 56); clear(23, 55);
    clear(47, 29); clear(54, 29);
    // Mossy zombie grime patches on apron & vest
    set(7, 57, P.stain); set(8, 59, P.aDk); set(12, 58, P.stain); set(11, 59, P.aDk);
    set(7, 48, P.aDk); set(11, 49, P.stain);
    set(8, 45, P.vDk); set(24, 48, P.vDk); set(25, 49, P.vDk);
  }

  return buf;
}

const repo = path.resolve(__dirname, '../../..');
const vOut = path.join(repo, 'common/src/main/resources/assets/cantonesedelight/textures/entity/villager/profession/grocer.png');
const zOut = path.join(repo, 'common/src/main/resources/assets/cantonesedelight/textures/entity/zombie_villager/profession/grocer.png');

writePng64(vOut, buildGrocer(false));
writePng64(zOut, buildGrocer(true));
console.log('Wrote 64x64 villager & zombie_villager grocer.png');
