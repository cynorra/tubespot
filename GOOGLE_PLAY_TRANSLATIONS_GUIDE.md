# Google Play Store Çok Dilli ASO & Çeviri Sistemi Rehberi (Proje Hafızası)

Bu doküman, **TubeSpot** (`com.cynorra.tubespot`) uygulamasının Google Play Console üzerindeki **87 dildeki** mağaza listelemesi (*Title, Short Description, Full Description*) yönetimini, teknik kurallarını, ASO stratejisini ve otomatik üretim mimarisini kayıt altında tutan proje hafızasıdır.

---

## 🎯 1. Temel Kurallar ve Kesin Karakter Sınırları

Google Play Console mağaza girişinde uygulanan katı karakter sınırları:

| Alan | Sınır | Açıklama |
| :--- | :--- | :--- |
| **Başlık (Title)** | **En fazla 30 karakter** | Uygulama adı + anahtar kelime |
| **Kısa Açıklama (Short Description)** | **En fazla 80 karakter** | Dönüşüm (Conversion) odaklı ana teklif |
| **Tam Açıklama (Full Description)** | **En fazla 4000 karakter** | Özellikler, emojiler, API uyumluluk ve ASO metni |

> [!IMPORTANT]
> Karakter sınırları hesaplanırken Unicode emojiler ve özel alfabe karakterleri tam uzunluk olarak sayılır. [`scripts/generate-play-store-translations.mjs`](file:///d:/android-projeler/SpotifyCollab/tubespot/scripts/generate-play-store-translations.mjs) scripti her metin için `Array.from()` bazlı güvenlik kırpması yaparak bu sınırların asla aşılmamasını garanti eder.

---

## 🚨 2. Google Play Console İçe Aktarma (Import) Kritik Bilgileri

Google Play Console'un **"Çevirileri İçe Aktar"** özelliği aşağıdaki teknik kurallara kesin olarak bağımlıdır:

1. **UTF-8 Encoding (BOM OLMADAN):**
   - CSV dosyası kesinlikle **UTF-8 (No BOM)** olarak kaydedilmelidir.
   - Eğer dosyaya `\ufeff` (BOM) eklenirse, Google Play ilk sütun olan `Language` başlığını tanıyamaz ve *"Yüklenemedi. Tekrar deneyin."* hatası verir.
2. **Varsayılan Dil Zorunluluğu (`en-US`):**
   - Mağaza girişinin varsayılan dili olan `en-US` (İngilizce - ABD) mutlaka CSV satırları arasında yer almalıdır.
3. **Google Play'e Özel Dil Kodları (Legacy & Regional Tags):**
   - **İbranice:** `iw-IL` *(Google Play eski Java ISO kodunu kullanır, `he` çalışmaz).*
   - **Kırgızca:** `ky-KG`
   - **Marathi (Hindistan):** `mr-IN`
   - **Telugu (Hindistan):** `te-IN`
   - **Malayca (Malezya):** `ms-MY` ve Genel `ms`
   - **Farsça:** `fa` (Genel), `fa-IR` (İran), `fa-AF` (Afganistan), `fa-AE` (BAE)
   - **İspanyolca:** `es-ES` (İspanya), `es-419` (Latin Amerika), `es-US` (ABD)
   - **Portekizce:** `pt-BR` (Brezilya), `pt-PT` (Portekiz)
   - **Çince:** `zh-CN` (Basitleştirilmiş), `zh-TW` (Geleneksel), `zh-HK` (Hong Kong)
   - **İngilizce Varyantlar:** `en-US`, `en-GB`, `en-CA`, `en-AU`, `en-IN`, `en-SG`, `en-ZA`
   - **Zuluca:** `zu`
   - **İzlandaca:** `is-IS`

---

## 🌍 3. Bölgesel & Kültürel Yerelleştirme (ASO Terminolojisi - TubeSpot)

Düz yapay zeka çevirisi yerine müzik, eşleşme ve konser odaklı en popüler yerel ASO terimleri kullanılmıştır:

| Dil / Bölge | TubeSpot Başlığı (Max 30) | Kullanılan Doğal ASO Terimleri |
| :--- | :--- | :--- |
| **Türkçe (`tr-TR`)** | `TubeSpot: Müzik Eşleşme, Tanış` | *Yeni İnsanlarla Tanış, Sosyalleş, Müzik Eşleşmesi, Arkadaş Edin, Müzik Zevki Uyumu, Canlı Şarkı Eşleşmesi, Konser Arkadaşı, Müzisyen Ağı* |
| **İngilizce (`en-US`)** | `TubeSpot: Music Match & Live` | *Music Twin, Real-Time Listening Match, Concert Radar & Gig Buddies, Musician Collab, Spotify Match* |
| **İngiltere / Avustralya (`en-GB`, `en-AU`)** | `TubeSpot: Music Match & Gigs` | *Live Gigs, Music Compatibility, Gig Buddies, Bandmates* |
| **Almanca (`de-DE`)** | `TubeSpot: Musik Match & Konzer` | *Musik-Zwilling, Live-Song Matching, Konzert-Radar, Musiker-Netzwerk* |
| **İspanyolca (`es-ES`, `es-419`, `es-US`)** | `TubeSpot: Match de Música` | *Gemelo Musical, Match en Tiempo Real, Radar de Conciertos, Red de Músicos* |
| **Fransızca (`fr-FR`, `fr-CA`)** | `TubeSpot: Rencontre Musique` | *Jumeau Musical, Match en Direct, Radar de Concerts, Réseau Musiciens* |
| **İtalyanca (`it-IT`)** | `TubeSpot: Match Musicale` | *Gemello Musicale, Match in Tempo Reale, Radar Concerti, Network Musicisti* |
| **Portekizce (`pt-BR`, `pt-PT`)** | `TubeSpot: Match de Música` | *Gêmeo Musical, Match em Tempo Real, Radar de Shows, Rede de Músicos* |
| **Rusça (`ru-RU`, `kk`, `ky-KG`)** | `TubeSpot: Музыкальные Знакомс` | *Музыкальный двойник, Поиск по играющему треку, Радар концертов, Сеть музыкантов* |
| **Japonca (`ja-JP`)** | `TubeSpot: 音楽マッチング & チャット` | *音楽の双子, リアルタイム・ソングマッチ, ライブ仲間探し, バンドメンバー募集* |
| **Korece (`ko-KR`)** | `TubeSpot: 음악 취향 매칭 & 소셜` | *음악 쌍둥이 (Music Twin), 실시간 동시 듣기 매칭, 콘서트 메이트, 뮤지션 콜라보* |
| **Çince (`zh-CN`, `zh-TW`, `zh-HK`)** | `TubeSpot: 音乐交友与听歌匹配` | *音乐双胞胎, 实时同曲匹配, 演唱会搭子, 现场Livehouse, 音乐人组队* |
| **Endonezce (`id`)** | `TubeSpot: Teman Musik & Lagu` | *Kembaran Musik (Music Twin), Match Lagu Sama Real-Time, Teman Nonton Konser, Jaringan Musisi* |
| **Arapça (`ar`)** | `TubeSpot: تطابق الموسيقى والدر` | *التوأم الموسيقي, تطابق الاستماع المباشر, رادار الحفلات الحية, شبكة الموسيقيين* |
| **Hintçe (`hi-IN`, `mr-IN`, `te-IN`, `kn-IN`)** | `TubeSpot: म्यूज़िक मैच & चैट` | *म्यूज़िक ट्विन, लाइव सॉन्ग मैच, कॉन्सर्ट बडी, संगीतकार नेटवर्क* |
| **İbranice (`iw-IL`)** | `TubeSpot: התאמה מוזיקלית` | *תאום מוזיקלי שבועי, התאמת שיר בזמן אמת, רדאר הופעות, רשת מוזיקאים* |

---

## 📁 4. Desteklenen 87 Dil Listesi

Aşağıdaki 87 dil ve bölgesel varyant Google Play Console ekranında eksiksiz olarak derlenmektedir:

```text
en-US, af, de-DE, am, ar, sq, az-AZ, eu-ES, be, bn-BD,
my-MM, bg, da-DK, id, hy-AM, et, fa, fa-AE, fa-AF, fa-IR,
nl-NL, fil, fi-FI, fr-FR, fr-CA, gl-ES, gu, ka-GE, hi-IN, hr,
ja-JP, kn-IN, ca, kk, km-KH, ko-KR, ky-KG, lo-LA, pl-PL, lv,
lt, hu-HU, mk-MK, ml-IN, ms-MY, ms, mr-IN, mn-MN, ne-NP, no-NO,
pa, pt-BR, pt-PT, rm, ro, ru-RU, si-LK, sk, sl, sw,
sr, ta-IN, th, te-IN, tr-TR, uk, ur, vi, el-GR, zu,
cs-CZ, zh-CN, zh-TW, zh-HK, iw-IL, en-AU, en-GB, en-CA, en-IN, en-SG,
en-ZA, es-US, es-419, es-ES, sv-SE, it-IT, is-IS
```

---

## ⚙️ 5. Çevirileri Yeniden Derleme (Tek Komut)

Herhangi bir metin değişikliği yapıldığında veya yeni bir özellik eklendiğinde:

```bash
# Proje kök dizininde çalıştırın:
node scripts/generate-play-store-translations.mjs
```

Bu komut sıfır harici npm bağımlılığıyla çalışır ve:
1. [`assets/translations/google_play_exact_match_all.csv`](file:///d:/android-projeler/SpotifyCollab/tubespot/assets/translations/google_play_exact_match_all.csv) dosyasını saf **UTF-8 (No BOM)** formatında üretir.
2. [`assets/translations/google_play_exact_match_all.zip`](file:///d:/android-projeler/SpotifyCollab/tubespot/assets/translations/google_play_exact_match_all.zip) dosyasını her dil için `title.txt`, `short-description.txt`, `full-description.txt` içeren klasörlü yapıda oluşturur.
3. Otomatik olarak **30 / 80 / 4000** karakter sınırlarını denetler.

---

## 🚀 6. Google Play Console'a Yükleme Rehberi

1. **[Google Play Console](https://play.google.com/console)** paneline giriş yapın.
2. **TubeSpot** (`com.cynorra.tubespot`) uygulamasını seçin.
3. Sol menüden **Büyüme (Grow) > Mağaza varlığı (Store presence) > Ana mağaza girişi (Main store listing)** sayfasına gidin.
4. Sağ üstteki **Çevirileri Yönet (Manage translations) > Çevirileri İçe Aktar (Import translations)** butonuna tıklayın.
5. `d:\android-projeler\SpotifyCollab\tubespot\assets\translations\google_play_exact_match_all.csv` dosyasını seçip yükleyin.
6. 87 dilin tamamının yeşil onay aldığını kontrol edin.
7. Sayfanın en altındaki **Değişiklikleri Kaydet (Save changes)** butonuna tıklayın.
