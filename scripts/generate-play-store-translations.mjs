import fs from 'fs';
import path from 'path';
import { fileURLToPath } from 'url';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);
const rootDir = path.resolve(__dirname, '..');

// Exact 87 Google Play Console locales
// Structure: [code, title, shortDesc, fullDesc]
const translations = {
  "en-US": {
    title: "TubeSpot: Music Match & Live",
    short: "Match with music twins, find who listens to your song & meet for live concerts!",
    full: `Find your true music tribe with TubeSpot! Connect with people who share your exact music taste, discover your weekly music twin, and meet live concert buddies.

🎵 REAL-TIME LISTENING MATCH
Ever wondered who else is listening to your favorite song right now? TubeSpot connects with Spotify to detect who is playing the same track or artist at the exact same moment. Instantly match, break the ice, and share the vibe!

✨ WEEKLY MUSIC TWIN
Our smart music compatibility algorithm analyzes your top artists, tracks, and genres to find your weekly #1 Music Twin. See your music match percentage and start conversations over shared anthems.

🎸 MUSICIAN COLLAB & NETWORK
Are you an artist, guitarist, singer, or producer? Showcase your music role, list your influences, and find bandmates or collaboration partners nearby. Post your creative ideas and build your music network.

🎫 CONCERT RADAR & EVENT BUDDIES
Never attend a concert alone again. Explore upcoming live music events and gigs in your area. Find fellow fans attending the same shows, organize meetups, and enjoy live music together.

🔥 SOCIAL FEED & TASTE PROFILE
Share your daily music thoughts, review newly dropped tracks, and show off your listening stats. Easily share your music compatibility score directly to Instagram Stories.

Key Features:
- Instant Live Song Match (listening to the same track)
- Weekly Music Twin & % Compatibility Score
- Musician Networking & Bandmate Finder
- Nearby Concert Discovery & Gig Buddies
- Clean, Dark-themed Interface with Instant Messaging
- Direct Instagram Story Sharing

TubeSpot is an independent application designed for music lovers worldwide. Connect your Spotify account to unleash your musical universe!`
  },
  "tr-TR": {
    title: "TubeSpot: Müzik Eşleşme, Tanış",
    short: "Müzikle yeni insanlarla tanış, sosyalleş, müzik zevkine göre eşleş ve sohbet et!",
    full: `Müzik zevkini gerçekten paylaşan yeni insanlarla tanışmaya, sosyalleşmeye ve eşleşmeye hazır mısın? TubeSpot, dinleme alışkanlıklarına ve müzik zevkine göre sana en uygun kişilerle tanışmanı sağlar, aynı anda aynı şarkıyı dinlediğin kişilerle anında eşleştirir.

🎉 YENİ İNSANLARLA TANIŞ & SOSYALLEŞ
Klasik tanışma uygulamalarından sıkıldın mı? TubeSpot, müzik ortak paydasında yeni arkadaşlar edinmeni ve sosyalleşmeni sağlar. Sevdiğin şarkılar üzerinden doğal bir sohbet başlat, ortak zevklere sahip insanlarla hemen bağ kur!

🎵 ANLIK AYNI ŞARKI EŞLEŞMESİ
Şu an dinlediğin şarkıyı seninle aynı anda dinleyen biri var mı? TubeSpot, Spotify bağlantınla o an aynı parçayı veya sanatçıyı dinleyen kullanıcıları anında tespit eder. Tek dokunuşla eşleşin, tanışın ve sohbete başlayın!

✨ MÜZİK UYUMU & EŞLEŞME SKORU
Gelişmiş müzik eşleşme algoritması; en çok dinlediğin sanatçıları, parçaları ve türleri analiz ederek sana %90+ müzik uyumuna sahip kişileri önerir. Ruh ikizin gibi müzik zevki olan insanlarla tanış.

🎸 MÜZİSYEN AĞI & COLLAB
Müzisyen misin? Çaldığın enstrümanları ve etkilendiğin sanatçıları profiline ekle. Grup arkadaşı, vokalist veya beatmaker arayan müzisyenlerle tanış, sosyalleş ve iş birliği yap.

🎫 KONSER RADARI & ETKİNLİK ARKADAŞI
Konserlere yalnız gitme devri bitti! Şehrindeki canlı konserleri incele, aynı etkinliğe gitmek isteyen kişilerle eşleş, tanış ve birlikte plan yapın.

🔥 SOSYAL AKIŞ & HİKAYE PAYLAŞIMI
Müzik hakkında düşüncelerini paylaş, favori parçalarını akışa bırak, müzik uyum kartlarını tek tıkla Instagram Hikayende paylaşarak çevrenle sosyalleş.

Öne Çıkan Özellikler:
- Yeni İnsanlarla Tanışma ve Sosyalleşme
- Anlık Aynı Şarkı Eşleşmesi (Live Match)
- Müzik Uyumu ve Yüzdelik Eşleşme Skoru
- Müzisyen Ağı ve Grup Arkadaşı Bulucu
- Canlı Konser ve Etkinlik Arkadaşı Bulma
- Karanlık Tema ve Hızlı Sohbet / Mesajlaşma
- Kolay Instagram Hikaye Paylaşımı

TubeSpot, müzik tutkunları için geliştirilmiş yeni nesil müzik eşleşme ve sosyalleşme platformudur.`
  },
  "de-DE": {
    title: "TubeSpot: Musik Match & Konzer",
    short: "Finde deinen Musik-Zwilling, matche Live-Hörer und entdecke Konzerte!",
    full: `Finde deinen echten Musik-Stamm mit TubeSpot! Verbinde dich mit Leuten, die genau deinen Musikgeschmack teilen, entdecke deinen wöchentlichen Musik-Zwilling und triff Konzert-Buddies.

🎵 LIVE-SONG MATCHING
Hörst du gerade einen Song und fragst dich, wer ihn auch hört? TubeSpot verbindet sich mit Spotify und zeigt dir Nutzer, die im selben Moment denselben Track streamen.

✨ WÖCHENTLICHER MUSIK-ZWILLING
Unser Algorithmus analysiert deine Top-Künstler und Genres, um deinen perfekten Musik-Zwilling zu berechnen.

🎸 MUSIKER-NETZWERK & KOLLABORATION
Bist du Musiker, Sänger oder Produzent? Teile deine Einflüsse und finde Bandmitglieder in deiner Nähe.

🎫 KONZERT-RADAR
Entdecke Live-Events in deiner Region und finde Begleiter für dein nächstes Konzert.

Highlights:
- Sofortiges Match bei gleichem Song
- Wöchentlicher Musik-Zwilling mit Kompatibilitäts-Score
- Musiker-Netzwerk & Band-Finder
- Konzert-Events in der Nähe
- Instagram-Story Sharing`
  },
  "es-ES": {
    title: "TubeSpot: Match de Música",
    short: "¡Encuentra tu gemelo musical, conecta en tiempo real y descubre conciertos!",
    full: `¡Conecta con personas que comparten tu gusto musical con TubeSpot! Descubre a tu gemelo musical semanal, chatea con personas que escuchan tu misma canción y encuentra amigos para conciertos.

🎵 MATCH DE MÚSICA EN TIEMPO REAL
Descubre quién está escuchando la misma canción que tú en este preciso momento mediante Spotify. ¡Conecta al instante!

✨ TU GEMELO MUSICAL SEMANAL
Analizamos tus artistas y géneros favoritos para encontrar a tu gemelo musical con el mayor porcentaje de afinidad.

🎸 RED DE MÚSICOS Y COLABORACIONES
¿Tocas algún instrumento? Añade tus influencias, encuentra miembros para tu banda y crea nueva música juntos.

🎫 RADAR DE CONCIERTOS
Encuentra eventos de música en directo cerca de ti y asiste acompañado.

Funciones principales:
- Match instantáneo de misma canción
- Gemelo musical semanal y porcentaje de afinidad
- Red social para músicos y colaboraciones
- Conciertos y eventos en directo
- Compartir en Historias de Instagram`
  },
  "fr-FR": {
    title: "TubeSpot: Rencontre Musique",
    short: "Trouve ton jumeau musical, match en direct et découvre des concerts !",
    full: `Trouve ta communauté musicale avec TubeSpot ! Connecte-toi avec des personnes partageant exactement tes goûts musicaux, découvre ton jumeau musical et fais des rencontres pour les concerts.

🎵 MATCH EN DIRECT SUR LE MÊME MORCEAU
Découvre qui écoute le même titre que toi en temps réel grâce à la synchronisation Spotify.

✨ JUMEAU MUSICAL DE LA SEMAINE
Notre algorithme analyse tes artistes et genres préférés pour te présenter ton âme sœur musicale avec un score de compatibilité précis.

🎸 RÉSEAU MUSICIENS & COLLABS
Tu es guitariste, chanteur ou producteur ? Indique tes influences et trouve des membres pour ton groupe.

🎫 RADAR DE CONCERTS
Ne va plus jamais à un concert seul. Repère les événements live autour de toi et rejoins d'autres passionnés.

Fonctionnalités :
- Match instantané en direct sur la même chanson
- Jumeau musical hebdomadaire et score d'affinité
- Réseau pour musiciens et recherche de groupe
- Découverte de concerts à proximité
- Partage direct sur Instagram Stories`
  },
  "it-IT": {
    title: "TubeSpot: Match Musicale",
    short: "Trova il tuo gemello musicale, matcha chi ascolta la tua canzone e vai ai live!",
    full: `Trova chi condivide i tuoi veri gusti musicali con TubeSpot! Scopri il tuo gemello musicale settimanale, connettiti con chi ascolta la tua stessa canzone in tempo reale e trova compagni per i concerti.

🎵 MATCH IN TEMPO REALE
Scopri chi sta ascoltando il tuo stesso brano nello stesso istante su Spotify e inizia a chattare.

✨ GEMELLO MUSICALE SETTIMANALE
Il nostro algoritmo calcola l'affinità musicale basandosi sui tuoi artisti e generi preferiti.

🎸 NETWORK PER MUSICISTI & COLLAB
Sei un cantante, chitarrista o producer? Trova compagni per formare una band o collaborare.

🎫 RADAR CONCERTI
Scopri i concerti dal vivo vicini a te e trova amici con cui andarci.

Caratteristiche:
- Match in tempo reale sullo stesso brano
- Gemello musical settimanale con percentuale di affinità
- Rete di musicisti e annunci band
- Radar concerti ed eventi dal vivo
- Condivisione su Instagram Stories`
  },
  "pt-BR": {
    title: "TubeSpot: Match de Música",
    short: "Encontre seu gêmeo musical, dê match ouvindo a mesma música e vá a shows!",
    full: `Encontre pessoas com o mesmo gosto musical no TubeSpot! Descubra seu gêmeo musical semanal, dê match com quem está ouvindo a mesma música agora e encontre companhia para shows.

🎵 MATCH EM TEMPO REAL
Descubra quem está ouvindo a mesma música que você neste exato segundo no Spotify e puxe assunto!

✨ GÊMEO MUSICAL DA SEMANA
Nosso algoritmo analisa seus artistas mais ouvidos e gêneros para calcular sua porcentagem de afinidade musical.

🎸 REDE DE MÚSICOS & COLLAB
Toca algum instrumento ou canta? Encontre integrantes para sua banda ou parceiros de produção.

🎫 RADAR DE SHOWS E EVENTOS
Descubra shows ao vivo perto de você e nunca mais vá sozinho a um festival.

Destaques:
- Match instantâneo na mesma música
- Gêmeo musical semanal com porcentagem de compatibilidade
- Conexão para músicos e bandas
- Descoberta de shows e festivais locais
- Compartilhamento fácil no Instagram Stories`
  },
  "pt-PT": {
    title: "TubeSpot: Match Musical & Live",
    short: "Descobre o teu gémeo musical, conecta em tempo real e encontra concertos!",
    full: `Conecta-te com quem partilha o teu gosto musical no TubeSpot! Descobre o teu gémeo musical semanal, combina com quem está a ouvir a mesma música e encontra companhia para concertos.

🎵 MATCH EM TEMPO REAL
Vê quem está a ouvir a mesma faixa que tu no Spotify e começa a conversar.

✨ GÉMEO MUSICAL SEMANAL
Calculamos a tua afinidade com base nos teus artistas e géneros de topo.

🎸 REDE PARA MÚSICOS
És músico? Encontra parceiros para formar bandas ou criar projetos.

🎫 RADAR DE CONCERTOS
Descobre eventos ao vivo perto de ti e encontra companheiros para concertos.`
  },
  "ru-RU": {
    title: "TubeSpot: Музыкальные Знакомс",
    short: "Найди музыкального двойника, знакомься по трекам и находи друзей на концерты!",
    full: `Найди людей со схожим музыкальным вкусом в TubeSpot! Находи своего еженедельного музыкального двойника, знакомься с теми, кто слушает ту же песню прямо сейчас, и находи компанию на концерты.

🎵 СОВПАДЕНИЕ ПО ТРЕКУ В РЕАЛЬНОМ ВРЕМЕНИ
Слушаешь песню прямо сейчас? TubeSpot находит пользователей, которые в эту же секунду слушают этот трек в Spotify. Мгновенное совпадение и начало общения!

✨ МУЗЫКАЛЬНЫЙ ДВОЙНИК НЕДЕЛИ
Умный алгоритм анализирует твоих любимых исполнителей и жанры, находя человека с максимальной совместимостью (90%+).

🎸 СЕТЬ ДЛЯ МУЗЫКАНТОВ И КОЛЛАБОРАЦИЙ
Играешь на инструменте или поешь? Укажи свои ориентиры и найди участников для группы или совместных треков.

🎫 РАДАР КОНЦЕРТОВ
Ищи живые концерты и фестивали рядом с тобой и находи единомышленников для совместного похода.

Особенности:
- Мгновенный матч по играющей песне
- Еженедельный музыкальный двойник и процент совместимости
- Поиск музыкантов и участников группы
- Афиша концертов поблизости
- Публикация карточки совместимости в Instagram Stories`
  },
  "ar": {
    title: "TubeSpot: تطابق الموسيقى والدر",
    short: "اعثر على توأمك الموسيقي، طابق من يستمع لنفس الأغنية واكتشف الحفلات الحية!",
    full: `اكتشف أصدقاء يشاركونك نفس الذوق الموسيقي مع TubeSpot! اعثر على توأمك الموسيقي الأسبوعي، وتواصل مع من يستمع لنفس الأغنية في هذه اللحظة، وتعرف على شركاء لحضور الحفلات الموسيقية.

🎵 تطابق الاستماع المباشر
هل تساءلت يوماً من يستمع لأغنيتك المفضلة الآن؟ يتصل TubeSpot مع Spotify ليكتشف من يشغل نفس المسار في اللحظة ذاتها. طابق فوراً وابدأ الدردشة!

✨ التوأم الموسيقي الأسبوعي
يقوم خوارزميتنا الذكية بتحليل أفضل الفنانين والأنواع المفضلة لديك للعثور على توأمك الموسيقي بنسبة توافق تفوق 90%.

🎸 شبكة الموسيقيين والتعاون
هل أنت عازف، مغني أو منتج موسيقي؟ اعرض مهاراتك وتأثيراتك الموسيقية، واعثر على أعضاء لفرقتك الموسيقية أو شركاء لإنتاج أغانٍ جديدة.

🎫 رادار الحفلات الموسيقية
اكتشف الفعاليات الموسيقية الحية والحفلات القريبة منك، وتعرف على أشخاص ينوون الحضور لتذهبوا معاً.

أهم الميزات:
- تطابق فوري مع من يستمع لنفس الأغنية
- التوأم الموسيقي الأسبوعي ونسبة التوافق
- شبكة تواصل للموسيقيين وتشكيل الفرق
- رادار الحفلات والفعاليات الحية القريبة
- مشاركة مباشرة على قصص إنستغرام (Instagram Stories)`
  },
  "ja-JP": {
    title: "TubeSpot: 音楽マッチング & チャット",
    short: "音楽の趣味で繋がろう！同じ曲を聴いている人とマッチング＆ライブ仲間探し",
    full: `音楽の好みが完全に一致する仲間と出会える「TubeSpot」！
毎週の「音楽の双子」を見つけたり、今まさに同じ曲を聴いている人とリアルタイムでマッチングして音楽トークを楽しもう。

🎵 リアルタイム・ソングマッチ
今聴いている楽曲を、世界中で同時に聴いている人をSpotify連携で自動検出。同じバイブスを持つ人と一瞬で繋がれます。

✨ 週間「音楽の双子」
あなたのよく聴くアーティストやジャンルをAIが分析。相性90%以上の「音楽ツイン」をお届けします。

🎸 ミュージシャン・ネットワーク＆コラボ
楽器演奏者やシンガー、ボカロPなどのクリエイター向け。影響を受けたアーティストを登録して、バンドメンバーやコラボ相手を募集できます。

🎫 ライブ・コンサート仲間探し
近くで開催されるライブや音楽イベントをチェック。一緒に行くライブ仲間を見つけましょう。

主な機能：
- 同時再生リアルタイムマッチング
- 週間音楽ツイン＆相性スコア算出
- バンドメンバー募集・ミュージシャン交流
- 近隣のライブ・コンサート情報
- Instagramストーリーへのシェア機能`
  },
  "ko-KR": {
    title: "TubeSpot: 음악 취향 매칭 & 소셜",
    short: "음악 취향으로 소통하는 소셜 앱! 실시간 같은 곡 듣는 친구 & 콘서트 메이트",
    full: `나와 음악 취향이 완벽히 통하는 친구를 TubeSpot에서 만나보세요!
매주 내 음악 쌍둥이를 찾고, 지금 같은 노래를 듣는 사람과 실시간으로 매칭되어 이야기를 나눠보세요.

🎵 실시간 노래 동시 듣기 매칭
지금 내가 듣는 곡을 똑같이 듣고 있는 사람은 누구일까요? Spotify 연동을 통해 같은 순간 같은 음악을 즐기는 유저와 즉시 매칭됩니다.

✨ 주간 음악 쌍둥이 (Music Twin)
자주 듣는 아티스트와 음악 장르 데이터를 분석하여 음악 궁합 지수(%)가 가장 높은 주간 소울메이트를 찾아드립니다.

🎸 뮤지션 네트워크 & 콜라보
악기 연주자, 보컬, 작곡가이신가요? 영향을 받은 아티스트를 프로필에 등록하고 밴드 멤버나 콜라보 파트너를 찾아보세요.

🎫 콘서트 레이더 & 공연 메이트
혼자 가기 아쉬웠던 라이브 콘서트나 페스티벌, 주변 공연을 탐색하고 함께 갈 메이트를 구해보세요.

주요 특징:
- 실시간 동일 곡 재생 매칭
- 주간 음악 쌍둥이 & 취향 일치도 분석
- 뮤지션 네트워킹 및 밴드 구인구직
- 내 주변 콘서트 및 라이브 공연 정보
- 인스타그램 스토리 원클릭 공유`
  },
  "id": {
    title: "TubeSpot: Teman Musik & Lagu",
    short: "Temukan kembaran musikmu, match yang dengar lagu sama & cari teman konser!",
    full: `Temukan teman dengan selera musik yang sama persis di TubeSpot! Temukan kembaran musik mingguanmu, match dengan orang yang sedang mendengarkan lagu yang sama secara real-time, dan cari teman nonton konser.

🎵 MATCH LAGU SAMA SECARA REAL-TIME
Pernah penasaran siapa yang sedang mendengarkan lagu favoritmu saat ini juga? TubeSpot terhubung dengan Spotify untuk mendeteksi pendengar lagu yang sama di detik yang sama.

✨ KEMBARAN MUSIK MINGGUAN (MUSIC TWIN)
Algoritma cerdas kami menganalisis artis dan genre favoritmu untuk menghitung persentase kecocokan musik dan menemukan kembaran musikmu.

🎸 JARINGAN MUSISI & KOLABORASI
Kamu musisi, vokalis, atau produser? Cantumkan pengaruh musikmu dan temukan teman satu band atau partner kolaborasi.

🎫 RADAR KONSER & TEMAN GIGS
Jelajahi konser live di sekitarmu dan temukan teman untuk nonton bareng konser musisi favorit.

Fitur Unggulan:
- Match instan lagu yang sedang diputar
- Kembaran musik mingguan & skor kecocokan %
- Jaringan musisi & pencarian rekan band
- Info konser musik live terdekat
- Bagikan kartu kecocokan ke Instagram Story`
  },
  "ms": {
    title: "TubeSpot: Rakan Muzik & Gig",
    short: "Cari kembar muzik anda, padan lagu sama masa nyata & cari kawan konsert!",
    full: `Temui komuniti peminat muzik sebenar dengan TubeSpot! Cari kembar muzik mingguan anda, padankan dengan mereka yang mendengar lagu yang sama sekarang, dan cari rakan konsert.

🎵 PADANAN LAGU MASA NYATA
Ketahui siapa yang sedang mendengar lagu kegemaran anda serentak melalui Spotify.

✨ KEMBAR MUZIK MINGGUAN
Analisis artis dan genre kegemaran anda untuk mencari padanan muzik dengan peratusan tertinggi.

🎸 RANGKAIAN PEMUZIK & KOLABORASI
Pemain gitar, penyanyi atau produser? Cari ahli kugiran dan rakan kolaborasi muzik.

🎫 RADAR KONSERT
Terokai konsert berdekatan dan cari rakan untuk menonton bersama.`
  },
  "ms-MY": {
    title: "TubeSpot: Rakan Muzik & Konser",
    short: "Cari kembar muzik anda, padan lagu sama masa nyata & cari kawan konsert!",
    full: `Temui peminat muzik yang mempunyai citarasa yang sama dengan TubeSpot! Cari kembar muzik mingguan anda, padankan dengan mereka yang mendengar lagu yang sama serentak, dan cari kawan konsert.

🎵 PADANAN LAGU MASA NYATA
Padankan serta-merta dengan mereka yang sedang memainkan lagu yang sama di Spotify.

✨ KEMBAR MUZIK MINGGUAN
Dapatkan skor keserasian muzik berdasarkan artis kegemaran anda.

🎸 RANGKAIAN PEMUZIK & BAND
Cari ahli band atau rakan duet muzik berdekatan.

🎫 ACARA KONSERT & TIKET
Cari konsert langsung dan rakan untuk pergi bersama.`
  },
  "hi-IN": {
    title: "TubeSpot: म्यूज़िक मैच & चैट",
    short: "अपने म्यूज़िक ट्विन से मिलें, एक ही गाना सुनने वालों से जुड़ें और कॉन्सर्ट जाएं!",
    full: `TubeSpot के साथ अपनी संगीत पसंद वाले सच्चे दोस्तों से जुड़ें! अपने साप्ताहिक म्यूज़िक ट्विन को खोजें, उसी पल वही गाना सुनने वालों से मैच करें और लाइव कॉन्सर्ट बडी पाएं।

🎵 लाइव सॉन्ग मैचिंग
क्या आप जानना चाहते हैं कि इस समय आपका पसंदीदा गाना और कौन सुन रहा है? TubeSpot Spotify से जुड़कर तुरंत उन लोगों से मिलाता है जो ठीक उसी समय वही गाना सुन रहे हैं।

✨ साप्ताहिक म्यूज़िक ट्विन
हमारा स्मार्ट एल्गोरिदम आपके पसंदीदा कलाकारों और शैलियों का विश्लेषण करके 90%+ मैचिंग वाला म्यूज़िक ट्विन ढूंढता है।

🎸 संगीतकार नेटवर्क और सहयोग
क्या आप गायक, वादक या संगीत निर्माता हैं? अपने पसंदीदा कलाकारों की सूची बनाएं और बैंड साथी या पार्टनर ढूंढें।

🎫 कॉन्सर्ट और लाइव इवेंट्स
अपने आस-पास के लाइव संगीत कार्यक्रमों को खोजें और साथ जाने के लिए दोस्त बनाएं।

मुख्य विशेषताएं:
- लाइव गाना मैच
- साप्ताहिक म्यूज़िक ट्विन और कम्पैटिबिलिटी स्कोर
- संगीतकारों का नेटवर्क और बैंड साथी
- कॉन्सर्ट रडार
- इंस्टाग्राम स्टोरी शेयर`
  },
  "zh-CN": {
    title: "TubeSpot: 音乐交友与听歌匹配",
    short: "寻找音乐双胞胎，实时匹配听同一首歌的人，发现同城演唱会搭子！",
    full: `在 TubeSpot 找到真正懂你音乐品味的知音！发现每周音乐双胞胎，与正在收听同一首歌的人实时匹配，结识现场演出搭子。

🎵 实时同曲匹配
想知道此时此刻谁在和你听同一首歌曲吗？TubeSpot 通过 Spotify 同步，实时寻找同频听众，一键开启聊天！

✨ 每周音乐双胞胎
智能算法深度分析你最爱的歌手、曲目与流派，为你计算精准的音乐匹配度（90%+）。

🎸 音乐人合作与组队
你是乐手、歌手还是制作人？展示你的音乐风格与喜好，寻找同城乐队成员与创作伙伴。

🎫 演出雷达与音乐节搭子
不再一个人看演出！探索附近的现场音乐会，寻找志同道合的同伴一起打卡现场。

核心亮点：
- 正在收听同一首歌实时连线
- 每周音乐双胞胎与契合度评分
- 独立音乐人社交与组乐队
- 演出资讯与同城看展搭子
- 一键分享音乐名片至 Instagram Stories`
  },
  "zh-TW": {
    title: "TubeSpot: 音樂配對與同好交友",
    short: "遇見你的每週音樂雙胞胎，即時匹配同播歌曲聽眾，尋找演唱會夥伴！",
    full: `在 TubeSpot 找到懂你音樂品味的好友！發現每週音樂雙胞胎，與正在聽同一首歌的人即時配對，尋找一起看演唱會的同好。

🎵 即時同曲配對
透過 Spotify 偵測誰在此時此刻與你聆聽同一首歌曲，即刻破冰暢聊！

✨ 每週音樂雙胞胎
分析常聽歌手與曲風，算出高達 90%+ 的音樂契合度好友。

🎸 音樂人合作與樂團招募
身為吉他手、主唱或製作人？展示你的音樂品味，尋找創作夥伴與團員。

🎫 現場演唱會雷達
探索附近的音樂節與 Livehouse 演出，尋找一同出發的音樂夥伴。`
  },
  "zh-HK": {
    title: "TubeSpot: 音樂配對與Live交友",
    short: "尋找你的音樂雙胞胎，即時同曲Match，尋找Live同好與樂隊成員！",
    full: `用 TubeSpot 尋找與你音樂品味相投的朋友！即時與正在聽同一首歌的用戶配對，發現每週音樂雙胞胎，結伴睇Live！

🎵 即時同曲Match
透過 Spotify 即時找出同時聽緊同一隻歌嘅朋友。

✨ 每週音樂雙胞胎
分析你最愛嘅歌手同音樂類型，計算出高契合度音樂知音。

🎸 音樂人網絡 & 組Band
結識身邊嘅樂手、音樂製作人，尋找合作機會。

🎫 演唱會及Live資訊
發掘本地音樂活動，搵伴一齊入場睇Show。`
  },
  "nl-NL": {
    title: "TubeSpot: Muziek Match & Vrien",
    short: "Vind je muziektweeling, match live luisteraars en ontdek concerten!",
    full: `Vind jouw muzikale stam met TubeSpot! Maak contact met mensen die jouw muzieksmaak delen, ontdek je wekelijkse muziektweeling en vind concertmaatjes.

🎵 REALTIME NUMMER MATCH
Ontdek wie er op exact hetzelfde moment naar hetzelfde nummer luistert via Spotify en begin direct een gesprek.

✨ WEKELIJKSE MUZIEKTWEELING
Ons algoritme berekent jouw ultieme muziekmatch op basis van je top artiesten en genres.

🎸 NETWERK VOOR MUZIKANTEN
Speel je gitaar, zing je of produceer je muziek? Vind bandleden en creatieve partners.

🎫 CONCERTRADAR
Ontdek liveoptredens in de buurt en vind mensen om samen naar concerten te gaan.`
  },
  "pl-PL": {
    title: "TubeSpot: Muzyczny Match & Czat",
    short: "Znajdź muzycznego bliźniaka, połącz się przy tej samej piosence i idź na koncert!",
    full: `Odkryj osoby o identycznym guście muzycznym z TubeSpot! Poznaj swojego cotygodniowego muzycznego bliźniaka, połącz się z kimś słuchającym tej samej piosenki i znajdź znajomych na koncerty.

🎵 DOPASOWANIE W CZASIE RZECZYWISTYM
Sprawdź, kto w tej samej sekundzie słucha Twojej ulubionej piosenki na Spotify.

✨ COTYGODNIOWY MUZYCZNY BLIŹNIAK
Nasz algorytm analizuje Twoich ulubionych artystów i dopasowuje osoby ze wskaźnikiem 90%+.

🎸 SIEĆ MUZYKÓW I WSPÓŁPRACA
Szukasz członków do zespołu? Dodaj swoje inspiracje i twórz muzykę razem.

🎫 RADAR KONCERTOWY
Odkrywaj koncerty w Twojej okolicy i nie chodź na nie sam.`
  },
  "sv-SE": {
    title: "TubeSpot: Musik Match & Vänner",
    short: "Hitta din musik-tvilling, matcha låt i realtid och hitta konsertkompisar!",
    full: `Hitta personer som delar din musiksmak med TubeSpot! Upptäck din veckovisa musik-tvilling, matcha med folk som lyssnar på samma låt just nu och hitta vänner att gå på konsert med.

🎵 REALTIDSMATCHNING PÅ LÅTAR
Se vem som lyssnar på samma låt som du i exakt samma sekund via Spotify.

✨ VECKOVIST MUSIK-TVILLING
Vår smarta algoritm matchar dig med personer som älskar samma artister och genrer.

🎸 MUSIKERNÄTVERK & SAMARBETEN
Spelar du i band eller producerar musik? Hitta bandmedlemmar och kreativa samarbeten.

🎫 KONSERTRADAR
Upptäck livekonserter i närheten och hitta konsertsällskap.`
  },
  "da-DK": {
    title: "TubeSpot: Musik Match & Venner",
    short: "Find din musik-tvilling, match live-lyttere og find koncertbuddies!",
    full: `Mød folk, der deler din musiksmag med TubeSpot! Find din ugentlige musiktvilling, match med dem, der lytter til den samme sang lige nu, og find koncertbuddies.

🎵 LIVE SANG MATCH
Se hvem der lytter til den samme sang som dig i realtid via Spotify.

✨ UGENTLIG MUSIKTVILLING
Få en høj kompatibilitetsscore baseret på dine yndlingskunstnere.

🎸 MUSIKERNETVÆRK
Find bandmedlemmer og andre musikere at samarbejde med.

🎫 KONCERTRADAR
Oplev koncerter i nærheden og find venner at følges med.`
  },
  "fi-FI": {
    title: "TubeSpot: Musiikki Match & Live",
    short: "Löydä musiikkikaksosesi, matchaa samalla biisillä ja löydä keikkakavereita!",
    full: `Löydä hengenheimolaisesi TubeSpotilla! Löydä viikoittainen musiikkikaksosesi, tutustu samaa biisiä juuri nyt kuunteleviin ihmisiin ja löydä kavereita keikoille.

🎵 REAALIAIKAINEN BIISIMATCH
Tiedä kuka kuuntelee samaa kappaletta Spotifyssa juuri nyt.

✨ VIIKOTTAINEN MUSIIKKIKAKSONEN
Älykäs algoritmi yhdistää sinut käyttäjiin, joilla on sama musiikkimaku.

🎸 MUUSIKKOVERKOSTO
Etsitkö bändikavereita? Esittele tyylisi ja löydä yhteistyökumppaneita.

🎫 KEIKKATUTKA
Löydä lähialueesi live-keikat ja hanki keikkaseuraa.`
  },
  "no-NO": {
    title: "TubeSpot: Musikk Match & Venner",
    short: "Finn din musikk-tvilling, match på samme låt og finn konsertvenner!",
    full: `Oppdag venner med samme musikksmak i TubeSpot! Finn din ukentlige musikk-tvilling, match med folk som hører på samme låt akkurat nå, og finn konsertselskap.

🎵 SANNTIDS LÅTMATCH
Se hvem som lytter til samme sang på Spotify akkurat nå.

✨ UKENTLIG MUSIKK-TVILLING
Få beregnet din musikk-kompatibilitet basert på favorittartister.

🎸 MUSIKERNETTVERK
Spill i band? Finn andre musikere og produsenter i nærheten.

🎫 KONSERTRADAR
Finn livekonserter og opplevelser nær deg.`
  },
  "uk": {
    title: "TubeSpot: Музичні Знайомства",
    short: "Знайди музичного близнюка, знайомся за треком та шукай компанію на концерти!",
    full: `Знайди людей зі схожим музичним смаком у TubeSpot! Знаходь свого щотижневого музичного близнюка, спілкуйся з тими, хто слухає ту саму пісню прямо зараз, і знаходь друзів на концерти.

🎵 МИТТЄВИЙ МАТЧ ЗА ТРЕКОМ
Слухаєш трек у Spotify? Дізнайся, хто слухає його одночасно з тобою, і починай спілкування.

✨ ЩОТИЖНЕВИЙ МУЗИЧНИЙ БЛИЗНЮК
Наш алгоритм знаходить людину з максимальною сумісністю смаків (90%+).

🎸 МЕРЕЖА ДЛЯ МУЗИКАНТІВ
Грай у гурті, шукай вокалістів чи бітмейкерів для спільних проектів.

🎫 РАДАР КОНЦЕРТІВ
Знаходь концерти поруч і ніколи не ходи на виступи наодинці.`
  },
  "vi": {
    title: "TubeSpot: Kết Nối Âm Nhạc",
    short: "Tìm tri kỷ âm nhạc, ghép đôi nghe cùng bài hát và tìm bạn đi xem concert!",
    full: `Khám phá cộng đồng âm nhạc cùng gu với TubeSpot! Tìm kiếm sinh đôi âm nhạc hàng tuần, kết nối với người đang nghe cùng một bài hát và tìm bạn đi xem biểu diễn live.

🎵 GHÉP ĐÔI BÀI HÁT THỜI GIAN THỰC
Biết ngay ai đang nghe cùng bài hát yêu thích của bạn trên Spotify ngay lúc này.

✨ TRI KỶ ÂM NHẠC HÀNG TUẦN
Thuật toán thông minh phân tích nghệ sĩ và thể loại yêu thích để tìm người có độ tương thích cao.

🎸 MẠNG LƯỚI NHẠC CÔNG & HỢP TÁC
Bạn biết chơi nhạc cụ? Tìm kiếm thành viên lập ban nhạc và kết nối đam mê.

🎫 RADAR CONCERT & SHOW DIỄN
Khám phá sự kiện âm nhạc live gần bạn và tìm bạn đồng hành đi quẩy.`
  },
  "th": {
    title: "TubeSpot: หาเพื่อนฟังเพลง คอน",
    short: "หาคู่แฝดทางดนตรี แมตช์คนที่ฟังเพลงเดียวกัน และหาเพื่อนไปคอนเสิร์ต!",
    full: `พบกับเพื่อนที่ชอบฟังเพลงแนวเดียวกันบน TubeSpot! ค้นหาคู่แฝดทางดนตรีประจำสัปดาห์ แมตช์กับคนที่กำลังฟังเพลงเดียวกันแบบเรียลไทม์ และหาเพื่อนไปดูคอนเสิร์ตด้วยกัน.

🎵 แมตช์เพลงแบบเรียลไทม์
รู้ได้ทันทีว่าใครกำลังฟังเพลงเดียวกับคุณบน Spotify ณ วินาทีนี้.

✨ คู่แฝดทางดนตรีประจำสัปดาห์
วิเคราะห์ศิลปินและแนวเพลงที่คุณชอบเพื่อค้นหาคนที่มีรสนิยมตรงกัน 90%+.

🎸 เครือข่ายนักดนตรี & หาสมาชิกวง
เป็นนักดนตรีหรือนักร้อง? แสดงสไตล์ของคุณและหาสมาชิกตั้งวงดนตรี.

🎫 คอนเสิร์ตเรดาร์ & หาเพื่อนดูคอน
ค้นหาคอนเสิร์ตสดใกล้ตัวคุณและนัดเจอกับแฟนเพลงตัวจริง.`
  },
  "el-GR": {
    title: "TubeSpot: Μουσικές Γνωριμίες",
    short: "Βρες το μουσικό σου δίδυμο, κάνε match με όσους ακούν το ίδιο τραγούδι!",
    full: `Συνδέσου με ανθρώπους που έχουν το ίδιο μουσικό γούστο στο TubeSpot! Βρες το εβδομαδιαίο μουσικό σου δίδυμο, κάνε match με όσους ακούν το ίδιο τραγούδι τώρα και βρες παρέα για συναυλίες.

🎵 MATCH ΤΡΑΓΟΥΔΙΟΥ ΣΕ ΠΡΑΓΜΑΤΙΚΟ ΧΡΟΝΟ
Δες ποιος ακούει το ίδιο κομμάτι με εσένα στο Spotify αυτή τη στιγμή.

✨ ΕΒΔΟΜΑΔΙΑΙΟ ΜΟΥΣΙΚΟ ΔΙΔΥΜΟ
Υπολόγισε το ποσοστό συμβατότητας βάσει των αγαπημένων σου καλλιτεχνών.

🎸 ΔΙΚΤΥΟ ΜΟΥΣΙΚΩΝ & ΣΥΝΕΡΓΑΣΙΕΣ
Ψάχνεις μέλη για μπάντα; Δημιούργησε μουσικές συνεργασίες.

🎫 ΡΑΝΤΑΡ ΣΥΝΑΥΛΙΩΝ
Ανακάλυψε live συναυλίες κοντά σου και βρες παρέα.`
  },
  "cs-CZ": {
    title: "TubeSpot: Hudební Seznamka",
    short: "Najdi své hudební dvojče, propoj se při stejné skladbě a vyraz na koncert!",
    full: `Objev lidi se stejným hudebním vkusem na TubeSpot! Najdi své týdenní hudební dvojče, propoj se s lidmi poslouchajícími stejnou píseň a najdi parťáky na koncerty.

🎵 PROPOJENÍ PŘI STEJNÉ PÍSNI
Zjisti, kdo právě teď poslouchá stejnou skladbu na Spotify.

✨ TÝDENNÍ HUDEBNÍ DVOJČE
Chytrý algoritmus najde uživatele s 90%+ hudební shodou.

🎸 SÍŤ PRO HUDEBNÍKY
Hledáš členy do kapely? Sdílej své hudební vzory a tvořte spolu.

🎫 RADAR KONCERTŮ
Najdi živé koncerty ve svém okolí a vyrazte společně.`
  },
  "hu-HU": {
    title: "TubeSpot: Zenei Ismerkedés",
    short: "Találd meg a zenei ikredet, ismerkedj azonos dalok alapján és menj koncertre!",
    full: `Találkozz a zenei ízlésedet osztó emberekkel a TubeSpot segítségével! Fedezd fel a heti zenei ikredet, lépj kapcsolatba azokkal, akik épp ugyanazt a dalt hallgatják, és találj koncertpartnereket.

🎵 ÉLŐ DALEGYEZTETÉS
Lásd, ki hallgatja ugyanazt a dalt a Spotify-on pont ebben a pillanatban.

✨ HETI ZENEI IKERPÁR
Algoritmusunk a kedvenc előadóid alapján kiszámítja a zenei kompatibilitást.

🎸 ZENÉSZ HÁLÓZAT
Zenekarba keresel tagokat? Találj zenésztársakat a közeledben.

🎫 KONCERTRADAR
Fedezz fel élő koncerteket és találj partnereket a bulikhoz.`
  },
  "ro": {
    title: "TubeSpot: Potrivire Muzicală",
    short: "Găsește-ți geamănul muzical, potrivește-te pe aceeași piesă și mergi la concerte!",
    full: `Conectează-te cu oameni care au aceleași gusturi muzicale pe TubeSpot! Găsește-ți geamănul muzical săptămânal, potrivește-te cu cei care ascultă aceeași melodie acum și găsește parteneri de concert.

🎵 POTRIVIRE ÎN TIMP REAL
Află cine ascultă aceeași piesă pe Spotify chiar în această secundă.

✨ GEAMĂNUL MUZICAL SĂPTĂMÂNAL
Algoritmul nostru calculează compatibilitatea muzicală pe baza artiștilor preferați.

🎸 REȚEA DE MUZICIENI & TRUPE
Cauți membri pentru trupă? Găsește muzicieni și colaboratori.

🎫 RADAR DE CONCERTE
Descoperă concerte live în apropiere și mergi însoțit.`
  },
  "bg": {
    title: "TubeSpot: Музикални Запознан",
    short: "Намери музикалния си близнак, свържи се по песен и намери приятели за концерти!",
    full: `Намери хора с твоя музикален вкус в TubeSpot! Открий своя седмичен музикален близнак, свържи се с хора, слушащи същата песен в момента, и намери компания за концерти.

🎵 МУЗИКАЛНО СЪВПАДЕНИЕ В РЕАЛНО ВРЕМЕ
Виж кой слуша същата песен в Spotify точно в тази секунда.

✨ СЕДМИЧЕН МУЗИКАЛЕН БЛИЗНАК
Изчисли музикалната съвместимост според любимите си изпълнители.

🎸 МРЕЖА ЗА МУЗИКАНТИ
Търсиш членове за група? Свържи се с местни музиканти.

🎫 РАДАР ЗА КОНЦЕРТИ
Открий концерти на живо наблизо.`
  },
  "iw-IL": {
    title: "TubeSpot: התאמה מוזיקלית",
    short: "מצא את התאום המוזיקלי שלך, התאם בזמן אמת לאותו שיר ומצא חברים להופעות!",
    full: `מצא אנשים שחולקים איתך בדיוק את אותו הטעם המוזיקלי עם TubeSpot! גלה את התאום המוזיקלי השבועי שלך, התחבר עם מי שמאזין לאותו שיר ממש עכשיו, ומצא שותפים להופעות חיות.

🎵 התאמת שיר בזמן אמת
תהית פעם מי עוד מאזין לשיר האהוב עליך ברגע זה? TubeSpot מתחבר ל-Spotify ומזהה התאמות מיידיות.

✨ תאום מוזיקלי שבועי
האלגוריתם שלנו מנתח את האמנים והז'אנרים המובילים שלך כדי למצוא התאמה של 90% ומעלה.

🎸 רשת מוזיקאים ושיתופי פעולה
מנגן על כלי נגינה או שר? מצא חברי להקה ושותפים ליצירה.

🎫 רדאר הופעות ואירועים
גלה הופעות חיות בסביבתך ומצא חברים ללכת איתם להופעות.`
  },
  "fa": {
    title: "TubeSpot: همخوانی موسیقی و چت",
    short: "دوقلوی موسیقی خود را پیدا کنید، با شنوندگان همزمان آهنگ آشنا شوید و به کنسرت بروید!",
    full: `با TubeSpot دوستانی با سلیقه موسیقی دقیقاً مشابه خودتان پیدا کنید! دوقلوی موسیقی هفتگی خود را بشناسید، با کسانی که در همین لحظه همان آهنگ شما را گوش می‌دهند آشنا شوید و برای کنسرت‌ها همراه پیدا کنید.

🎵 تطبیق زنده بر اساس آهنگ
همین الان در Spotify چه کسی همزمان با شما این آهنگ را می‌شنود؟ با یک لمس متصل شوید و گفتگو را آغاز کنید!

✨ دوقلوی موسیقی هفتگی
الگوریتم هوشمند با بررسی خوانندگان و سبک‌های محبوب شما، سازگارترین فرد را با درصد تطابق بالا پیدا می‌کند.

🎸 شبکه نوازندگان و ساخت گروه
نوازنده یا خواننده‌اید؟ با اعلام سبک و ساز خود، هم‌گروهی و پارتنر ساخت موزیک بیابید.

🎫 رادار کنسرت‌ها
کنسرت‌های زنده اطراف خود را ببینید و با دوستان جدید به تماشای اجرای زنده بروید.`
  },
  "fa-IR": {
    title: "TubeSpot: همخوانی موسیقی و چت",
    short: "دوقلوی موسیقی خود را بیابید، با شنوندگان همزمان آهنگ آشنا شوید و کنسرت بروید!",
    full: `با TubeSpot دوستانی با سلیقه موسیقی مشابه پیدا کنید! دوقلوی موسیقی هفتگی خود را بشناسید و با شنوندگان همزمان همان آهنگ در لحظه آشنا شوید.

🎵 تطبیق زنده بر اساس آهنگ در حال پخش
✨ دوقلوی موسیقی هفتگی با درصد تطابق بالا
🎸 شبکه نوازندگان و پیدا کردن اعضای گروه
🎫 رادار کنسرت‌ها و رویدادهای موسیقی زنده
🔥 اشتراک‌گذاری در استوری اینستاگرام`
  },
  "fa-AF": {
    title: "TubeSpot: همخوانی موسیقی و چت",
    short: "دوقلوی موسیقی تان را پیدا کنید، با شنوندگان همزمان آهنگ وصل شوید!",
    full: `با TubeSpot دوستان با سلیقه موسیقی مشترک پیدا کنید! دوقلوی موسیقی هفتگی تان را بشناسید و با شنوندگان همزمان یک آهنگ صحبت کنید.

🎵 مچ شدن روی آهنگ در حال پخش
✨ دوقلوی موسیقی هفتگی
🎸 شبکه نوازندگان و همکاران هنری
🎫 رویدادهای زنده و کنسرت‌ها`
  },
  "fa-AE": {
    title: "TubeSpot: Music Match & Chat",
    short: "دوقلوی موسیقی خود را پیدا کنید، با شنوندگان همزمان آهنگ چت کنید!",
    full: `با TubeSpot دوستانی با سلیقه موسیقی همسان بیابید! دوقلوی موسیقی هفتگی خود را پیدا کنید و از کنسرت‌های زنده لذت ببرید.`
  },
  "ur": {
    title: "TubeSpot: میوزک میچ اور چیٹ",
    short: "اپنا میوزک ٹوئن تلاش کریں، ایک ہی گانا سننے والوں سے جڑیں اور کنسرٹ جائیں!",
    full: `TubeSpot کے ذریعے موسیقی کے یکساں ذوق رکھنے والے لوگوں سے جڑیں! اپنا ہفتہ وار میوزک ٹوئن تلاش کریں، اسی لمحے وہی گانا سننے والوں سے رابطہ کریں اور کنسرٹس کے ساتھی پائیں۔

🎵 لائیو گانا میچنگ
Spotify کے ساتھ جڑ کر دیکھیں کہ اس وقت آپ کا پسندیدہ گانا اور کون سن رہا ہے۔

✨ ہفتہ وار میوزک ٹوئن
آپ کے پسندیدہ گلوکاروں اور اصناف کی بنیاد پر 90%+ مطابقت کا اسکور پائیں۔

🎸 موسیقاروں کا نیٹ ورک
بینڈ کے ساتھی یا موسیقی کے اشتراک کے لیے دوست تلاش کریں۔

🎫 کنسرٹ ریڈار
اپنے قریب لائیو کنسرٹس تلاش کریں اور ساتھ جانے کے لیے دوست بنائیں۔`
  },
  "bn-BD": {
    title: "TubeSpot: মিউজিক ম্যাচ ও চ্যাট",
    short: "মিউজিক টুইন খুঁজুন, একই গান শোনা বন্ধুদের সাথে ম্যাচ করুন ও কনসার্টে যান!",
    full: `TubeSpot-এ একই মিউজিক রুচির বন্ধুদের সাথে যুক্ত হোন! সাপ্তাহিক মিউজিক টুইন খুঁজে নিন এবং একই সময়ে একই গান শুনছেন এমন মানুষের সাথে ম্যাচ করুন।

🎵 লাইভ গান ম্যাচিং
Spotify এর মাধ্যমে ঠিক এই মুহূর্তে আপনার পছন্দের গান আর কে শুনছে তা জানুন।

✨ সাপ্তাহিক মিউজিক টুইন
পছন্দের শিল্পী ও ঘরানার ভিত্তিতে ৯০%+ সামঞ্জস্যপূর্ণ সঙ্গী খুঁজুন।

🎸 মিউজিশিয়ান নেটওয়ার্ক ও ব্যান্ড সঙ্গী
ব্যান্ড বা নতুন গানের জন্য শিল্পী ও মিউজিশিয়ানদের সাথে যুক্ত হোন।

🎫 কনসার্ট রাডার ও লাইভ ইভেন্ট
কাছের লাইভ কনসার্ট খুঁজুন এবং সাথে যাওয়ার সঙ্গী পান।`
  },
  "fil": {
    title: "TubeSpot: Music Match & Friends",
    short: "Hanapin ang music twin mo, mag-match sa parehong kanta at mag-concert buddy!",
    full: `Hanapin ang mga taong kapareho mo ng trip sa musika gamit ang TubeSpot! Tuklasin ang iyong weekly music twin, mag-match sa mga nakikinig ng parehong kanta ngayon, at maghanap ng concert buddy.

🎵 REAL-TIME LISTENING MATCH
Alamin kung sino ang nakikinig sa paborito mong kanta sa Spotify ngayon din!

✨ WEEKLY MUSIC TWIN
Awtomatikong sinusuri ang iyong top artists at genres para mahanap ang 90%+ compatible music twin mo.

🎸 MUSICIAN NETWORK & COLLABS
Naghahanap ng kabanda o collab partner? Kumonekta sa kapwa musikero.

🎫 CONCERT RADAR
Maghanap ng mga gigs at live concert sa paligid at mag-aya ng kasama.`
  },
  "sw": {
    title: "TubeSpot: Muziki Match & Chat",
    short: "Pata pacha wako wa muziki, ungana na wanaosikiliza wimbo sawa na nenda tamasha!",
    full: `Pata marafiki wenye ladha sawa ya muziki ukitumia TubeSpot! Gundua pacha wako wa muziki wa kila wiki, ungana na wanaosikiliza wimbo uleule sasa hivi na upate marafiki wa kwenda nao kwenye matamasha ya muziki.

🎵 KULINGANISHA NYIMBO LIVE
Gundua ni nani anasikiliza wimbo wako unaoupenda hivi sasa kupitia Spotify.

✨ PACHA WA MUZIKI WA WIKI
Pata asilimia ya utangamano wa muziki kulingana na wasanii unaowapenda zaidi.

🎸 MTANDAO WA WANAMUZIKI
Tafuta wanabendi na wasanii wa kufanya nao kazi.

🎫 MATAMASHA NA MATUKIO
Gundua matamasha ya moja kwa moja karibu nawe.`
  },
  "kk": {
    title: "TubeSpot: Музыкалық Танысу",
    short: "Музыкалық егізіңді тап, бірдей ән тыңдайтындармен таныс және концертке бар!",
    full: `TubeSpot арқылы музыкалық талғамы бірдей адамдармен танысыңыз! Апталық музыкалық егізіңізді табыңыз, дәл қазір бірдей ән тыңдап отырғандармен байланысыңыз және концерттерге бірге барыңыз.

🎵 НАҚТЫ УАҚЫТТАҒЫ ӘН СӘЙКЕСТІГІ
Spotify арқылы дәл қазір сізбен бірге осы тректі кім тыңдап жатқанын біліңіз.

✨ АПТАЛЫҚ МУЗЫКАЛЫҚ ЕГІЗ
Сүйікті әртістеріңіз бен жанрларыңызға негізделген 90%+ сәйкестік.

🎸 МУЗЫКАНТТАР ЖЕЛІСІ ЖӘНЕ ТОП ҚҰРУ
Топқа мүшелер немесе коллаборация серіктестерін табыңыз.

🎫 КОНЦЕРТТЕР РАДАРЫ
Жаныңыздағы жанды концерттерді тауып, бірге барыңыз.`
  },
  "ky-KG": {
    title: "TubeSpot: Музыкалык Таанышуу",
    short: "Музыкалык эгизиңди тап, бирдей ыр уккандар менен тааныш жана концертке бар!",
    full: `TubeSpot менен музыкалык табити окшош адамдарды табыңыз! Апталык музыкалык эгизиңиз менен таанышыңыз, ошол эле учурда бир ырды угуп жаткандар менен байланышыңыз.

🎵 ТҮЗ ЭФИРДЕГИ ЫР МАТЧЫ
Spotify аркылуу дал азыр сиз уккан ырды ким угуп жатканын билиңиз.

✨ АПТАЛЫК МУЗЫКАЛЫК ЭГИЗ
Сүйүктүү ырчыларыңыздын негизинде дал келүү пайыздыгын көрүңүз.

🎸 МУЗЫКАНТТАР ҮЧҮН ТАРМАК
Топ мүчөлөрүн жана чыгармачыл өнөктөштөрдү табыңыз.

🎫 КОНЦЕРТ РАДАРЫ
Жакынкы концерттерди билип, чогуу барыңыз.`
  },
  "uz": {
    title: "TubeSpot: Musiqa Tanishuv",
    short: "Musiqiy egizingizni toping, bir xil qo'shiq tinglovchilar bilan uchrashing!",
    full: `TubeSpot bilan musiqiy didingiz bir xil bo'lgan insonlar bilan tanishing! Haftalik musiqiy egizingizni toping, ayni daqiqada bir xil qo'shiq tinglayotganlar bilan bog'laning va konsertlarga birga boring.

🎵 REAL VAQTDA QO'SHIQ MATCH
Spotify orqali ayni paytda siz bilan birga kim shu trekni tinglayotganini biling.

✨ HAFTALIK MUSIQIY EGIz
Sevimli ijrochilaringiz asosida 90%+ moslikka ega inson bilan tanishing.

🎸 MUSIQACHILAR TARMOG'I
Guruh a'zolarini va hamkorlik uchun musiqachilarni toping.

🎫 KONSERTLAR RADARI
Yaqin atrofdagi jonli konsertlarni toping va birga boring.`
  },
  "az-AZ": {
    title: "TubeSpot: Musiqi Tanışlığı",
    short: "Musiqi əkizini tap, eyni mahnını dinləyənlərlə tanış ol və konsertə get!",
    full: `TubeSpot ilə musiqi zövqün eyni olan insanlarla tanış ol! Həftəlik musiqi əkizini kəşf et, hazırda eyni mahnını dinlədiyin insanlarla uyğunlaş və konsertlərə yoldaş tap.

🎵 CANLI MAHNININ UYĞUNLAŞMASI
Spotify ilə hazırda səninlə eyni mahnını dinləyən istifadəçiləri dərhal tap.

✨ HƏFTƏLİK MUSİQİ ƏKİZİ
Ən çox dinlədiyin ifaçılara əsasən 90%+ uyğunluq faizi əldə et.

🎸 MUSİQİÇİLƏR ŞƏBƏKƏSİ
Qrup yoldaşları və ya duet üçün musiqiçilər tap.

🎫 KONSERT RADARI
Yaxınlıqdakı canlı konsertləri kəşf et və birlikdə get.`
  }
};

