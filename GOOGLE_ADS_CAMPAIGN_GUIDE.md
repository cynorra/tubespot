# TubeSpot — Google Ads App Campaign Kit

Kampanya kurulum adımları + hazır reklam metinleri. Google Ads → **Yeni kampanya → Uygulama tanıtımı → Uygulama yüklemeleri**.

---

## 0. Harcamaya başlamadan önce (kritik)

- [ ] **Spotify API kotası:** Spotify uygulaması *Development mode*'daysa yalnızca Developer Dashboard'da elle eklenen (en fazla 25) kullanıcı giriş yapabilir. Reklamdan gelen herkes Spotify bağlama adımında takılır → bütçe boşa gider. Dashboard'da uygulamanın *Extended quota* durumunu kontrol et.
- [ ] **Firebase ↔ Google Ads bağlantısı:** Firebase Console → Project settings → Integrations → Google Ads → Link.
- [ ] **Key event işaretleme:** Firebase → Analytics → Events → `spotify_connected`, `match_found`, `chat_message_sent` için "Mark as key event" (eventler en az bir kez tetiklenmiş olmalı; v1.0.5 yayında olmalı).
- [ ] **Dönüşümleri içe aktar:** Google Ads → Goals → Conversions → New → App → Google Analytics 4 (Firebase) → `first_open` + `spotify_connected` (+ `match_found`).
- [ ] **AB/AEA onayı:** DE/FR/ES hedeflenecekse Consent Mode v2 / UMP onay formu gerekli, aksi halde bu ülkelerde dönüşüm ölçümü eksik kalır.
- [ ] **Politika:** Metinlerde "flört / date / sevgili" kullanma — "Dating & companionship" kısıtlı kategorisine düşer, ek sertifika ister. "Müzik ikizi, arkadaş, konser arkadaşı" dilinde kal.

---

## 1. Kampanya yapısı

| Aşama | Optimizasyon | Teklif | Ne zaman |
|---|---|---|---|
| **Faz 1** | Yüklemeler (`first_open`) | Hedef CPI | İlk 2–3 hafta, veri toplama |
| **Faz 2** | Uygulama içi işlem: `spotify_connected` | Hedef CPA | Günde ~10+ `spotify_connected` dönüşümü birikince |
| **Faz 3** | (opsiyonel) `match_found` | Hedef CPA | Hacim yeterince büyüyünce |

- **Bütçe kuralı (Google önerisi):** Günlük bütçe ≥ 50 × hedef CPI (Faz 1), ≥ 10 × hedef CPA (Faz 2).
- İlk 7 gün (öğrenme süreci) teklif/bütçe/öğe değiştirme; değişiklik yaparsan %20'yi aşma.
- **Dil başına ayrı kampanya** aç (TR, EN, DE…), böylece metin ve bütçe ülkeye göre ayarlanır.

### Hedefleme önerisi

Konser verisi Ticketmaster + SeatGeek'ten geliyor; yalnızca bu kaynakların kapsadığı ülkelerde "konser arkadaşı" vaadi doğru. Eşleşme havuzu ülkeye göre ayrıldığı (`users.countryCode`) için **tek ülkede yoğunlaş**, bütçeyi bölme.

| Sıra | Kampanya | Ülke | Dil | Not |
|---|---|---|---|---|
| 1 | EN-UK | Birleşik Krallık (Londra, Manchester, Birmingham) | İngilizce | Ana pazar. Tahmini CPI ~$1–2.5 |
| 2 | EN-CA | Kanada | İngilizce | Ticketmaster + SeatGeek, ABD'ye geçiş adımı |
| 3 | EN-AU | Avustralya | İngilizce | Güçlü konser kültürü |
| 4 | EN-US | ABD | İngilizce | Spotify Extended quota onayı + günlük $50–100 bütçe olunca |
| test | EN-TEST | Filipinler / Hindistan | İngilizce | Yalnızca onboarding testi. Ticketmaster/SeatGeek kapsamı yok → konser metni kullanma |
| eski | TR | Türkiye | Türkçe | Durdur. Eşleşme havuzu artık ülke bazlı |

