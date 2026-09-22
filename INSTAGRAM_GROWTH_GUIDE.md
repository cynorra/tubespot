# TubeSpot Instagram Büyüme & ASO/SEO/GEO Rehberi (Proje Hafızası)

Bu doküman, TubeSpot'un Instagram hesabı için bio, anahtar kelime (keyword) stratejisi, Reels içerik planı ve hashtag sistemini kayıt altına alır. [`GOOGLE_PLAY_TRANSLATIONS_GUIDE.md`](GOOGLE_PLAY_TRANSLATIONS_GUIDE.md)'daki Play Store ASO terimleriyle bilinçli olarak aynı kelime havuzunu kullanır — iki platformda da aynı arama sorgularına yakalanmak için marka dili tutarlı tutulmuştur.

> **Pazar kararı (güncel):** Hesap Türkçe/İstanbul yerine **İngilizce/New York City** odağına çevrildi. Gerekçe: (1) AdMob eCPM ABD'de Türkiye'nin ~5-10 katı — gelir modeli sadece reklam olduğu için bu doğrudan etkili; (2) koddaki `TicketmasterApiService`/`SeatGeekApiService` (`ConcertViewModel.java:76-77`) — SeatGeek neredeyse tamamen ABD/Kanada odaklı, yani Concert Discovery özelliği ABD kullanıcısına çok daha zengin veri sunuyor; (3) NYC yüksek nüfus yoğunluğu + güçlü konser sahnesi, eşleşme özelliğinin ihtiyaç duyduğu kritik kütleye "ABD geneli"ne göre çok daha hızlı ulaştırır. Bio/caption/hashtag içeriği aşağıda buna göre İngilizce yazılmıştır; dokümanın kendi açıklama metni proje hafızası olarak Türkçe kalmıştır.

---

## 1. Hesap kurulumu (ASO'nun en ağırlıklı iki alanı)

Instagram'ın iki alanının da sert karakter sınırı var — aşağıdaki değerler bu sınırlara göre sayılıp doğrulanmıştır:

| Alan | Sınır | Değer | Karakter | Neden |
| :--- | :--- | :--- | :--- | :--- |
| **Kullanıcı adı** | — | `@tubespotapp` | — | Play Store paket adıyla (`com.cynorra.tubespot`) marka tutarlılığı |
| **Name alanı (en çok taranan alan)** | 30 karakter | `TubeSpot \| Spotify Match` | 24/30 | Instagram arama algoritması bio'dan çok Name alanını tarıyor — birincil anahtar kelime burada geçmeli |
| **Kategori** | — | Social Media / Music | — | Explore/keşfet dağıtımını doğru kitleye yönlendirir |
| **Website** | ayrı alan, bio'ya dahil değil | Play Store linki | — | Bio metnine link sığdırmaya gerek yok, ayrı alanda |

## 2. Bio (150 karakter sınırı — doğrulanmış final versiyon)

```
🎵 Meet your Music Twin through Spotify
📸 Match by taste, chat, go together
🎤 Concert radar built in
📍 NYC · free download ↓
```

**123/150 karakter.** Birincil kelime ("Music Twin") ilk satırda, 3 ana özellik (eşleşme/sohbet, konser radarı) tek satırlık özetlerle geçiyor, GEO+CTA son satırda. Link Website alanına gidiyor, bio metnine ayrıca eklenmiyor (karakterden tasarruf).

**GEO notu:** İlk 1-2 ay tek metroya (New York City) odaklanmak, eşleşme özelliğinin ihtiyaç duyduğu kritik kullanıcı yoğunluğunu "ABD geneli"ne göre çok daha hızlı oluşturur. Bio'daki `📍 NYC` hem GEO-SEO sinyali verir hem sosyal kanıt yaratır ("burada gerçek insanlar var" hissi). Yoğunluk oluşunca şehir vurgusu kaldırılıp Boston, Chicago gibi ikinci metrolara genişletilir.

---

## 3. Anahtar Kelime Analizi

### 3.1 Birincil kelimeler (yüksek niyet — Name/bio/ilk caption cümlesinde geçmeli)