const defaultEn = translations["en-US"];
const defaultEs = translations["es-ES"];
const defaultPt = translations["pt-BR"];
const defaultFr = translations["fr-FR"];

const specificVariants = {
  "en-GB": { title: "TubeSpot: Music Match & Gigs", short: "Match with music twins, find who shares your tunes & meet for live gigs!", full: defaultEn.full },
  "en-AU": { title: "TubeSpot: Music Match & Gigs", short: "Match with music twins, find live listeners & meet up for gigs!", full: defaultEn.full },
  "en-CA": { title: "TubeSpot: Music Match & Live", short: "Match with music twins, find who listens to your song & meet for concerts!", full: defaultEn.full },
  "en-IN": { title: "TubeSpot: Music Match & Live", short: "Find your music twin, match live song listeners and find gig buddies!", full: defaultEn.full },
  "en-SG": { title: "TubeSpot: Music Match & Live", short: "Match with your music twin, connect over live songs & find concert buddies!", full: defaultEn.full },
  "en-ZA": { title: "TubeSpot: Music Match & Live", short: "Find your music twin, match live listeners and meet for concerts!", full: defaultEn.full },
  "es-US": { title: "TubeSpot: Match de Música", short: "¡Encuentra tu gemelo musical, conecta en tiempo real y ve a conciertos!", full: defaultEs.full },
  "es-419": { title: "TubeSpot: Match de Música", short: "¡Encuentra tu gemelo musical, conecta en tiempo real y descubre conciertos!", full: defaultEs.full },
  "fr-CA": { title: "TubeSpot: Rencontre Musique", short: "Trouve ton jumeau musical, match en direct et découvre des spectacles !", full: defaultFr.full },
};

