'use strict';
const fs = require('node:fs');
const path = require('node:path');
const cp = require('node:child_process');
const crypto = require('node:crypto');

const root = path.resolve(__dirname, '..');
const rate = 44100;
const encoder = process.env.CD_FFMPEG
  || path.join(root, '.tools/audio-tooling/node_modules/@ffmpeg-installer/win32-x64/ffmpeg.exe');
if (!fs.existsSync(encoder)) {
  throw Error('Set CD_FFMPEG or install @ffmpeg-installer/win32-x64@4.1.0 under .tools/audio-tooling');
}

const out = path.join(root, 'common/src/main/resources/assets/cantonesedelight/sounds');
const masters = path.join(root, '.tools/sound-authoring/masters');
fs.mkdirSync(masters, { recursive: true });

function ff(args) {
  const r = cp.spawnSync(encoder, ['-hide_banner', '-loglevel', 'error', ...args], { maxBuffer: 32 * 1024 * 1024 });
  if (r.status !== 0) throw Error(r.stderr.toString());
  return r.stdout;
}

function rng(seed) {
  let s = seed >>> 0;
  return () => {
    s = (Math.imul(s, 1664525) + 1013904223) >>> 0;
    return s / 4294967296;
  };
}

function wave(seconds, fn) {
  const b = new Float32Array(Math.ceil(seconds * rate));
  for (let i = 0; i < b.length; i++) b[i] = fn(i / rate, i);
  return b;
}

function env(t, d, a = 0.01, r = 0.04) {
  return Math.max(0, Math.min(1, t / Math.max(a, 1e-4), (d - t) / Math.max(r, 1e-4)));
}

function smoothFade(a, aSec = 0.01, rSec = 0.035) {
  const d = a.length / rate;
  return Float32Array.from(a, (v, i) => {
    const t = i / rate;
    const fIn = t < aSec ? 0.5 - 0.5 * Math.cos(Math.PI * t / aSec) : 1;
    const rem = d - t;
    const fOut = rem < rSec ? 0.5 - 0.5 * Math.cos(Math.PI * Math.max(0, rem) / rSec) : 1;
    return v * fIn * fOut;
  });
}

// Biquad digital filter (RBJ cookbook): 'lp' | 'hp' | 'bp' | 'peak'
function biquad(input, type, freq, Q = 1.0, gainDb = 0) {
  const w0 = 2 * Math.PI * Math.min(freq, rate * 0.45) / rate;
  const cos = Math.cos(w0), sin = Math.sin(w0);
  const alpha = sin / (2 * Q);
  const A = Math.pow(10, gainDb / 40);
  let b0, b1, b2, a0, a1, a2;
  if (type === 'lp') {
    b0 = (1 - cos) / 2; b1 = 1 - cos; b2 = (1 - cos) / 2;
    a0 = 1 + alpha; a1 = -2 * cos; a2 = 1 - alpha;
  } else if (type === 'hp') {
    b0 = (1 + cos) / 2; b1 = -(1 + cos); b2 = (1 + cos) / 2;
    a0 = 1 + alpha; a1 = -2 * cos; a2 = 1 - alpha;
  } else if (type === 'bp') {
    b0 = sin / 2; b1 = 0; b2 = -sin / 2;
    a0 = 1 + alpha; a1 = -2 * cos; a2 = 1 - alpha;
  } else { // peak
    b0 = 1 + alpha * A; b1 = -2 * cos; b2 = 1 - alpha * A;
    a0 = 1 + alpha / A; a1 = -2 * cos; a2 = 1 - alpha / A;
  }
  b0 /= a0; b1 /= a0; b2 /= a0; a1 /= a0; a2 /= a0;
  const outBuf = new Float32Array(input.length);
  let x1 = 0, x2 = 0, y1 = 0, y2 = 0;
  for (let i = 0; i < input.length; i++) {
    const x0 = input[i];
    const y0 = b0 * x0 + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2;
    outBuf[i] = y0;
    x2 = x1; x1 = x0; y2 = y1; y1 = y0;
  }
  return outBuf;
}