Geçiş kriteri: Spotify bağlama oranı (`spotify_connected` / `first_open`) ≥ %30 ve D1 elde tutma kabul edilebilirse sıradaki ülkeye geç. AB (DE/FR/ES) için Consent Mode v2 şartı geçerli.

> Rusya'da Google Ads 2022'den beri reklam yayınlamıyor — RU dili için kampanya açma.

---

## 2. Reklam öğeleri (App campaign limitleri)

- **Başlık:** 5 adet, her biri ≤ 30 karakter
- **Açıklama:** 5 adet, her biri ≤ 90 karakter
- **Görsel:** 20'ye kadar — 1200×628 (yatay), 1200×1200 (kare), 1200×1500 (dikey). Mevcut `feature-graphic-1024x500` oranı uymaz, yeniden boyutlandır.
- **Video:** 20'ye kadar YouTube videosu — yatay, dikey (9:16) ve kare; 10–30 sn ideal. Video eklenmezse Google otomatik video üretir (genelde zayıf) → en az 1 dikey video ekle.

### Türkçe

**Başlıklar**
1. Müzik İkizini Bul
2. Aynı Müziği Sevenlerle Tanış
3. Spotify Zevkine Göre Eşleş
4. Konsere Tek Başına Gitme
5. Zevkin Kimle Uyuşuyor?

Yedek (2 hafta sonra "Düşük" olanlarla değiştir): Ücretsiz İndir, Hemen Eşleş · Çalma Listen Seni Anlatsın

**Açıklamalar**
1. Spotify'ını bağla, en sevdiğin sanatçıları dinleyen insanlarla anında eşleş.
2. Test yok, tahmin yok. Gerçek dinleme verinle uyum yüzdeni gör, müzik ikizini bul.
3. Eşleşmelerinle sohbet et, beğendiğin şarkıyı direkt mesaja gönder.
4. Sevdiğin sanatçıların konserlerini keşfet, birlikte gidecek arkadaşını bul.
5. Müzik zevkini Wrapped tarzı kartlarla Instagram ve TikTok'ta paylaş.

Yedek: Şu an ne dinlediğini paylaş, çevrendeki müzikseverlerin ne dinlediğini gör.

### English

**Headlines**
1. Find Your Music Twin
2. Match Through Spotify
3. Same Taste. New Friends.
4. Find Your Concert Buddy
5. Your Playlist Says Hi

**Descriptions**
1. Connect Spotify and meet people who love the same artists and genres you do.
2. Real matches from real listening data, not a quiz. See your compatibility score.
3. Share what you're playing, chat with your matches and send songs right in the chat.
4. Discover concerts from your favorite artists and find someone to go with.
5. Turn your music taste into Wrapped-style story cards for Instagram and TikTok.

---

## 3. Video fikirleri (dikey 9:16, 15 sn)

1. **"Müzik ikizin nerede?"** — 0–3 sn: "Herkes aynı şarkıyı dinlemiyor…" → Spotify bağlama → %94 uyum kartı → sohbete şarkı gönderme → CTA "TubeSpot'u indir".
2. **Konser arkadaşı** — "Konsere tek başına gitme" → yakındaki konser listesi → check-in → eşleşme → CTA.
3. **Story kartı** — Wrapped tarzı kartın oluşup Instagram'a paylaşılması; ekran kaydı + müzik.

İlk 2 saniyede hook + uygulama ekranı göster; altyazı ekle (çoğu kişi sessiz izler).

---

## 4. Takip edilecek metrikler

- **CPI** ve **Spotify bağlama oranı** (`spotify_connected` / `first_open`) — bu oran %30'un altındaysa sorun reklamda değil onboarding'de.
- **Öğe raporu:** "Düşük" performanslı başlık/görselleri 2 haftada bir değiştir, "En iyi" olanları koru.
- Play Console → Kullanıcı edinme raporunda Google Ads kaynaklı yükleme → elde tutma (D1/D7).