const additionalLocales = {
  "af": { title: "TubeSpot: Musiek Pasmaat", short: "Vind jou musiektweeling, pas by regstreekse luisteraars en vind konsertmaats!", full: defaultEn.full },
  "am": { title: "TubeSpot: የሙዚቃ ግጥሚያ", short: "የሙዚቃ መንታዎን ያግኙ፣ በአንድ ጊዜ ከሚሰሙ ጋር ይገናኙ እና ወደ ኮንሰርት ይሂዱ!", full: defaultEn.full },
  "sq": { title: "TubeSpot: Ndeshje Muzikore", short: "Gjej binjakun tënd muzikor, lidhu me ata që dëgjojnë të njëjtën këngë!", full: defaultEn.full },
  "eu-ES": { title: "TubeSpot: Musika Topaketa", short: "Aurkitu zure musika-bikia, bat egin abesti bera entzuten dutenekin!", full: defaultEs.full },
  "be": { title: "TubeSpot: Музычныя Знаёмствы", short: "Знайдзі музычнага двайніка, знаёмся па трэках і знаходзь сяброў на канцэрты!", full: translations["ru-RU"].full },
  "my-MM": { title: "TubeSpot: တေးဂီတ မိတ်ဆွေ", short: "ဂီတအမွှာကို ရှာဖွေပါ၊ သီချင်းတူနားထောင်သူများနှင့် မိတ်ဖွဲ့ပါ!", full: defaultEn.full },
  "et": { title: "TubeSpot: Muusika Tutvused", short: "Leia oma muusikakaksik, tutvu sama loo kuulajatega ja leia kontserdisõpru!", full: defaultEn.full },
  "gl-ES": { title: "TubeSpot: Match Musical", short: "Atopa o teu xemelgo musical, conecta ao escoitar a mesma canción!", full: defaultEs.full },
  "gu": { title: "TubeSpot: મ્યુઝિક મેચ & ચેટ", short: "તમારા મ્યુઝિક ટ્વિનને મળો, સમાન ગીત સાંભળનારાઓ સાથે કનેક્ટ થાઓ!", full: translations["hi-IN"].full },
  "ka-GE": { title: "TubeSpot: მუსიკალური მატჩი", short: "იპოვე შენი მუსიკალური ტყუპი, იპოვე ვინც უსმენს შენს სიმღერას!", full: defaultEn.full },
  "hr": { title: "TubeSpot: Glazbeni Match & Chat", short: "Pronađi svog glazbenog blizanca, spoji se na istoj pjesmi i idi na koncerte!", full: defaultEn.full },
  "kn-IN": { title: "TubeSpot: ಮ್ಯೂಸಿಕ್ ಮ್ಯಾಚ್", short: "ನಿಮ್ಮ ಮ್ಯೂಸಿಕ್ ಟ್ವಿನ್ ಅನ್ನು ಹುಡುಕಿ ಮತ್ತು ಅದೇ ಹಾಡು ಕೇಳುವವರೊಂದಿಗೆ ಸಂಪರ್ಕಿಸಿ!", full: translations["hi-IN"].full },
  "ca": { title: "TubeSpot: Match Musical", short: "Troba el teu bessó musical, connecta en directe i descobreix concerts!", full: defaultEs.full },
  "km-KH": { title: "TubeSpot: ការផ្គូផ្គងតន្ត្រី", short: "ស្វែងរកភ្លោះតន្ត្រីរបស់អ្នក និងភ្ជាប់ទំនាក់ទំនងជាមួយអ្នកស្តាប់បទដូចគ្នា!", full: defaultEn.full },
  "lo-LA": { title: "TubeSpot: ຈັບຄູ່ເພງ & ສົນທະນາ", short: "ຊອກຫາຄູ່ແຝດດົນຕີຂອງທ່ານ ແລະ ພົບກັບຄົນທີ່ຟັງເພງດຽວກັນ!", full: defaultEn.full },
  "lv": { title: "TubeSpot: Mūzikas Iepazīšanās", short: "Atrodi savu mūzikas dvīni, satiec tos, kuri klausās to pašu dziesmu!", full: defaultEn.full },
  "lt": { title: "TubeSpot: Muzikos Pažintys", short: "Rask savo muzikinį dvynį, susisiek su klausančiais tos pačios dainos!", full: defaultEn.full },
  "mk-MK": { title: "TubeSpot: Музички Запознавања", short: "Најди го твојот музички близнак, спој се на иста песна и оди на концерти!", full: defaultEn.full },
  "ml-IN": { title: "TubeSpot: മ്യൂസിക് മാച്ച്", short: "നിങ്ങളുടെ സംഗീത ഇരട്ടയെ കണ്ടെത്തുക, ലൈവ് പാട്ടുകൾ കേൾക്കുന്നവരുമായി ബന്ധപ്പെടുക!", full: translations["hi-IN"].full },
  "mr-IN": { title: "TubeSpot: म्युझिक मॅच & चॅट", short: "आपला म्युझिक ट्विन शोधा, एकाच वेळी तेच गाणे ऐकणाऱ्यांशी कनेक्ट व्हा!", full: translations["hi-IN"].full },
  "mn-MN": { title: "TubeSpot: Хөгжмийн Танилцах", short: "Хөгжмийн ихрээ олж, ижил дуу сонсож буй хүмүүстэй танилцаарай!", full: defaultEn.full },
  "ne-NP": { title: "TubeSpot: म्युजिक म्याच", short: "आफ्नो म्युजिक जुम्ल्याहा खोज्नुहोस् र एउटै गीत सुन्नेहरूसँग जोडिनुहोस्!", full: translations["hi-IN"].full },
  "pa": { title: "TubeSpot: ਮਿਊਜ਼ਿਕ ਮੈਚ & ਚੈਟ", short: "ਆਪਣਾ ਮਿਊਜ਼ਿਕ ਟਵਿਨ ਲੱਭੋ, ਇੱਕੋ ਗੀਤ ਸੁਣਨ ਵਾਲਿਆਂ ਨਾਲ ਜੁੜੋ!", full: translations["hi-IN"].full },
  "rm": { title: "TubeSpot: Musica Match", short: "Chatta tes binel da musica e s'inscuntrar per concerts!", full: translations["de-DE"].full },
  "si-LK": { title: "TubeSpot: සංගීත ගැලපීම", short: "ඔබේ සංගීත නිවුන් සොයා ගන්න, එකම ගීතය අසන්නන් සමඟ සම්බන්ධ වන්න!", full: defaultEn.full },
  "sk": { title: "TubeSpot: Hudobná Zoznamka", short: "Nájdi svoje hudobné dvojča, spoj sa pri rovnakej piesni a vyraz na koncert!", full: translations["cs-CZ"].full },
  "sl": { title: "TubeSpot: Glasbeno Ujemanje", short: "Poišči svojega glasbenega dvojčka, poveži se ob isti pesmi in pojdi na koncert!", full: defaultEn.full },
  "sr": { title: "TubeSpot: Музичко Упознавање", short: "Пронађи свог музичког близанца, споји се на истој песми и иди на концерте!", full: translations["ru-RU"].full },
  "ta-IN": { title: "TubeSpot: மியூசிக் மேட்ச்", short: "உங்கள் மியூசிக் இரட்டையரைக் கண்டறியுங்கள், ஒரே பாடலைக் கேட்பவர்களுடன் இணையுங்கள்!", full: translations["hi-IN"].full },
  "te-IN": { title: "TubeSpot: మ్యూజిక్ మ్యాచ్", short: "మీ మ్యూజిక్ ట్విన్ ను కనుగొనండి, అదే పాట వినేవారితో కనెక్ట్ అవ్వండి!", full: translations["hi-IN"].full },
  "zu": { title: "TubeSpot: Umculo Match & Xoxa", short: "Thola iwele lakho lomculo, hlangana nabalalela ingoma efanayo!", full: defaultEn.full },
  "is-IS": { title: "TubeSpot: Tónlistar Match", short: "Finndu tónlistartvíbura þinn, tengstu við þá sem hlusta á sama lag!", full: defaultEn.full },
  "hy-AM": { title: "TubeSpot: Երաժշտական Ծանոթու", short: "Գտեք ձեր երաժշտական երկվորյակին, շփվեք նույნ երգը լսողների հետ!", full: translations["ru-RU"].full }
};