// Time-varying resonant bandpass sweep for scrapes, smoke sweeps & wing whooshes
function sweptBandpass(input, fStart, fEnd, Q = 1.6) {
  const outBuf = new Float32Array(input.length);
  let y1 = 0, y2 = 0, x1 = 0, x2 = 0;
  const n = Math.max(1, input.length - 1);
  for (let i = 0; i < input.length; i++) {
    const frac = i / n;
    const freq = fStart * Math.pow(fEnd / fStart, frac);
    const w0 = 2 * Math.PI * Math.min(freq, rate * 0.45) / rate;
    const cos = Math.cos(w0), sin = Math.sin(w0);
    const alpha = sin / (2 * Q);
    const a0 = 1 + alpha;
    const b0 = (sin / 2) / a0, b2 = (-sin / 2) / a0;
    const a1 = (-2 * cos) / a0, a2 = (1 - alpha) / a0;
    const x0 = input[i];
    const y0 = b0 * x0 + b2 * x2 - a1 * y1 - a2 * y2;
    outBuf[i] = y0;
    x2 = x1; x1 = x0; y2 = y1; y1 = y0;
  }
  return outBuf;
}

function whiteNoise(seconds, seed) {
  const r = rng(seed);
  return wave(seconds, () => r() * 2 - 1);
}

// Soft saturation + peak/RMS controlled master normalizer (prevents harsh clipping & balances loudness)
function master(a, targetPeak = 0.72, targetRms = 0.14) {
  const clean = smoothFade(a, 0.008, 0.032);
  let sum2 = 0;
  for (const x of clean) sum2 += x * x;
  const rms = Math.sqrt(sum2 / Math.max(1, clean.length));
  const preGain = rms > 1e-6 ? Math.min(targetRms / rms, 4.0) : 1;
  const shaped = Float32Array.from(clean, x => Math.tanh(x * preGain * 1.15));
  let max = 0;
  for (const x of shaped) max = Math.max(max, Math.abs(x));
  const postGain = targetPeak / Math.max(max, 1e-8);
  return Float32Array.from(shaped, x => x * postGain);
}

function mix(parts) {
  const n = Math.max(...parts.map(p => Math.round((p.at || 0) * rate) + p.audio.length));
  const b = new Float32Array(n);
  for (const p of parts) {
    const off = Math.round((p.at || 0) * rate);
    const gain = p.gain ?? 1;
    for (let i = 0; i < p.audio.length; i++) {
      const idx = off + i;
      if (idx >= 0 && idx < n) b[idx] += p.audio[i] * gain;
    }
  }
  return b;
}

function pitched(a, pitch) {
  const len = Math.max(1, Math.floor(a.length / pitch));
  const outBuf = new Float32Array(len);
  for (let i = 0; i < len; i++) {
    const t = i * pitch;
    const k = Math.floor(t);
    const f = t - k;
    outBuf[i] = (a[k] ?? 0) * (1 - f) + (a[k + 1] ?? 0) * f;
  }
  return outBuf;
}

// Smooth pitch-glided resampling (for expressive hurt yelp and dying sigh)
function pitchGlide(a, startPitch, endPitch) {
  const estLen = Math.ceil(a.length / ((startPitch + endPitch) * 0.5));
  const outBuf = new Float32Array(estLen);
  let pos = 0, written = 0;
  for (let i = 0; i < estLen && pos < a.length - 1; i++) {
    const frac = i / Math.max(1, estLen - 1);
    const p = startPitch + (endPitch - startPitch) * frac;
    const k = Math.floor(pos);
    const f = pos - k;
    outBuf[i] = a[k] * (1 - f) + (a[k + 1] ?? 0) * f;
    pos += p;
    written = i + 1;
  }
  return outBuf.slice(0, written);
}

// Physical modal resonator strike (cast iron wok, porcelain jar, wooden shelf)
function modalStrike(seconds, modes, pitchScale = 1.0) {
  return wave(seconds, t => {
    let s = 0;
    const attack = 1 - Math.exp(-t / 0.0012);
    for (const [f, decay, gain] of modes) {
      s += gain * Math.sin(2 * Math.PI * f * pitchScale * t) * Math.exp(-t / decay);
    }
    return s * attack;
  });
}

