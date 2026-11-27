# TubeSpot Memory & Mimari Kaydı

## Son Büyük Güncelleme: TubeSpot v2.0.0 — Uygulama İçi Canlı Müzik, Günlük Puan Ekonomisi & Sıfır Boş Ekran
**Tarih:** 2026-11-27 | **Sürüm:** `2.0.0` (`versionCode = 10`)

### 1. Uygulama İçi 30sn Ses Motoru (Zero-Key Deezer API)
- Spotify Extended Quota kapalı (`SpotifyConfig.ENABLED = false`) olsa bile uygulama artık tamamen canlı çalışır:
  - `DeezerApi.java` & `DeezerCatalogService.java`: API key gerektirmeden `/chart/0/tracks` ve `/search/track` üzerinden 30 saniyelik MP3 önizlemeleri ve albüm kapakları çeker.
  - `AudioPreviewPlayer.java` + `MainActivity` alt `MiniPlayer`: Tüm sekmelerde çalışan kalıcı oynatıcı + oynatılan şarkıyı `users/{uid}.currentlyPlaying` alanına yazarak `Same Song Match` konfeti eşleşmesini gerçekten çalıştırır.

### 2. Puan Ekonomisi (Tamamen Ücretsiz / IAP Yok!)
- **Hoş Geldin:** `100 Puan`
- **Günlük Giriş Ödülü (`PointsManager.claimDailyReward`):** Seri arttıkça yükselen günlük ücretsiz puanlar (`15 → 20 → 25 → 30 → 40 → 50 → 75 Puan`).
- **Diğer Kazanımlar:**
  - Günün Şarkı Düellosu oylaması: **+5 Puan** (ve seçilen sanatçıyı otomatik `topArtists`'e ekleyerek müzik zevki profilini güçlendirir).
  - Topluluk playlisti keşfetme: **+5 Puan**.
  - Önerilen şarkının küratör tarafından playliste kabul edilmesi: **+25 Puan**.
- **Harcamalar:**
  - Yeni topluluk playlisti oluşturma/paylaşma: **-50 Puan** (Spotify linki artık opsiyonel — doğrudan TubeSpot içi playlist açılabilir).
  - Başkasının playlistine şarkı isteği gönderme: **-30 Puan** (Deezer aramasıyla 30sn önizleme otomatik eklenir).
- **Kabul Edilen Şarkılar:** Küratör gelen isteği uygulama içinden 30sn dinleyip **Kabul Et** dediğinde şarkı o playlistin kabul edilen parçalar listesinde herkes tarafından 1 tıkla dinlenebilir hale gelir.

### 3. Cold-Start (Boş Ekran) Koruması & Sosyal Düzeltmeler
- **Feed:** Günlük Ödül kartı + Canlı Trendler şeridi + Günün Şarkı Düellosu + Şarkı ekli post paylaşımı + Yerel ülke <3 post ise otomatik **Global fallback**.
- **Match:** Yerel ülke <3 kullanıcı ise otomatik **Global fallback** + sohbet açma butonundaki **Interstitial reklam kaldırıldı**.
- **Concerts:** Yerel ülkede Ticketmaster konseri yoksa otomatik **Global konserlere** düşer.
- **Collab:** Müzisyen kartlarındaki **Collab** butonu artık doğrudan o müzisyenle sohbet (`nav_chat`) başlatır.

### 4. CI/CD & Build Bilgisi
- Tüm release AAB/APK derlemeleri **GitHub Actions** (`.github/workflows/android-release.yml`) üzerinde otomatik çalışır.