Play Store ASO'suyla birebir aynı kaynaktan, İngilizce (`en-US`) sütunu (bkz. `GOOGLE_PLAY_TRANSLATIONS_GUIDE.md` §3):

- Music Match
- Music Twin
- Real-Time Listening Match
- Concert Radar & Gig Buddies
- Musician Collab
- Spotify Match

### 3.2 İkincil kelimeler (geniş hacim, keşfet/arama trafiği)

- spotify, spotify stats, spotify wrapped
- music app, meet new people
- concerts, live music, gigs

### 3.3 Uzun kuyruk / davranışsal (düşük rekabet, yüksek dönüşüm)

Arama hacmi düşük ama yazan kişi zaten niyetli — Reels caption'larında ve hashtag'lerde en çok değeri bunlar üretir:

- "someone listening to the same song as me"
- "find friends based on music taste"
- "who's going to this concert"
- "my spotify top artists reveal"
- "music twin test"

### 3.4 GEO kelimeleri (NYC odağı sürdükçe)

- nyc music, nyc concerts, new york live music, nyc gig buddies

### Doğal kullanım kuralı

Kelimeleri art arda sıralamak (keyword stuffing) yerine cümlenin içine göm. Örnek:

> ❌ "Music match, spotify match, music twin app" (yığma)
> ✅ "Who's your top artist on Spotify this month? TubeSpot finds someone listening to the exact same song as you — meet your Music Twin 🎧" (doğal, birincil kelime cümle içinde)

---

## 4. Reels İçerik Sütunları

Uygulamanın kendi viral mekanizması var — **"Share Your Story" (Spotify Wrapped tarzı kart)** — ayrı prodüksiyona gerek kalmadan bunu içerik motoru olarak kullan:

1. **"Music Twin found" anları** — gerçek eşleşme anını göster ("94% match, we're listening to the same song right now"). Compatibility-reveal formatı zaten viral kalıp.
2. **UGC repost** — kullanıcıların ürettiği story kartlarını kaynak göstererek paylaş, sıfır prodüksiyon maliyeti.
3. **"POV: Spotify just exposed you"** — top artists/genre'lerin mizahi yorumu, relatable format.
4. **Concert check-in'leri** — "who's going to this show" özelliğini göster, FOMO yarat.
5. **Gerçek kullanıcı onayıyla eşleşme hikayeleri** — sosyal kanıt.

**Format kuralı:** İlk 1 saniyede yüz/hareket, Spotify yeşiliyle marka tutarlılığı, her reel'de aynı CTA ("Link in bio to download"). Instagram artık konuşulan kelimeleri (speech-to-text) ve caption'ı arama sonuçlarında indexliyor — bu yüzden Reels'te sözlü olarak da birincil kelimelerden (ör. "music twin", "music match") en az birini geçirmek ekstra keşfet şansı yaratır.

## 5. Hashtag Katmanları

**Güncel platform kuralı (2026):** Kaynaklar arasında sayı konusunda fark var — Instagram'ın kendi önerisi 3-5 yüksek-alaka hashtag, hashtag araçları (Flick, Sprout Social) 5-15 arasını öneriyor. Tüm kaynakların ortak vurgusu aynı: **miktar değil alaka** kazanıyor. Üst sınır 5-8 — her postta 3-4 katmandan 2'şer tane, toplam 6-8 civarı.

| Katman | Amaç | Örnekler |
| :--- | :--- | :--- |
| **Marka (1-2, sabit)** | Kendi UGC etiketi oluşturma | `#tubespot` `#tubespotapp` |
| **Geniş/kategori (2-3)** | Keşfet hacmi | `#spotify` `#spotifywrapped` `#musicapp` `#concerts` |
| **Niş/davranışsal (2-3, en yüksek dönüşüm)** | Tam isabetli hedef kitle | `#musictwins` `#spotifystats` `#musicmatch` `#gigbuddies` |
| **GEO (1-2, NYC odağı sürerken)** | Yerel keşfet akışı | `#nycconcerts` `#newyorkmusic` `#nycmusicscene` |
| **Trafik/rakip havuzu (bkz. §5.1)** | Ek erişim | Aşağıdaki tabloya bak |

Genel hacimli etiketlerde (`#music`, `#spotify`) rekabet çok yüksek olduğu için içerik kaybolur — niş+geo kombinasyonu erken aşamada daha çok gerçek dönüşüm getirir.