// --- 1. WOK SIZZLE (Warm Cantonese hot oil frying + organic moisture droplet pops) ---
function wokSizzle(seed) {
  const r = rng(seed);
  const d = 1.24;
  const raw = whiteNoise(d, seed);
  // Warm peanut oil bubbling bed (550 - 2200 Hz)
  const warmOil = biquad(biquad(raw, 'hp', 480, 0.75), 'lp', 2400, 0.8);
  // Airy wet steam sizzle shimmer (3200 - 6800 Hz, gentle)
  const airBed = biquad(biquad(whiteNoise(d, seed + 17), 'hp', 3100, 0.8), 'lp', 6800, 0.8);
  // Subtle cast-iron hearth rumble (170 - 340 Hz)
  const hearth = biquad(biquad(whiteNoise(d, seed + 31), 'hp', 150, 0.8), 'lp', 340, 0.8);

  const bed = wave(d, (t, i) => {
    const swell = 0.78 + 0.14 * Math.sin(2 * Math.PI * (2.3 + (seed % 3) * 0.4) * t + seed)
      + 0.08 * Math.sin(2 * Math.PI * 5.7 * t);
    const e = env(t, d, 0.055, 0.075);
    return (warmOil[i] * 0.92 + airBed[i] * 0.34 + hearth[i] * 0.22) * swell * e;
  });

  // Stochastic wet moisture droplet pops (38 short micro-pops across 1.24s)
  const pops = new Float32Array(bed.length);
  const count = 34 + (seed % 9);
  for (let k = 0; k < count; k++) {
    const startSec = 0.04 + r() * (d - 0.12);
    const startIdx = Math.floor(startSec * rate);
    const fPop = 1350 + r() * 3400;
    const dec = 0.0022 + r() * 0.0045;
    const amp = (0.14 + r() * 0.24) * (r() > 0.5 ? 1 : -1);
    const len = Math.min(Math.ceil(dec * 6 * rate), pops.length - startIdx);
    for (let j = 0; j < len; j++) {
      const u = j / rate;
      pops[startIdx + j] += amp * Math.sin(2 * Math.PI * fPop * u) * Math.exp(-u / dec);
    }
  }
  return mix([{ at: 0, audio: bed, gain: 1.0 }, { at: 0, audio: pops, gain: 0.72 }]);
}

// --- 2. WOK STIR (Zero sine bells! Pure iron-on-iron curved scrape + ultra-damped <7ms clack + hot oil toss whoosh) ---
function wokStir(seed, variant) {
  const r = rng(seed + 101);
  const pitch = 0.93 + variant * 0.065;

  // Part A: Gritty iron spatula edge scraping along seasoned cast-iron wok bottom (pure filtered noise sweep + grit)
  const scrapeLen = 0.25;
  const scrapeNoise = whiteNoise(scrapeLen, seed + 1);
  const scrapeMid = sweptBandpass(scrapeNoise, 1150 * pitch, 3400 * pitch, 2.2);
  const scrapeHi = sweptBandpass(whiteNoise(scrapeLen, seed + 5), 3200 * pitch, 5600 * pitch, 1.8);
  const scrape = wave(scrapeLen, (t, i) => {
    const grit = 0.72 + 0.28 * Math.sin(2 * Math.PI * (38 + variant * 7) * t);
    const shape = Math.pow(Math.sin(Math.PI * Math.min(1, t / scrapeLen)), 0.85);
    return (scrapeMid[i] * 0.95 + scrapeHi[i] * 0.42) * grit * shape;
  });

  // Part B: Heavy oil-damped iron clack (<7 ms dry mechanical thud/click, NO ringing bell tail!)
  function ironClack(clackSeed, scale) {
    const raw = whiteNoise(0.055, clackSeed);
    const body = biquad(biquad(raw, 'hp', 220 * scale, 0.9), 'lp', 920 * scale, 0.9);
    const click = biquad(biquad(raw, 'hp', 1700 * scale, 1.0), 'lp', 4800 * scale, 1.0);
    return wave(0.055, (t, i) => (body[i] * 0.85 * Math.exp(-t / 0.0085) + click[i] * 1.15 * Math.exp(-t / 0.0042)) * (1 - Math.exp(-t / 0.0005)));
  }

  // Part C: Fresh wok-hei wet oil sizzle flare-up & droplet spatters as food flips
  const flareLen = 0.42;
  const flareWarm = biquad(biquad(whiteNoise(flareLen, seed + 9), 'hp', 580, 0.8), 'lp', 2800, 0.85);
  const flareAir = biquad(biquad(whiteNoise(flareLen, seed + 13), 'hp', 2900, 0.85), 'lp', 6800, 0.85);
  const flare = wave(flareLen, (t, i) => (flareWarm[i] * 0.95 + flareAir[i] * 0.45) * Math.exp(-t / 0.16) * (1 - Math.exp(-t / 0.015)));
  // Micro oil sputters inside the toss
  for (let k = 0; k < 12; k++) {
    const idx = Math.floor((0.02 + r() * 0.30) * rate);
    const burst = biquad(whiteNoise(0.006, seed + 300 + k), 'bp', 2600 + r() * 3400, 2.0);
    for (let j = 0; j < burst.length && idx + j < flare.length; j++) {
      flare[idx + j] += burst[j] * 0.75 * Math.exp(-(j / rate) / 0.002);
    }
  }

  return mix([
    { at: 0.00, audio: ironClack(seed + 41, pitch), gain: 0.72 },
    { at: 0.01, audio: scrape, gain: 1.05 },
    { at: 0.13, audio: flare, gain: 0.95 },
    { at: variant === 2 ? 0.21 : 0.26, audio: ironClack(seed + 53, pitch * 1.12), gain: 0.82 }
  ]);
}

