# TubeSpot Memory & Mimari Kaydı

## Son Yapılan Geliştirme: Topluluk Playlistleri & Puan Sistemi (Gamification)
**Tarih:** 2026-10-22

### 1. Puan Sistemi (Karma & Gamification Engine)
- **Başlangıç:** Kullanıcılar hesap açtığında veya ilk kontrolde `100 Puan` hoş geldin bakiyesi alır (`users/{userId}.points`).
- **Puan Kazanımları:**
  - Topluluk playlistinden şarkı dinleme: **+5 Puan**
  - Gönderilen şarkının playlist sahibi tarafından kabul edilmesi: **+25 Puan**
- **Puan Harcamaları:**
  - Yeni bir playlisti topluluk akışında paylaşma: **-50 Puan**
  - Bir playliste kendi şarkısını önerme / başvuru gönderme: **-30 Puan**
- **İlerisi İçin Not:** Google Play Billing (IAP) ile doğrudan puan paketi satın alma entegrasyonu için Firebase Transactions tabanlı `PointsManager.java` mimarisi hazırlandı.

---

### 2. Firestore Koleksiyonları
- `users/{userId}`: `points: Int` alanı eklendi.
- `shared_playlists/{playlistId}`:
  - `title`, `description`, `spotifyUrl`, `coverImageUrl`, `creatorId`, `creatorName`, `creatorPhotoUrl`, `genre`, `playCount`, `submissionCount`, `createdAt`.
- `song_submissions/{submissionId}`:
  - `playlistId`, `playlistTitle`, `playlistOwnerId`, `applicantId`, `applicantName`, `applicantPhotoUrl`, `songTitle`, `artistName`, `songSpotifyUrl`, `note`, `status` (`PENDING`, `ACCEPTED`, `REJECTED`), `createdAt`.

---

### 3. Arayüz ve Ekranlar
- **Ekran:** `CommunityPlaylistsFragment.java` & `fragment_community_playlists.xml`.
- **Erişim:** Feed (Keşfet) ekranı üst başlığındaki **"Playlistler 🎵"** butonu üzerinden.
- **Sekmeler (Tabs):**
  - **Keşfet:** Toplulukta paylaşılan playlist kartları, dinleme (+5 Puan) ve şarkı gönderme (-30 Puan) aksiyonları.
  - **Gelen Başvurular:** Küratörlerin kendi listelerine gelen parçaları dinleyip "Kabul Et (+25 Puan ödül)" veya "Reddet" aksiyonları.
- **Diyaloglar:**
  - `dialog_share_playlist.xml` (-50 Puan kontrolü ve paylaşım)
  - `dialog_submit_song.xml` (-30 Puan kontrolü ve başvuru iletimi)

---

### 4. CI/CD & Build Bilgisi
- Yerel ortamda derleme alınmıyor; tüm derleme ve paketleme işlemleri **GitHub Actions** (`.github/workflows/android-release.yml`) üzerinde otomatik olarak koşturuluyor.