### 5.1 Rakip/Benzer Uygulama Hashtag Taraması

Web araştırmasıyla 4 komşu kategori tarandı (Instagram profillerini doğrudan gezmek için tarayıcı eklentisi bu oturumda bağlı değildi — bulgular hashtag veritabanları ve pazarlama analizlerinden derlendi, doğrudan profil taraması değil). Artık hedef pazar zaten İngilizce/ABD olduğu için bu etiketler "ödünç alınmış" değil, doğrudan native kitleye hitap ediyor.

**a) Genel eşleşme uygulamaları (Tinder, Bumble, Hinge) — trafik için dahil edildi**

| Grup | Etiketler | Not |
| :--- | :--- | :--- |
| **Düşük risk (marka/mekanik odaklı)** | `#tinder` `#bumble` `#hinge` `#datingapp` `#single` `#singlelife` | Bu etiketleri arayan kişi zaten "eşleşme uygulaması" arıyor — TubeSpot'un mekaniğiyle (bağlan/eşleş) örtüşüyor, caption'da müzik odaklı olduğunu netleştirmek yeterli |
| **Yüksek risk (açık romantik niyet)** | `#dating` `#onlinedating` `#datingtips` `#datinglife` `#relationships` `#relationshipgoals` `#findlove` `#swipeleft` | Doğrudan flört arayan kişiyi çeker — hacimli trafik ama dönüşüm/elde tutma düşük olabilir; yine de erişim (impression) katkısı gerçek |

**Kullanım önerisi:** Düşük-risk grubunu çekirdek hashtag setine dahil et (her reel'de kullanılabilir). Yüksek-risk grubunu belirli reels'lerde (özellikle #3 "POV" ve #1 "Music Twin" gibi eşleşme anını vurgulayan formatlarda) rotasyonla dene, performansı takip et.

**b) Müzisyen networking (Vampr — en yakın doğrudan rakip)**

Vampr'ın kendi pazarlama dokümantasyonu şunu doğruluyor: kendine özel marka hashtag'i oluşturmak + tür/tema bazlı niş etiketler + UGC'yi hashtag'le organize etmek. Bu, §5'te zaten kurduğumuz marka+niş katmanlı yapıyla birebir örtüşüyor.

**c) Spotify Wrapped ekosistemi (format olarak en yakın eşleşme)**

TubeSpot'un "Share Your Story" kart özelliği birebir Wrapped formatı olduğu için bu etiket havuzu doğrudan uygulanabilir: `#spotifywrapped #spotify #spotifyplaylist #spotifyartist #spotifymusic #spotifypremium`. Romantik çağrışımı yok, ürün formatıyla tam örtüşüyor — **düşük riskli, yüksek alaka.**

**d) Arkadaşlık/sosyal keşif uygulamaları**

`#friendship #friendshipgoals #friendsforever #instafriends #newfriends #bestfriends` — TubeSpot'un "meet new people" konumlandırmasıyla romantik çağrışım taşımadan örtüşüyor.

### 5.2 Genişletilmiş Hashtag Havuzu (rakip taramasından eklenenler)

| Katman | Yeni eklenen | Kaynak |
| :--- | :--- | :--- |
| Geniş/kategori | `#spotifyplaylist` `#spotifymusic` | Spotify Wrapped ekosistemi |
| Geniş/kategori (trafik) | `#tinder` `#bumble` `#hinge` `#datingapp` `#single` `#singlelife` | Eşleşme uygulamaları — düşük risk grubu, §5.1a |
| Niş/davranışsal | `#newfriends` `#instafriends` | Arkadaşlık uygulamaları — romantik çağrışımsız |
| GEO | `#nyc` `#newyorkcity` `#nycnightlife` | ABD/NYC pazar pivotu |
| Deneysel/rotasyon | `#dating` `#onlinedating` `#relationships` `#findlove` | Yüksek risk grubu — belirli reels'lerde test et |
| Marka | (değişmedi) | — |

---

## 6. İlk 5 Reels — Hazır Caption'lar (İngilizce / NYC odaklı)