// --- 3. WOK STAGE READY (Zero sine bells! Pure organic searing oil burst & crisp crackle swell: "火候到了，下铲翻炒！") ---
function wokStageReady() {
  const r = rng(3017);
  const d = 0.56;
  // Energetic swelling sear hiss sweeping brighter as aromatics/meat finish searing
  const sear = sweptBandpass(whiteNoise(d, 3011), 950, 3600, 1.15);
  const wetBed = biquad(biquad(whiteNoise(d, 3013), 'hp', 520, 0.8), 'lp', 2400, 0.8);
  const bed = wave(d, (t, i) => {
    const swell = Math.pow(Math.sin(Math.PI * Math.min(1, t / d)), 0.7);
    return (sear[i] * 0.85 + wetBed[i] * 0.65) * swell;
  });
  // Crisp cluster of 16 lively dry-wet searing oil pops (pure noise bursts, zero musical tones!)
  const pops = new Float32Array(bed.length);
  for (let k = 0; k < 16; k++) {
    const tPop = 0.06 + (k / 16) * 0.34 + (r() - 0.5) * 0.025;
    const idx = Math.max(0, Math.floor(tPop * rate));
    const bLen = Math.floor(0.009 * rate);
    const snap = biquad(whiteNoise(0.009, 3100 + k), 'bp', 2200 + r() * 4000, 2.4);
    const amp = 0.55 + r() * 0.65;
    for (let j = 0; j < bLen && idx + j < pops.length; j++) {
      pops[idx + j] += snap[j] * amp * Math.exp(-(j / rate) / 0.0022);
    }
  }
  // Tiny subtle oil-damped pan settle click at peak (6ms)
  const tapRaw = biquad(whiteNoise(0.035, 3088), 'bp', 1450, 1.8);
  const tap = wave(0.035, (t, i) => tapRaw[i] * Math.exp(-t / 0.0055));
  return mix([
    { at: 0.00, audio: bed, gain: 0.92 },
    { at: 0.00, audio: pops, gain: 1.05 },
    { at: 0.24, audio: tap, gain: 0.45 }
  ]);
}

