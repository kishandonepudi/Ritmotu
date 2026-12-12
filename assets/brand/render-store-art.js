// Renders Ritmotu's Google Play store art in the Freetia sub-brand (docs/03-BRAND-GUIDELINES.md §10).
// Adapted from the Freetia kit renderer (FreetiaTV/store/assets/render.js): tile, gradient, glyph path,
// ambient background and tokens are unchanged; the wordmark reads "Ritmotu"; TV-only outputs are dropped.
//
// Usage: node render-store-art.js <depsDir> [outDir]
//   depsDir: a temp folder where `npm init -y && npm install @resvg/resvg-js @expo-google-fonts/roboto` was run.
//            Dependencies are NOT committed to this repo.
//   outDir:  defaults to this script's folder (assets/brand).
// Outputs: ritmotu-play-icon-512.png (32-bit RGBA, full bleed, no mask)
//          ritmotu-feature-graphic-1024x500.png (24-bit RGB, no alpha)
const fs = require('fs');
const path = require('path');

const deps = process.argv[2];
if (!deps) { console.error('Usage: node render-store-art.js <depsDir> [outDir]'); process.exit(1); }
const out = process.argv[3] || __dirname;
const { Resvg } = require(path.join(deps, 'node_modules/@resvg/resvg-js'));
fs.mkdirSync(out, { recursive: true });
const FONTS = ['700Bold/Roboto_700Bold.ttf', '400Regular/Roboto_400Regular.ttf']
  .map((f) => path.join(deps, 'node_modules/@expo-google-fonts/roboto', f));

const BLUE = '#4C8DFF', VIOLET = '#8B5CF6', INK = '#0B0E14', MUTED = '#9AA3B2';
const GUIDE_F = 'M40,31 A5,5 0 0 1 45,36 V72 A5,5 0 0 1 35,72 V36 A5,5 0 0 1 40,31 Z M54,31 H57 A5,5 0 0 1 57,41 H54 A5,5 0 0 1 54,31 Z M68,31 A4,5 0 0 1 68,41 A4,5 0 0 1 68,31 Z M54,47 H55 A5,5 0 0 1 55,57 H54 A5,5 0 0 1 54,47 Z M68,47 A5,5 0 0 1 68,57 A5,5 0 0 1 68,47 Z';
const SQUIRCLE = 'M28,0 H80 A28,28 0 0 1 108,28 V80 A28,28 0 0 1 80,108 H28 A28,28 0 0 1 0,80 V28 A28,28 0 0 1 28,0 Z';

const glyph = `<path fill="#FFFFFF" d="${GUIDE_F}"/>`;
// ic_brand_mark: squircle tile, glyph scaled 1.35 about (54,54).
const tile = (id) => `<path fill="url(#${id})" d="${SQUIRCLE}"/>
  <g transform="translate(54 54) scale(1.35) translate(-54 -54)">${glyph}</g>`;
const diag = (id, x2, y2) => `<linearGradient id="${id}" gradientUnits="userSpaceOnUse" x1="0" y1="0" x2="${x2}" y2="${y2}">
  <stop offset="0" stop-color="${BLUE}"/><stop offset="1" stop-color="${VIOLET}"/></linearGradient>`;
// Wordmark: Roboto Bold, letter-spacing -0.5% of the font size.
const wordmark = (x, y, size, anchor = 'start') =>
  `<text x="${x}" y="${y}" font-family="Roboto" font-weight="700" font-size="${size}" letter-spacing="${-0.005 * size}" fill="#FFFFFF" text-anchor="${anchor}" dominant-baseline="central">Ritmotu</text>`;