Her biri §4'teki bir içerik sütununa karşılık gelir; her caption'da en az bir birincil kelime (§3.1) doğal cümle içinde geçer, hashtag karışımı §5'teki katmanlardan seçilmiştir.

### Reels #1 — "Music Twin found" anı

**Hook (ilk 1 sn, ekran/ses):** "We're listening to the same song right now and had no idea 🎧"

**Caption:**
> Ever wonder if someone out there is listening to the exact same song as you, right now? TubeSpot shows you. See it, message them, meet your Music Twin 🎵
> Link in bio — connect your Spotify and find your first match.

**Hashtag:** `#tubespot #tubespotapp #spotify #spotifywrapped #musictwins #musicmatch #nycmusicscene`

### Reels #2 — UGC repost (kullanıcı story kartı)

**Hook:** "Look how compatible we are 👀" (kullanıcının paylaştığı story kartı ekranda)

**Caption:**
> One of our users just found her Music Twin on TubeSpot and shared her card with us. Matching by music taste should've always been this fun.
> Tap the link in bio to make your own card.

**Hashtag:** `#tubespot #tubespotapp #spotifystats #musicapp #spotifywrapped #musictwins #gigbuddies`

### Reels #3 — "POV: Spotify just exposed you"

**Hook:** "POV: Spotify just exposed you 😅"

**Caption:**
> Top 5 artists, most-played genre... Spotify knows you a little too well. TubeSpot uses that same data to find people who share your exact taste — that's literally how music match works.
> Connect yours and see who shows up.

**Hashtag:** `#tubespot #tubespotapp #spotify #spotifywrapped #musictwins #musicapp #newyorkmusic`

### Reels #4 — Concert check-in (NYC odaklı)

**Hook:** "Who else is going to this show? 🎤"

**Caption:**
> Got tickets but going alone? TubeSpot shows you who else checked in for the same NYC show — find your concert buddy before you even get there.
> Open the concert radar, see who's going.

**Hashtag:** `#tubespot #tubespotapp #nycconcerts #gigbuddies #newyorkmusic #liveinnyc #concertbuddy`

### Reels #5 — "POV" illüstratif hikaye (testimonial DEĞİL — Veo ile üretilir)

**Hook:** "POV: you matched because you were both listening to the same song." (kurgusal/illüstratif sahne, gerçek kullanıcı anlatımı gibi SUNULMAZ)

**Caption:**
> This is what finding your Music Twin could look like. Match through the "currently playing" feature, start talking, end up at the same show.
> Your story could start here too. Link in bio.

**Hashtag:** `#tubespot #tubespotapp #musictwins #musicmatch #spotifymatch #nyc #gigbuddies`

> **Not:** #2 gerçek kullanıcı içeriği/onayı gerektirir (UGC izni) — paylaşmadan önce kullanıcıdan yazılı onay al. #5 artık kurgusal/illüstratif olarak konumlandırıldı (bkz. §7 uyarısı) — "POV" dili ve caption'daki "could look like" ifadesi bunu gerçek testimonial değil, temsili sahne olarak işaretliyor. Gerçek kullanıcı testimonial'ları oluşunca ayrı, gerçek görüntüyle yapılmalı.

## 7. Prodüksiyon Planı

**Karar:** Videolar Google Veo ile üretilecek — amaç "belli ki reklam" hissi veren ekran kaydı yerine gerçek hayattan bir an gibi görünen, organik/relatable içerik. Bu doğru bir içgüdü (UGC-tarzı reklam, klasik ekran kaydından daha çok dönüşüm getiriyor) ama tek başına yeterli değil: izleyici videoyu izleyip indirdiğinde uygulama gerçekten o duyguyu/işlevi sunmalı, yoksa anında siler (tam da §"Analitik" bölümünde çözmeye çalıştığımız retention sorunu). Bu yüzden her reel'i **Veo hook (duygusal/relatable an) + gerçek ekran kaydı (ürünün gerçekten çalıştığının kanıtı)** olarak ikiye ayırıyoruz.