// --- 4. WOK DISH READY (Zero electronic synth! Authentic Cantonese plating foley: crisp wok-hei steam-up + ceramic plate clink) ---
function wokDishReady() {
  const r = rng(3091);
  // Warm appetizing sizzling steam burst as dish finishes & hits air
  const steamLen = 0.62;
  const steam = sweptBandpass(whiteNoise(steamLen, 3099), 2600, 1100, 1.0);
  const oilBed = biquad(biquad(whiteNoise(steamLen, 3097), 'hp', 620, 0.8), 'lp', 3000, 0.8);
  const sizzleOut = wave(steamLen, (t, i) => (steam[i] * 0.72 + oilBed[i] * 0.62) * env(t, steamLen, 0.025, 0.28));
  for (let k = 0; k < 10; k++) {
    const idx = Math.floor((0.03 + r() * 0.26) * rate);
    const pop = biquad(whiteNoise(0.007, 3200 + k), 'bp', 2400 + r() * 3200, 2.2);
    for (let j = 0; j < pop.length && idx + j < sizzleOut.length; j++) {
      sizzleOut[idx + j] += pop[j] * 0.65 * Math.exp(-(j / rate) / 0.002);
    }
  }
  // Authentic brief porcelain serving-plate set-down (tight 22ms ceramic transient, NOT a musical chime!)
  const plate1 = modalStrike(0.075, [[1920, 0.020, 0.34], [3280, 0.014, 0.22], [4960, 0.008, 0.10]], 1.0);
  const plate2 = modalStrike(0.085, [[2180, 0.024, 0.38], [3690, 0.016, 0.22], [5410, 0.009, 0.09]], 1.0);
  return mix([
    { at: 0.00, audio: sizzleOut, gain: 0.92 },
    { at: 0.06, audio: plate1, gain: 0.52 },
    { at: 0.17, audio: plate2, gain: 0.65 }
  ]);
}

// --- 5. WOK OVERCOOK (Unmistakably urgent dry scorching crackle + pulsing smoke hiss + hot iron ping!) ---
function wokOvercook(seed) {
  const r = rng(seed);
  const d = 1.20;
  // Tight tense smoky rush pulsing urgently at 4.5 Hz
  const smoke = biquad(biquad(whiteNoise(d, seed + 5), 'hp', 850, 1.1), 'lp', 2800, 1.1);
  const dryAir = biquad(biquad(whiteNoise(d, seed + 13), 'hp', 3800, 0.9), 'lp', 8200, 0.9);
  const bed = wave(d, (t, i) => {
    const pulse = 0.58 + 0.42 * Math.pow(0.5 + 0.5 * Math.sin(2 * Math.PI * 4.4 * t), 1.4);
    return (smoke[i] * 0.95 + dryAir[i] * 0.52) * pulse * env(t, d, 0.03, 0.05);
  });
  // Aggressive sharp dry scorching pops (55 snaps)
  const snaps = new Float32Array(bed.length);
  for (let k = 0; k < 56; k++) {
    const startIdx = Math.floor((0.02 + r() * (d - 0.06)) * rate);
    const f = 2900 + r() * 4800;
    const dec = 0.0012 + r() * 0.0025;
    const amp = (0.28 + r() * 0.40) * (r() > 0.5 ? 1 : -1);
    const len = Math.min(Math.ceil(dec * 5 * rate), snaps.length - startIdx);
    for (let j = 0; j < len; j++) {
      const u = j / rate;
      snaps[startIdx + j] += amp * Math.sin(2 * Math.PI * f * u) * Math.exp(-u / dec);
    }
  }
  // Subtle heat-stressed iron warnings
  const ping = modalStrike(0.14, [[1560, 0.035, 0.24], [2480, 0.022, 0.14]], 0.98 + (seed % 2) * 0.05);
  return mix([
    { at: 0, audio: bed, gain: 0.92 },
    { at: 0, audio: snaps, gain: 0.85 },
    { at: 0.22, audio: ping, gain: 0.34 },
    { at: 0.74, audio: ping, gain: 0.30 }
  ]);
}

// --- 6. WOK BURNT (Dramatic scorch puff + downward smoke hiss-out + dull charcoal thud) ---
function wokBurnt() {
  const puff = modalStrike(0.16, [[175, 0.042, 0.55], [320, 0.028, 0.25], [890, 0.015, 0.16]], 1.0);
  const sweepRaw = whiteNoise(0.76, 6077);
  const smokeDown = sweptBandpass(sweepRaw, 4200, 420, 1.35);
  const smokeEnv = wave(0.76, (t, i) => smokeDown[i] * Math.exp(-t / 0.28) * (1 - Math.exp(-t / 0.012)));
  const charClunk = modalStrike(0.18, [[245, 0.04, 0.42], [430, 0.024, 0.18]], 0.92);
  return mix([
    { at: 0.00, audio: puff, gain: 0.95 },
    { at: 0.02, audio: smokeEnv, gain: 1.15 },
    { at: 0.26, audio: charClunk, gain: 0.52 }
  ]);
}

