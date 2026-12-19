// Brand-free, keyword-first titles (<=30 code points). Core idea: "<concerts near me> & check-in".
// English search data (Ubersuggest, US): "concerts near me" ~201k/mo, "concert app" 590, "concert buddy" 170.
// Localized phrases are natural equivalents of "concerts near me"; no local volume data was available.
// Locales without a reliable native phrase (am, my-MM, km-KH, lo-LA, zu, rm, si-LK) keep the English title.
const EN = "Concerts Near Me & Check-in";

const base = {
  "en": EN,
  "tr-TR": "Yakındaki Konserler & Check-in",
  "af": "Konserte naby & Check-in",
  "ar": "حفلات قريبة منك وتسجيل حضور",
  "az-AZ": "Yaxın konsertlər & Check-in",
  "be": "Канцэрты побач і чэкін",
  "bg": "Концерти наблизо и чекиране",
  "bn-BD": "কাছের কনসার্ট ও চেক-ইন",
  "ca": "Concerts a prop i Check-in",
  "cs-CZ": "Koncerty poblíž & Check-in",
  "da-DK": "Koncerter nær dig & Check-in",
  "de-DE": "Konzerte in der Nähe: Check-in",
  "el-GR": "Συναυλίες κοντά & Check-in",
  "es": "Conciertos cerca y Check-in",
  "et": "Kontserdid lähedal & Check-in",
  "eu-ES": "Kontzertuak gertu & Check-in",
  "fa": "کنسرت‌های نزدیک و ثبت حضور",
  "fi-FI": "Keikat lähelläsi & Check-in",
  "fil": "Concert Malapit & Check-in",
  "fr": "Concerts près de moi, check-in",
  "gl-ES": "Concertos preto e Check-in",
  "gu": "નજીકના કોન્સર્ટ અને ચેક-ઈન",
  "hi-IN": "आसपास के कॉन्सर्ट और चेक-इन",
  "hr": "Koncerti u blizini i Check-in",
  "hu-HU": "Koncertek közelben & Check-in",
  "hy-AM": "Համերգներ մոտակայքում",
  "id": "Konser Terdekat & Check-in",
  "is-IS": "Tónleikar nálægt & Innritun",
  "it-IT": "Concerti vicino a me: check-in",
  "iw-IL": "הופעות לידי וצ'ק-אין",
  "ja-JP": "近くのライブ＆チェックイン",
  "ka-GE": "კონცერტები ახლოს და ჩექინი",
  "kk": "Жақын концерттер және чек-ин",
  "kn-IN": "ಹತ್ತಿರದ ಕನ್ಸರ್ಟ್ & ಚೆಕ್-ಇನ್",
  "ko-KR": "내 주변 콘서트 & 체크인",
  "ky-KG": "Жакын концерттер жана чек-ин",
  "lt": "Koncertai šalia & Check-in",
  "lv": "Koncerti tuvumā & Check-in",
  "mk-MK": "Концерти блиску и чекирање",
  "ml-IN": "അടുത്ത കൺസേർട്ട് & ചെക്ക്-ഇൻ",
  "mn-MN": "Ойролцоох концерт & чек-ин",
  "mr-IN": "जवळचे कॉन्सर्ट आणि चेक-इन",
  "ms": "Konsert Berhampiran & Check-in",
  "ne-NP": "नजिकका कन्सर्ट र चेक-इन",
  "nl-NL": "Concerten bij jou & Check-in",
  "no-NO": "Konserter nær deg & Innsjekk",
  "pa": "ਨੇੜਲੇ ਕੰਸਰਟ ਤੇ ਚੈੱਕ-ਇਨ",
  "pl-PL": "Koncerty w pobliżu i Check-in",
  "pt-BR": "Shows perto de mim e Check-in",
  "pt-PT": "Concertos perto e Check-in",
  "ro": "Concerte lângă tine & Check-in",
  "ru-RU": "Концерты рядом и чекин",
  "sk": "Koncerty blízko & Check-in",
  "sl": "Koncerti blizu & Check-in",
  "sq": "Koncerte afër & Check-in",
  "sr": "Концерти у близини и чекин",
  "sv-SE": "Konserter nära dig & Check-in",
  "sw": "Matamasha Karibu & Check-in",
  "ta-IN": "அருகிலுள்ள கச்சேரி & செக்-இன்",
  "te-IN": "దగ్గరి కాన్సర్ట్ & చెక్-ఇన్",
  "th": "คอนเสิร์ตใกล้ฉัน เช็กอิน",
  "uk": "Концерти поруч і чекін",
  "ur": "قریبی کنسرٹ اور چیک اِن",
  "vi": "Concert gần bạn & Check-in",
  "zh-CN": "附近演唱会与打卡",
  "zh-TW": "附近演唱會與打卡"
};

// locale -> key in `base`
const alias = {
  "en-US": "en", "en-AU": "en", "en-CA": "en", "en-GB": "en", "en-IN": "en", "en-SG": "en", "en-ZA": "en",
  "am": "en", "my-MM": "en", "km-KH": "en", "lo-LA": "en", "zu": "en", "rm": "en", "si-LK": "en",
  "es-419": "es", "es-ES": "es", "es-US": "es",
  "fr-CA": "fr", "fr-FR": "fr",
  "fa-AE": "fa", "fa-AF": "fa", "fa-IR": "fa",
  "ms-MY": "ms", "zh-HK": "zh-TW"
};

export function titleFor(code) {
  const k = alias[code] || code;
  return base[k] || null;
}