⚠️ **Tek istisna/uyarı — Reel #5 (testimonial):** Bunu Veo ile üretip gerçek bir kullanıcı hikayesi gibi sunmak yanıltıcı reklam sayılır (Instagram politikası + reklam hukuku). İki seçenek: (a) gerçek kullanıcı bulunana kadar bu formatı rafa kaldır, (b) "POV" tarzı illüstratif içerik olarak yeniden çerçevele, caption'da "gerçek biri anlatıyor" izlenimi vermeden (ör. "This is what finding your Music Twin could look like" gibi açıkça kurgusal bir dil). Aşağıdaki tabloda (b) seçeneği uygulandı.

Koddan doğrulanan hazır malzemeler (ekran kaydı kısmı için sıfırdan prodüksiyona gerek yok):

- **`MatchFragment.celebrateSameSongMatch()`** + `KonfettiView` — aynı şarkı eşleşmesinde konfeti animasyonu zaten uygulamada var. Reel #1'in ham görüntüsü bu.
- **`InstagramStoryShareUtil.generateUltraPremiumStoryBitmap()` / `shareUserCardToInstagramStory()`** — kullanıcıların ürettiği "Wrapped tarzı" kartlar zaten Instagram Story formatında export ediliyor. Reel #2'nin UGC kaynağı bu.
- **`TopArtistsAdapter`** (Profile ekranı) — top artists listesi ekran kaydı, Reel #3'ün ham görüntüsü.
- **`ConcertFragment` / `ConcertAdapter`** (SeatGeek + Ticketmaster verisi) — konser listesi + check-in ekranı, Reel #4'ün ham görüntüsü.

| Reel | Veo hook (ilk 2-3 sn) | Gerçek ekran kaydı (kanıt/reveal) | Ses/Overlay |
| :--- | :--- | :--- | :--- |
| #1 Music Twin found | İki kişinin (farklı mekanlarda) aynı anda aynı şarkıyı dinlediği, kulaklıkla dalıp gittiği relatable an | Match ekranı + konfeti animasyonu (uygulama içi hazır) | "94% match" bold overlay, Spotify yeşili, trending/licensed audio |
| #2 UGC repost | *(Veo kullanılmaz — gerçek kullanıcı içeriği, sahtesi kredibiliteyi öldürür)* | Kullanıcının paylaştığı gerçek story kartı | Repost sticker, "shared by @kullanici" attribution, kullanıcı onayı şart |
| #3 POV Spotify exposes you | Telefona bakıp "vay be Spotify beni tanıyor" tepkisi veren relatable an | Profile → Top Artists ekran kaydı | Komik/"expose" formatlı trending audio, relatable text overlay |
| #4 Concert check-in | Konser kalabalığı, sahne ışıkları, telefonla check-in yapan an (gerçek NYC konser görüntüsü yoksa Veo ile atmosfer üretilebilir) | Concert listesi + check-in ekran kaydı | Mekan/sanatçı adı overlay; gerçek bir yaklaşan NYC şovuna zamanlamak reach'i artırır |
| #5 "POV" illüstratif hikaye *(testimonial değil)* | İki kişinin konserde birlikte olduğu, tanışma anını çağrıştıran kurgusal sahne | Match/chat ekranı kısa kesit | Caption'da açıkça kurgusal dil kullan (bkz. yukarıdaki uyarı) — gerçek testimonial olarak sunma |

**Ortak kural:** Her reel'de aynı outro kartı (logo + "Link in bio") son 1 saniyede sabit dursun — marka hatırlanırlığı ve algoritmanın "tamamlanma" sinyali için.

### 7.1 Veo Prompt Taslakları (hook sahneleri için — "TubeSpot" adı geçecek şekilde)

⚠️ **Kritik kural (değişmedi):** Prompt'larda Spotify logosu, TubeSpot arayüzü veya herhangi bir gerçek marka/UI **asla istenmez** — ekranı hep bulanık/boş tut. Ama **marka adının sözlü olarak geçmesi** bu riski taşımıyor; sadece bir isim, sahte görsel kimlik değil. Veo 3, karakterlere konuşma/diyalog (native audio) üretebiliyor — bu yüzden "TubeSpot" kelimesini sahnede **söyletmek**, ekrana yazı bindirmeye çalışmaktan çok daha güvenilir sonuç verir (AI video modelleri metni sık sık bozuk/hatalı render eder).