// --- 7. GROCER WORK (Warm Cantonese dry-goods shop: wood shelf + ceramic jar clink + paper spice rustle) ---
function grocerWork(seed, variant) {
  const wood = modalStrike(0.14, [[168, 0.038, 0.55], [312, 0.025, 0.32], [585, 0.015, 0.14]], 0.96 + variant * 0.06);
  const jar = modalStrike(0.18, [[2380, 0.034, 0.30], [3860, 0.024, 0.20], [5420, 0.014, 0.10]], 0.97 + variant * 0.05);
  const paperRaw = whiteNoise(0.32, seed + 19);
  const paper = biquad(biquad(paperRaw, 'hp', 1350, 0.9), 'lp', 4800, 0.9);
  const paperEnv = wave(0.32, (t, i) => {
    const crinkle = 0.55 + 0.45 * Math.sin(2 * Math.PI * (14 + variant * 4) * t);
    return paper[i] * crinkle * env(t, 0.32, 0.03, 0.08);
  });

  if (variant === 1) {
    // Shelf thump -> two ceramic sauce-bottle clinks -> paper bag rustle
    return mix([
      { at: 0.03, audio: wood, gain: 0.85 },
      { at: 0.22, audio: jar, gain: 0.72 },
      { at: 0.34, audio: pitched(jar, 1.09), gain: 0.58 },
      { at: 0.46, audio: paperEnv, gain: 0.65 }
    ]);
  }
  // Variant 2: Wooden crate slide -> dry spice bag crinkle -> single jar placement
  const slideRaw = whiteNoise(0.24, seed + 41);
  const slide = sweptBandpass(slideRaw, 320, 780, 1.5);
  const slideEnv = wave(0.24, (t, i) => slide[i] * env(t, 0.24, 0.02, 0.05));
  return mix([
    { at: 0.02, audio: slideEnv, gain: 0.78 },
    { at: 0.19, audio: wood, gain: 0.76 },
    { at: 0.31, audio: paperEnv, gain: 0.72 },
    { at: 0.60, audio: pitched(jar, 1.04), gain: 0.70 }
  ]);
}

// --- 8. REAL CC0 GOOSE SOURCES + BREATHY FORMANT HISS & FEATHERED WING FLAPS ---
function readSource(name) {
  const bytes = ff([
    '-i', path.join(root, 'sounds/source', name),
    '-af', 'highpass=f=150,lowpass=f=6800,equalizer=f=3400:t=q:w=1.8:g=-2.5',
    '-ac', '1', '-ar', String(rate), '-f', 'f32le', 'pipe:1'
  ]);
  const a = Float32Array.from({ length: bytes.length / 4 }, (_, i) => bytes.readFloatLE(i * 4));
  let max = 0;
  for (const x of a) max = Math.max(max, Math.abs(x));
  let lo = 0, hi = a.length - 1;
  while (lo < hi && Math.abs(a[lo]) < max * 0.015) lo++;
  while (hi > lo && Math.abs(a[hi]) < max * 0.015) hi--;
  return smoothFade(a.slice(Math.max(0, lo - 400), Math.min(a.length, hi + 1100)), 0.012, 0.045);
}

// Sculpted vocal-tract goose breath hiss (3 avian oral formants, NOT raw white noise!)
function gooseHiss(seconds, seed) {
  const raw = whiteNoise(seconds, seed);
  const f1 = biquad(raw, 'bp', 1650, 3.2);
  const f2 = biquad(raw, 'bp', 3350, 3.5);
  const f3 = biquad(raw, 'bp', 5700, 3.0);
  return wave(seconds, (t, i) => {
    const breath = Math.pow(Math.sin(Math.PI * Math.min(1, t / seconds)), 0.75);
    return (f1[i] * 0.55 + f2[i] * 0.85 + f3[i] * 0.42) * breath;
  });
}