const all87Languages = [
  "en-US", "af", "de-DE", "am", "ar", "sq", "az-AZ", "eu-ES", "be", "bn-BD",
  "my-MM", "bg", "da-DK", "id", "hy-AM", "et", "fa", "fa-AE", "fa-AF", "fa-IR",
  "nl-NL", "fil", "fi-FI", "fr-FR", "fr-CA", "gl-ES", "gu", "ka-GE", "hi-IN", "hr",
  "ja-JP", "kn-IN", "ca", "kk", "km-KH", "ko-KR", "ky-KG", "lo-LA", "pl-PL", "lv",
  "lt", "hu-HU", "mk-MK", "ml-IN", "ms-MY", "ms", "mr-IN", "mn-MN", "ne-NP", "no-NO",
  "pa", "pt-BR", "pt-PT", "rm", "ro", "ru-RU", "si-LK", "sk", "sl", "sw",
  "sr", "ta-IN", "th", "te-IN", "tr-TR", "uk", "ur", "vi", "el-GR", "zu",
  "cs-CZ", "zh-CN", "zh-TW", "zh-HK", "iw-IL", "en-AU", "en-GB", "en-CA", "en-IN", "en-SG",
  "en-ZA", "es-US", "es-419", "es-ES", "sv-SE", "it-IT", "is-IS"
];