const ambient = (w, h) => `<rect width="${w}" height="${h}" fill="${INK}"/>
  <radialGradient id="glowV" cx="${0.22 * w}" cy="${0.35 * h}" r="${0.6 * w}" gradientUnits="userSpaceOnUse">
    <stop offset="0" stop-color="${VIOLET}" stop-opacity="0.22"/><stop offset="1" stop-color="${VIOLET}" stop-opacity="0"/></radialGradient>
  <radialGradient id="glowB" cx="${0.85 * w}" cy="${0.9 * h}" r="${0.6 * w}" gradientUnits="userSpaceOnUse">
    <stop offset="0" stop-color="${BLUE}" stop-opacity="0.16"/><stop offset="1" stop-color="${BLUE}" stop-opacity="0"/></radialGradient>
  <rect width="${w}" height="${h}" fill="url(#glowV)"/><rect width="${w}" height="${h}" fill="url(#glowB)"/>`;

// Play's feature graphic must be 24-bit PNG with no alpha channel,
// but resvg always writes RGBA, so opaque assets are re-encoded as colour type 2 (RGB).
const CRC = new Int32Array(256).map((_, n) => { let c = n; for (let k = 0; k < 8; k++) c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1; return c; });
const crc32 = (buf) => { let c = -1; for (const b of buf) c = CRC[(c ^ b) & 255] ^ (c >>> 8); return (c ^ -1) >>> 0; };
function chunk(type, data) {
  const len = Buffer.alloc(4); len.writeUInt32BE(data.length);
  const td = Buffer.concat([Buffer.from(type, 'ascii'), data]);
  const crc = Buffer.alloc(4); crc.writeUInt32BE(crc32(td));
  return Buffer.concat([len, td, crc]);
}
function rgbPng(rgba, w, h) {
  const raw = Buffer.alloc((w * 3 + 1) * h);
  for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) {
    const s = (y * w + x) * 4, d = y * (w * 3 + 1) + 1 + x * 3;
    raw[d] = rgba[s]; raw[d + 1] = rgba[s + 1]; raw[d + 2] = rgba[s + 2];
  }
  const ihdr = Buffer.alloc(13); ihdr.writeUInt32BE(w, 0); ihdr.writeUInt32BE(h, 4); ihdr[8] = 8; ihdr[9] = 2;
  return Buffer.concat([Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]), chunk('IHDR', ihdr),
    chunk('IDAT', require('zlib').deflateSync(raw, { level: 9 })), chunk('IEND', Buffer.alloc(0))]);
}

// opts.rgba: keep resvg's 32-bit RGBA output (Play icon spec); otherwise re-encode as 24-bit RGB.
function render(file, w, h, body, opts = {}) {
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" width="${w}" height="${h}" viewBox="0 0 ${w} ${h}">${body}</svg>`;
  const img = new Resvg(svg, {
    fitTo: { mode: 'width', value: w },
    background: INK,
    font: { fontFiles: FONTS, loadSystemFonts: false, defaultFontFamily: 'Roboto' },
  }).render();
  const png = opts.rgba ? img.asPng() : rgbPng(img.pixels, img.width, img.height);
  fs.writeFileSync(file, png);
  console.log(file, w + 'x' + h, png.length, 'bytes');
}

// Play icon: adaptive-icon composition (full-bleed gradient + glyph on the 108 grid), no mask. 32-bit PNG.
const icon = (size) => `<defs>${diag('g', 108, 108)}</defs><g transform="scale(${size / 108})">
  <rect width="108" height="108" fill="url(#g)"/>${glyph}</g>`;
render(path.join(out, 'ritmotu-play-icon-512.png'), 512, 512, icon(512), { rgba: true });

// Feature graphic 1024x500: ambient background, tile and wordmark on the left, publisher line "by Freetia" below (§10).
{
  const t = 200, x = 96, y = (500 - t) / 2, gap = 0.4 * t;
  render(path.join(out, 'ritmotu-feature-graphic-1024x500.png'), 1024, 500,
    `<defs>${diag('g', 108, 108)}</defs>${ambient(1024, 500)}
     <g transform="translate(${x} ${y}) scale(${t / 108})">${tile('g')}</g>
     ${wordmark(x + t + gap, 232, 84)}
     <text x="${x + t + gap}" y="304" font-family="Roboto" font-weight="400" font-size="30" fill="${MUTED}" dominant-baseline="central">by Freetia</text>`);
}