// Feathered wing-flap air whoosh for charging goose attack
function wingFlap(seed) {
  const raw = whiteNoise(0.22, seed);
  const whoosh = sweptBandpass(raw, 130, 420, 1.4);
  return wave(0.22, (t, i) => whoosh[i] * Math.sin(Math.PI * Math.min(1, t / 0.22)));
}

const female = readSource('chinese_goose_female_875144.mp3');
const trumpet = readSource('goose_trumpet_740197.mp3');
const honk = readSource('goose_honk_805297.mp3');

const manifest = [];
function save(name, a, peak = 0.72, rms = 0.145) {
  const finalBuf = master(a, peak, rms);
  const target = path.join(out, name + '.ogg');
  const wav = path.join(masters, name.replaceAll('/', '_') + '.wav');
  fs.mkdirSync(path.dirname(target), { recursive: true });
  const b = Buffer.alloc(44 + finalBuf.length * 2);
  b.write('RIFF'); b.writeUInt32LE(b.length - 8, 4); b.write('WAVEfmt ', 8);
  b.writeUInt32LE(16, 16); b.writeUInt16LE(1, 20); b.writeUInt16LE(1, 22);
  b.writeUInt32LE(rate, 24); b.writeUInt32LE(rate * 2, 28); b.writeUInt16LE(2, 32);
  b.writeUInt16LE(16, 34); b.write('data', 36); b.writeUInt32LE(finalBuf.length * 2, 40);
  for (let i = 0; i < finalBuf.length; i++) {
    b.writeInt16LE(Math.max(-32768, Math.min(32767, Math.round(finalBuf[i] * 32767))), 44 + i * 2);
  }
  fs.writeFileSync(wav, b);
  ff(['-y', '-i', wav, '-map_metadata', '-1', '-ac', '1', '-ar', String(rate), '-c:a', 'libvorbis', '-q:a', '5', target]);

  const decoded = ff(['-i', target, '-ac', '1', '-ar', String(rate), '-f', 'f32le', 'pipe:1']);
  let decPeak = 0, sum = 0, zc = 0, prev = 0;
  const n = decoded.length / 4;
  for (let i = 0; i < n; i++) {
    const x = decoded.readFloatLE(i * 4);
    if (!Number.isFinite(x)) throw Error('Nonfinite decoded sound ' + name);
    decPeak = Math.max(decPeak, Math.abs(x));
    sum += x * x;
    if (i > 0 && ((x >= 0) !== (prev >= 0))) zc++;
    prev = x;
  }
  if (decPeak >= 0.98 || sum === 0) throw Error('Clipped or silent sound ' + name);
  const decRms = Math.sqrt(sum / n);
  manifest.push({
    name: 'cantonesedelight:' + name,
    seconds: +(n / rate).toFixed(3),
    channels: 1,
    sampleRate: rate,
    codec: 'vorbis',
    peakDb: +(20 * Math.log10(decPeak)).toFixed(2),
    rmsDb: +(20 * Math.log10(decRms)).toFixed(2),
    crestDb: +(20 * Math.log10(decPeak / decRms)).toFixed(2),
    zcrHz: Math.round((zc / 2) / Math.max(n / rate, 1e-4)),
    bytes: fs.statSync(target).size,
    sha256: crypto.createHash('sha256').update(fs.readFileSync(target)).digest('hex')
  });
}

// Generate all 23 redesigned v2 OGGs (preserving exact 12 event IDs and 23 filenames)
for (let i = 1; i <= 3; i++) {
  save('wok/sizzle_' + i, wokSizzle(1040 + i * 17), 0.64, 0.125);
  save('wok/stir_' + i, wokStir(2090 + i * 23, i), 0.72, 0.145);
}
save('wok/stage_ready', wokStageReady(), 0.72, 0.145);
save('wok/dish_ready', wokDishReady(), 0.76, 0.155);
for (let i = 1; i <= 2; i++) {
  save('wok/overcook_' + i, wokOvercook(4030 + i * 31), 0.70, 0.145);
  save('grocer/work_' + i, grocerWork(5040 + i * 29, i), 0.68, 0.130);
}
save('wok/burnt', wokBurnt(), 0.76, 0.155);