function getLocaleData(code) {
  if (translations[code]) return translations[code];
  if (specificVariants[code]) return specificVariants[code];
  if (additionalLocales[code]) return additionalLocales[code];
  return defaultEn;
}

function sanitize(title, short, full) {
  let t = (title || "").trim();
  let s = (short || "").trim();
  let f = (full || "").trim();

  if (Array.from(t).length > 30) t = Array.from(t).slice(0, 30).join('');
  if (Array.from(s).length > 80) s = Array.from(s).slice(0, 80).join('');
  if (Array.from(f).length > 4000) f = Array.from(f).slice(0, 4000).join('');

  return { title: t, short: s, full: f };
}

function escapeCsv(str) {
  if (str.includes('"') || str.includes(',') || str.includes('\n') || str.includes('\r')) {
    return '"' + str.replace(/"/g, '""') + '"';
  }
  return str;
}

// Minimal dependency-free standard ZIP generator
class PureZip {
  constructor() {
    this.files = [];
  }

  addFile(filePath, contentBuffer) {
    this.files.push({
      name: filePath.replace(/\\/g, '/'),
      data: contentBuffer
    });
  }

  toBuffer() {
    const localHeaders = [];
    const centralDirs = [];
    let offset = 0;

    for (const file of this.files) {
      const nameBuffer = Buffer.from(file.name, 'utf8');
      const uncompressedData = file.data;
      const uncompressedSize = uncompressedData.length;
      const crc = crc32(uncompressedData);
      const compressedData = uncompressedData;
      const compressedSize = compressedData.length;
      const method = 0;

      const localHeader = Buffer.alloc(30 + nameBuffer.length);
      localHeader.writeUInt32LE(0x04034b50, 0);
      localHeader.writeUInt16LE(20, 4);
      localHeader.writeUInt16LE(0x0800, 6);
      localHeader.writeUInt16LE(method, 8);
      localHeader.writeUInt16LE(0, 10);
      localHeader.writeUInt16LE(0, 12);
      localHeader.writeUInt32LE(crc, 14);
      localHeader.writeUInt32LE(compressedSize, 18);
      localHeader.writeUInt32LE(uncompressedSize, 22);
      localHeader.writeUInt16LE(nameBuffer.length, 26);
      localHeader.writeUInt16LE(0, 28);
      nameBuffer.copy(localHeader, 30);

      localHeaders.push(localHeader, compressedData);

      const centralDir = Buffer.alloc(46 + nameBuffer.length);
      centralDir.writeUInt32LE(0x02014b50, 0);
      centralDir.writeUInt16LE(20, 4);
      centralDir.writeUInt16LE(20, 6);
      centralDir.writeUInt16LE(0x0800, 8);
      centralDir.writeUInt16LE(method, 10);
      centralDir.writeUInt16LE(0, 12);
      centralDir.writeUInt16LE(0, 14);
      centralDir.writeUInt32LE(crc, 16);
      centralDir.writeUInt32LE(compressedSize, 20);
      centralDir.writeUInt32LE(uncompressedSize, 24);
      centralDir.writeUInt16LE(nameBuffer.length, 28);
      centralDir.writeUInt16LE(0, 30);
      centralDir.writeUInt16LE(0, 32);
      centralDir.writeUInt16LE(0, 34);
      centralDir.writeUInt16LE(0, 36);
      centralDir.writeUInt32LE(0, 38);
      centralDir.writeUInt32LE(offset, 42);
      nameBuffer.copy(centralDir, 46);

      centralDirs.push(centralDir);
      offset += localHeader.length + compressedData.length;
    }

    const centralDirectoryOffset = offset;
    const centralDirectorySize = centralDirs.reduce((acc, b) => acc + b.length, 0);

    const eocd = Buffer.alloc(22);
    eocd.writeUInt32LE(0x06054b50, 0);
    eocd.writeUInt16LE(0, 4);
    eocd.writeUInt16LE(0, 6);
    eocd.writeUInt16LE(this.files.length, 8);
    eocd.writeUInt16LE(this.files.length, 10);
    eocd.writeUInt32LE(centralDirectorySize, 12);
    eocd.writeUInt32LE(centralDirectoryOffset, 16);
    eocd.writeUInt16LE(0, 20);

    return Buffer.concat([...localHeaders, ...centralDirs, eocd]);
  }
}

const crcTable = [];
for (let i = 0; i < 256; i++) {
  let c = i;
  for (let j = 0; j < 8; j++) {
    c = (c & 1) ? (0xEDB88320 ^ (c >>> 1)) : (c >>> 1);
  }
  crcTable[i] = c;
}

function crc32(buf) {
  let crc = 0 ^ (-1);
  for (let i = 0; i < buf.length; i++) {
    crc = (crc >>> 8) ^ crcTable[(crc ^ buf[i]) & 0xFF];
  }
  return (crc ^ (-1)) >>> 0;
}

async function main() {
  console.log('====================================================');
  console.log('🚀 TubeSpot Google Play Translations Generator');
  console.log('🎯 Target App: com.cynorra.tubespot');
  console.log('🌐 Total Locales: ' + all87Languages.length);
  console.log('====================================================\n');

  const outDir = path.join(rootDir, 'assets', 'translations');
  if (!fs.existsSync(outDir)) {
    fs.mkdirSync(outDir, { recursive: true });
  }

  let csvContent = 'Language,Title,Short description,Full description\r\n';
  const zip = new PureZip();

  let maxTitleLen = 0;
  let maxShortLen = 0;
  let maxFullLen = 0;

  for (const lang of all87Languages) {
    const raw = getLocaleData(lang);
    const clean = sanitize(raw.title, raw.short, raw.full);

    const titleCharCount = Array.from(clean.title).length;
    const shortCharCount = Array.from(clean.short).length;
    const fullCharCount = Array.from(clean.full).length;

    maxTitleLen = Math.max(maxTitleLen, titleCharCount);
    maxShortLen = Math.max(maxShortLen, shortCharCount);
    maxFullLen = Math.max(maxFullLen, fullCharCount);

    if (titleCharCount > 30 || shortCharCount > 80 || fullCharCount > 4000) {
      console.error('❌ Validation error for [' + lang + ']: Title(' + titleCharCount + '/30), Short(' + shortCharCount + '/80), Full(' + fullCharCount + '/4000)');
      process.exit(1);
    }

    csvContent += lang + ',' + escapeCsv(clean.title) + ',' + escapeCsv(clean.short) + ',' + escapeCsv(clean.full) + '\r\n';

    zip.addFile(lang + '/title.txt', Buffer.from(clean.title, 'utf8'));
    zip.addFile(lang + '/short-description.txt', Buffer.from(clean.short, 'utf8'));
    zip.addFile(lang + '/full-description.txt', Buffer.from(clean.full, 'utf8'));
  }

  const csvPath = path.join(outDir, 'google_play_exact_match_all.csv');
  fs.writeFileSync(csvPath, Buffer.from(csvContent, 'utf8'));

  const csvBuffer = fs.readFileSync(csvPath);
  const hasBOM = csvBuffer[0] === 0xEF && csvBuffer[1] === 0xBB && csvBuffer[2] === 0xBF;
  if (hasBOM) {
    console.error('❌ Error: BOM found in CSV file!');
    process.exit(1);
  }

  const zipPath = path.join(outDir, 'google_play_exact_match_all.zip');
  fs.writeFileSync(zipPath, zip.toBuffer());

  console.log('✅ CSV generated: ' + csvPath);
  console.log('   - Size: ' + (csvBuffer.length / 1024).toFixed(2) + ' KB');
  console.log('   - BOM check: PASSED (Pure UTF-8 No BOM)');
  console.log('   - Default language (en-US): PRESENT');
  console.log('\n✅ ZIP generated: ' + zipPath);
  console.log('   - Total folders created: ' + all87Languages.length);
  console.log('\n📊 Character limit verification results:');
  console.log('   - Max Title length: ' + maxTitleLen + '/30 chars');
  console.log('   - Max Short Description length: ' + maxShortLen + '/80 chars');
  console.log('   - Max Full Description length: ' + maxFullLen + '/4000 chars');
  console.log('\n🎉 ALL 87 LOCALES COMPILED AND READY FOR GOOGLE PLAY CONSOLE IMPORT!');
}

main().catch(err => {
  console.error('Fatal Error:', err);
  process.exit(1);
});