**Reel #1 — Music Twin found:**
> Vertical 9:16 video. A woman in her 20s riding the NYC subway at golden hour, eyes closed, wireless earbuds in, gently mouthing lyrics to a song. She opens her eyes, pulls out one earbud, smiles in surprise, and says softly: "Wait... TubeSpot matched us on this exact song?" — cut to a young man in a cozy NYC apartment bedroom, headphones on, reacting the same way, laughing to himself. Handheld, intimate, warm cinematic tones, shallow depth of field, candid documentary feel, natural dialogue audio, no visible phone screen or logos, 5-6 seconds.

**Reel #3 — POV Spotify exposes you:**
> Vertical 9:16 video. Close-up of a young woman sitting on a couch in a sunlit NYC apartment, looking down at a phone held out of frame (screen not visible), her expression shifts from curious to amused shock, she laughs and says out loud: "Okay TubeSpot really just called me out with this match." Natural window light, cozy homey background, handheld selfie-video aesthetic, candid and relatable, natural dialogue audio, no visible app UI, 4-5 seconds.

**Reel #4 — Concert check-in:**
> Vertical 9:16 video. POV from inside a packed concert crowd at a NYC music venue at night, purple and blue stage lights flashing over silhouetted hands raised in the air. A woman leans toward her friend, pointing at her phone (screen blurred, no UI visible), shouting over the music with a grin: "Someone from TubeSpot is literally at this show too!" Energetic handheld camera movement, moody concert atmosphere, light film grain, natural dialogue audio, 5 seconds.

**Reel #5 — POV illüstratif hikaye:**
> Vertical 9:16 video. Two young adults, casually dressed, walking side by side out of a concert venue at night in NYC, blurred string lights and venue signage in the background, laughing together. One turns to the other and says: "I still can't believe TubeSpot actually matched us on this." Warm night-street cinematic lighting, slight slow motion, lifestyle-documentary aesthetic, natural dialogue audio, no visible phone screen or logos, 5 seconds.

**İterasyon notu:** Veo çıktısı ilk denemede nadiren mükemmel olur:
- "handheld", "candid", "natural dialogue audio", "no visible screen/UI" gibi kısıtlayıcı ifadeleri koru — aksi halde model sahte arayüz/logo üretmeye çalışabilir.
- Diyalog satırındaki "TubeSpot" kelimesi bazen net telaffuz edilmeyebilir; net çıkmazsa aynı satırı 2-3 kez farklı üretimle dene, en net çıkanı seç.
- Model marka adını hiç söyletmezse (bazı sürümlerde diyalog kısıtlı olabilir) yedek plan: sahneyi sessiz sahne olarak üret, "TubeSpot" adını post-prodüksiyonda küçük bir alt yazı/text card olarak ekle (ör. son karede "on TubeSpot" beyaz yazı) — bu, sahte UI/logo üretmekten farklı ve risksiz.

## 8. Yayın Takvimi

**Hafta 1-2 (lansman, UGC henüz yok):** Sadece #1 ve #3'ü kullan — ikisi de uygulama içi hazır malzemeyle, gerçek kullanıcı beklemeden çekilebilir. Haftada 3 reel (Pzt/Çrş/Cuma) hesabı ısındırmaya yeter, günde 1'den fazla postlamak erken hesapta zayıf sinyal biriktirir.

**Hafta 3+ (ilk gerçek kullanıcılar oluşunca):** #2 ve #5'i devreye sok, dörtlü rotasyona geç: `#1 → #3 → #2 → #4` gibi karışık sırayla haftada 4 reele çık. #4'ü mümkünse gerçek bir NYC konserinden birkaç gün önce paylaş — o etkinliğin kendi hashtag/arama trafiğine binersin.

**Saat:** Hedef NYC/EST saat dilimi — öğle arası (12:00-13:00) veya akşam (19:00-21:00) yayın, hedef kitle (genç yetişkin, konsere giden, müzik dinleyen) bu saatlerde en aktif.

**Story Highlights (bio altına, tek seferlik kurulum):** "How it works", "Music Twins", "Concerts", "FAQ" — her reel yayınlandıktan sonra ilgili highlight'a eklenerek profile gelen yeni takipçi için kalıcı bir vitrin oluşur.