// Goose family (10 files)
save('goose/ambient_1', pitched(female, 0.99), 0.70, 0.150);
save('goose/ambient_2', pitched(honk, 1.01), 0.70, 0.145);
save('goose/ambient_3', mix([
  { at: 0.00, audio: pitched(female, 1.04), gain: 0.85 },
  { at: 0.34, audio: pitched(female, 0.94), gain: 0.72 }
]), 0.70, 0.145);

for (let i = 1; i <= 2; i++) {
  save('goose/warning_' + i, mix([
    { at: 0.00, audio: pitched(female, 1.04 + i * 0.04), gain: 0.90 },
    { at: 0.18, audio: gooseHiss(0.56, 7010 + i * 19), gain: 0.68 }
  ]), 0.74, 0.150);

  save('goose/attack_' + i, mix([
    { at: 0.00, audio: wingFlap(7300 + i), gain: 0.72 },
    { at: 0.04, audio: pitched(trumpet, 1.04 + i * 0.035), gain: 0.95 },
    { at: 0.25, audio: wingFlap(7400 + i), gain: 0.65 },
    { at: 0.34, audio: pitched(female, 1.07 + i * 0.03), gain: 0.82 }
  ]), 0.78, 0.165);

  const hurtBase = i === 1 ? trumpet : honk;
  const hurtYelp = smoothFade(pitchGlide(hurtBase, 1.26, 1.06).slice(0, Math.floor(0.39 * rate)), 0.008, 0.065);
  save('goose/hurt_' + i, hurtYelp, 0.74, 0.155);
}

const deathSigh = biquad(smoothFade(pitchGlide(honk, 1.02, 0.62), 0.012, 0.16), 'lp', 3600, 0.75);
save('goose/death', deathSigh, 0.72, 0.140);

// Write sounds.json, CREDITS.txt and manifest
const events = {};
function event(id, files, distance = 12) {
  events[id] = {
    subtitle: 'subtitles.cantonesedelight.' + id,
    sounds: files.map(file => ({ name: 'cantonesedelight:' + file, attenuation_distance: distance }))
  };
}
const variants = (prefix, count) => Array.from({ length: count }, (_, i) => prefix + (i + 1));
event('block.wok.sizzle', variants('wok/sizzle_', 3), 8);
event('block.wok.stir', variants('wok/stir_', 3));
event('block.wok.stage_ready', ['wok/stage_ready']);
event('block.wok.dish_ready', ['wok/dish_ready']);
event('block.wok.overcook', variants('wok/overcook_', 2), 10);
event('block.wok.burnt', ['wok/burnt']);
event('entity.grocer.work', variants('grocer/work_', 2), 10);
for (const [kind, count] of [['ambient', 3], ['warning', 2], ['attack', 2], ['hurt', 2]]) {
  event('entity.goose.' + kind, variants('goose/' + kind + '_', count), 16);
}
event('entity.goose.death', ['goose/death'], 16);

fs.writeFileSync(path.join(out, '../sounds.json'), JSON.stringify(events, null, 2) + '\n');
const credits = fs.readFileSync(path.join(root, 'sounds/source/SOURCES.md'), 'utf8');
fs.writeFileSync(path.join(out, 'CREDITS.txt'), credits);
fs.mkdirSync(path.join(root, 'docs/audit/sound_particles'), { recursive: true });
fs.writeFileSync(
  path.join(root, 'docs/audit/sound_particles/audio_manifest.json'),
  JSON.stringify({ revision: 'listening-review-2-redesign', events: Object.keys(events).length, files: manifest.length, sounds: manifest }, null, 2)
);
console.log(JSON.stringify({ events: Object.keys(events).length, files: manifest.length, allMonoVorbis: true, allDecodedWithoutClipping: true }));
for (const m of manifest) {
  console.log(m.name.replace('cantonesedelight:', '').padEnd(20), `sec=${m.seconds} peak=${m.peakDb}dB rms=${m.rmsDb}dB crest=${m.crestDb}dB zcr=${m.zcrHz}Hz`);
}
