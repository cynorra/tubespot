// Builds the Google Play "import translations" CSV from content-a/b/c.
// Usage: node scripts/store-listing/generate.mjs   (writes assets/translations/google_play_exact_match_all.csv)
// Format rules (see ~/.claude/play-store-listing-csv-format.md): UTF-8 without BOM, CRLF rows,
// Title <= 30, Short <= 80, Full <= 4000 code points, en-US row required, Hebrew is iw-IL.
import fs from 'fs';
import path from 'path';
import { fileURLToPath } from 'url';
// v2.1.0 concert check-in positioning. en-US and tr-TR are in content-a.mjs; the rest in new-*.mjs.
// content-b.mjs and content-c.mjs hold the previous "Music Community" copy and are no longer used.
import { partA as oldA } from './content-a.mjs';
import { newA } from './new-a.mjs';
import { newB1 } from './new-b1.mjs';
import { newB2 } from './new-b2.mjs';
import { newC as partC } from './new-c.mjs';
import { titleFor } from './titles.mjs';

const partA = { "en-US": oldA["en-US"], "tr-TR": oldA["tr-TR"], ...newA };
const partB = { ...newB1, ...newB2 };

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..', '..');
const outCsv = path.join(root, 'assets', 'translations', 'google_play_exact_match_all.csv');

// The locale list the console asks for (89), in the order the console shows them.
const LOCALES = [
  "af", "am", "ar", "az-AZ", "be", "bg", "bn-BD", "ca", "cs-CZ", "da-DK",
  "de-DE", "el-GR", "en-AU", "en-CA", "en-GB", "en-IN", "en-SG", "en-US",
  "en-ZA", "es-419", "es-ES", "es-US", "et", "eu-ES", "fa", "fa-AE",
  "fa-AF", "fa-IR", "fi-FI", "fil", "fr-CA", "fr-FR", "gl-ES", "gu",
  "hi-IN", "hr", "hu-HU", "hy-AM", "id", "is-IS", "it-IT", "iw-IL",
  "ja-JP", "ka-GE", "kk", "km-KH", "kn-IN", "ko-KR", "ky-KG", "lo-LA",
  "lt", "lv", "mk-MK", "ml-IN", "mn-MN", "mr-IN", "ms", "ms-MY",
  "my-MM", "ne-NP", "nl-NL", "no-NO", "pa", "pl-PL", "pt-BR", "pt-PT",
  "rm", "ro", "ru-RU", "si-LK", "sk", "sl", "sq", "sr",
  "sv-SE", "sw", "ta-IN", "te-IN", "th", "tr-TR", "uk", "ur",
  "vi", "zh-CN", "zh-HK", "zh-TW", "zu"
];

const full = { ...partA, ...partB };
const len = (s) => Array.from(s).length;

function buildFull(c) {
  const sections = c.sec.map(([h, b]) => h + "\n" + b).join("\n\n");
  const feats = c.ft + "\n" + c.f.map((x) => "- " + x).join("\n");
  return [c.i, sections, feats, c.o].join("\n\n");
}

function resolve(code) {
  if (full[code]) {
    const c = full[code];
    return { t: c.t, s: c.s, f: buildFull(c) };
  }
  const extra = partC[code];
  if (!extra) throw new Error("No content for " + code);
  if (extra.fromLocale) return resolve(extra.fromLocale);
  const src = full[extra.fullFrom];
  if (!src) throw new Error("Missing fullFrom " + extra.fullFrom + " for " + code);
  return { t: extra.t, s: extra.s, f: buildFull(src) };
}

const esc = (v) => /[",\r\n]/.test(v) ? '"' + v.replace(/"/g, '""') + '"' : v;

let csv = "Language,Title,Short description,Full description\r\n";
let errors = 0;
for (const code of LOCALES) {
  const { s, f } = resolve(code);
  const t = titleFor(code);
  if (!t) throw new Error('No keyword title for ' + code);
  if (len(t) > 30 || len(s) > 80 || len(f) > 4000) {
    console.error(`LIMIT ${code}: title ${len(t)}/30, short ${len(s)}/80, full ${len(f)}/4000`);
    errors++;
  }
  csv += [code, esc(t), esc(s), esc(f)].join(",") + "\r\n";
}
if (errors) process.exit(1);

fs.writeFileSync(outCsv, Buffer.from(csv, 'utf8'));
const buf = fs.readFileSync(outCsv);
if (buf[0] === 0xEF && buf[1] === 0xBB && buf[2] === 0xBF) throw new Error("BOM found");
const unused = Object.keys({ ...full, ...partC }).filter((k) => !LOCALES.includes(k));
console.log(`OK: ${LOCALES.length} locales, ${(buf.length / 1024).toFixed(1)} KB, no BOM`);
if (unused.length) console.log("Content for locales not in the list (ignored): " + unused.join(", "));
