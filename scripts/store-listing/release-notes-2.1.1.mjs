// Builds Play Console release notes for v2.1.1 in the console's paste format
// (<locale>\n...\n</locale>, CRLF, same order as the console). Usage: node scripts/store-listing/release-notes-2.1.1.mjs
// Each entry = 4 lines: concert check-in, vibes, live counts, share card. Emoji are prepended below.
// Locales without a reliable translation (am, my-MM, km-KH, lo-LA, zu, rm, si-LK) stay English.
import fs from 'fs';
import path from 'path';
import { fileURLToPath } from 'url';

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..', '..');
const out = path.join(root, 'assets', 'translations', 'release-notes-v2.1.1.txt');
const EMOJI = ['🎫', '🔥', '👥', '📸'];

const EN = [
  "Concert vibe check-in: check in at upcoming concerts.",
  "Pick your vibe: fire, emotional, dance, sing-along or chill.",
  "See live check-in counts on every show.",
  "Share your night as a 9:16 story card."
];

const T = {
  "en": EN,
  "af": ["Konsert-vibe-inboeking: check in by komende konserte.", "Kies jou vibe: vuur, emosioneel, dans, saamsing of rustig.", "Sien lewendige check-in-getalle by elke vertoning.", "Deel jou aand as 'n 9:16-storiekaart."],
  "ar": ["تسجيل حضور الحفلات بالأجواء: سجّل حضورك في الحفلات القادمة.", "اختر أجواءك: حماس، مشاعر، رقص، غناء جماعي أو هدوء.", "شاهد عدد المسجّلين مباشرة في كل حفلة.", "شارك ليلتك كبطاقة ستوري بمقاس 9:16."],
  "az": ["Konsert vayb check-in: gələcək konsertlərdə check-in et.", "Vaybını seç: alov, emosional, rəqs, birgə oxuma və ya sakit.", "Hər konsertdə canlı check-in sayını gör.", "Gecəni 9:16 story kartı kimi paylaş."],
  "be": ["Чэкін з вайбам на канцэртах: адзначайся на бліжэйшых канцэртах.", "Абяры вайб: агонь, эмоцыі, танцы, падпяванне або чыл.", "Бачы колькасць адзнак на кожным канцэрце наўпрост.", "Падзяліся вечарам як сторыс-картай 9:16."],
  "bg": ["Чекиране с вайб на концерти: чекирай се на предстоящи концерти.", "Избери вайб: огън, емоции, танци, пеене в хор или чил.", "Виж на живо колко души са се чекирали на всеки концерт.", "Сподели вечерта като сторис карта 9:16."],
  "bn": ["কনসার্ট ভাইব চেক-ইন: আসন্ন কনসার্টে চেক-ইন করুন।", "ভাইব বেছে নিন: আগুন, আবেগী, নাচ, সমবেত গান বা চিল।", "প্রতিটি শোতে লাইভ চেক-ইন সংখ্যা দেখুন।", "রাতটি ৯:১৬ স্টোরি কার্ড হিসেবে শেয়ার করুন।"],
  "ca": ["Check-in amb vibe als concerts: fes check-in als propers concerts.", "Tria el teu vibe: foc, emotiu, ball, cantar junts o relax.", "Mira en directe quanta gent ha fet check-in a cada concert.", "Comparteix la nit com a targeta d'storia 9:16."],
  "cs": ["Check-in s vibem na koncertech: přihlas se na nadcházející koncerty.", "Vyber si vibe: oheň, emoce, tanec, společný zpěv nebo pohoda.", "Sleduj živý počet check-inů u každého koncertu.", "Sdílej večer jako kartu pro story 9:16."],
  "da": ["Koncert-check-in med vibe: tjek ind til kommende koncerter.", "Vælg din vibe: ild, følelsesladet, dans, fællessang eller chill.", "Se live-antal check-ins til hver koncert.", "Del aftenen som et 9:16-storykort."],
  "de": ["Konzert-Check-in mit Vibe: checke bei kommenden Konzerten ein.", "Wähle deinen Vibe: Feuer, emotional, Tanz, Mitsingen oder Chill.", "Sieh live, wie viele Leute bei jedem Konzert eingecheckt haben.", "Teile deinen Abend als 9:16-Story-Karte."],
  "el": ["Check-in με vibe σε συναυλίες: κάνε check-in στις επόμενες συναυλίες.", "Διάλεξε vibe: φωτιά, συγκίνηση, χορός, τραγούδι όλοι μαζί ή chill.", "Δες ζωντανά πόσοι έκαναν check-in σε κάθε συναυλία.", "Μοιράσου τη βραδιά ως κάρτα story 9:16."],
  "es": ["Check-in con vibe en conciertos: haz check-in en los próximos conciertos.", "Elige tu vibe: fuego, emotivo, baile, cantar juntos o relax.", "Mira en vivo cuánta gente hizo check-in en cada concierto.", "Comparte la noche como tarjeta de historia 9:16."],
  "et": ["Kontserdi vibe check-in: registreeru tulevastel kontsertidel.", "Vali oma vibe: tuli, emotsionaalne, tants, ühislaul või chill.", "Näe iga kontserdi check-ini arvu reaalajas.", "Jaga õhtut 9:16 story-kaardina."],
  "eu": ["Kontzertuetan vibe check-in: egin check-in datozen kontzertuetan.", "Aukeratu zure vibe-a: sua, hunkigarria, dantza, abesti kanta edo lasaia.", "Ikusi zuzenean zenbat lagunek egin duten check-in kontzertu bakoitzean.", "Partekatu gaua 9:16 story txartel gisa."],
  "fa": ["ثبت حضور با حال‌وهوا در کنسرت‌ها: در کنسرت‌های پیش‌رو حضورت را ثبت کن.", "حال‌وهوایت را انتخاب کن: آتشین، احساسی، رقص، همخوانی یا آرام.", "شمارنده زنده ثبت حضور را در هر کنسرت ببین.", "شب را به‌صورت کارت استوری ۹:۱۶ به اشتراک بگذار."],
  "fi": ["Konserttien vibe-check-in: kirjaudu tuleville keikoille.", "Valitse tunnelma: tuli, tunteikas, tanssi, yhteislaulu tai chill.", "Näe reaaliaikainen sisäänkirjausmäärä jokaisella keikalla.", "Jaa ilta 9:16-tarinakorttina."],
  "fil": ["Concert vibe check-in: mag-check in sa mga paparating na concert.", "Piliin ang vibe mo: apoy, emosyonal, sayaw, sabayang kanta o chill.", "Tingnan ang live na bilang ng check-in sa bawat concert.", "Ibahagi ang gabi mo bilang 9:16 story card."],
  "fr": ["Check-in avec vibe en concert : fais ton check-in aux prochains concerts.", "Choisis ton vibe : feu, émotion, danse, chanter en chœur ou chill.", "Vois en direct le nombre de check-ins à chaque concert.", "Partage ta soirée en carte story 9:16."],
  "gl": ["Check-in con vibe en concertos: fai check-in nos próximos concertos.", "Escolle o teu vibe: lume, emotivo, baile, cantar xuntos ou relax.", "Mira en directo canta xente fixo check-in en cada concerto.", "Comparte a noite como tarxeta de historia 9:16."],
  "gu": ["કોન્સર્ટ વાઇબ ચેક-ઈન: આગામી કોન્સર્ટમાં ચેક-ઈન કરો.", "વાઇબ પસંદ કરો: આગ, ભાવુક, ડાન્સ, સાથે ગાવું અથવા ચિલ.", "દરેક શોમાં લાઇવ ચેક-ઈન સંખ્યા જુઓ.", "રાતને 9:16 સ્ટોરી કાર્ડ તરીકે શેર કરો."],
  "hi": ["कॉन्सर्ट वाइब चेक-इन: आने वाले कॉन्सर्ट में चेक-इन करें।", "अपना वाइब चुनें: फायर, इमोशनल, डांस, सिंग-अलॉन्ग या चिल।", "हर शो पर लाइव चेक-इन संख्या देखें।", "अपनी रात को 9:16 स्टोरी कार्ड के रूप में शेयर करें।"],
  "hr": ["Check-in s vibeom na koncertima: prijavi se na nadolazeće koncerte.", "Odaberi vibe: vatra, emotivno, ples, pjevanje u zboru ili chill.", "Gledaj uživo koliko se ljudi prijavilo na svaki koncert.", "Podijeli večer kao story karticu 9:16."],
  "hu": ["Koncert vibe check-in: jelentkezz be a közelgő koncerteken.", "Válaszd ki a hangulatot: tűz, megható, tánc, együtt éneklés vagy chill.", "Nézd élőben, hányan jelentkeztek be az egyes koncerteken.", "Oszd meg az estét 9:16-os story-kártyaként."],
  "hy": ["Համերգի վայբ չեք-ին․ նշվիր առաջիկա համերգներին։", "Ընտրիր վայբը՝ կրակ, հուզական, պար, երգել միասին կամ հանգիստ։", "Տես չեք-ինների թիվը ուղիղ յուրաքանչյուր համերգի համար։", "Կիսվիր երեկոյով որպես 9:16 սթորի քարտ։"],
  "id": ["Check-in vibe konser: check-in di konser mendatang.", "Pilih vibe: api, emosional, dansa, nyanyi bareng atau santai.", "Lihat jumlah check-in langsung di setiap konser.", "Bagikan malammu sebagai kartu story 9:16."],
  "is": ["Stemningar-innritun á tónleikum: skráðu þig inn á væntanlega tónleika.", "Veldu stemningu: eldur, tilfinningaþrungin, dans, samsöngur eða rólegt.", "Sjáðu fjölda innskráninga í beinni á hverjum tónleikum.", "Deildu kvöldinu sem 9:16 sögukorti."],
  "it": ["Check-in con vibe ai concerti: fai check-in ai prossimi concerti.", "Scegli il tuo vibe: fuoco, emozione, ballo, cantare insieme o relax.", "Guarda in tempo reale quante persone hanno fatto check-in a ogni concerto.", "Condividi la serata come card storia 9:16."],
  "iw": ["צ'ק-אין עם וייב בהופעות: עשו צ'ק-אין בהופעות הקרובות.", "בחרו וייב: אש, מרגש, ריקודים, שירה משותפת או צ'יל.", "ראו בזמן אמת כמה אנשים עשו צ'ק-אין בכל הופעה.", "שתפו את הערב ככרטיס סטורי 9:16."],
  "ja": ["ライブのバイブスチェックイン：これからのライブにチェックイン。", "バイブスを選ぼう：熱狂、エモい、ダンス、大合唱、チル。", "ライブごとのチェックイン数をリアルタイムで確認。", "その夜を9:16のストーリーカードでシェア。"],
  "ka": ["კონცერტის ვაიბ-ჩექინი: დაჩექინდი მომავალ კონცერტებზე.", "აირჩიე ვაიბი: ცეცხლი, ემოციური, ცეკვა, ერთად მღერა ან ჩილი.", "ნახე ჩექინების რაოდენობა რეალურ დროში თითოეულ კონცერტზე.", "გააზიარე საღამო 9:16 სთორის ბარათად."],
  "kk": ["Концертте вайб чек-ин: алдағы концерттерде чек-ин жаса.", "Вайбыңды таңда: от, эмоция, би, бірге ән салу немесе чилл.", "Әр концерттегі чек-ин санын тікелей көр.", "Кешті 9:16 сторис картасы ретінде бөліс."],
  "kn": ["ಕನ್ಸರ್ಟ್ ವೈಬ್ ಚೆಕ್-ಇನ್: ಮುಂಬರುವ ಕನ್ಸರ್ಟ್‌ಗಳಲ್ಲಿ ಚೆಕ್-ಇನ್ ಮಾಡಿ.", "ವೈಬ್ ಆರಿಸಿ: ಬೆಂಕಿ, ಭಾವುಕ, ನೃತ್ಯ, ಒಟ್ಟಿಗೆ ಹಾಡು ಅಥವಾ ಚಿಲ್.", "ಪ್ರತಿ ಕಾರ್ಯಕ್ರಮದಲ್ಲಿ ಲೈವ್ ಚೆಕ್-ಇನ್ ಸಂಖ್ಯೆ ನೋಡಿ.", "ನಿಮ್ಮ ರಾತ್ರಿಯನ್ನು 9:16 ಸ್ಟೋರಿ ಕಾರ್ಡ್‌ ಆಗಿ ಹಂಚಿಕೊಳ್ಳಿ."],
  "ko": ["콘서트 바이브 체크인: 다가오는 콘서트에 체크인하세요.", "바이브를 골라 보세요: 불꽃, 감동, 댄스, 떼창, 칠.", "모든 공연의 실시간 체크인 수를 확인하세요.", "그날 밤을 9:16 스토리 카드로 공유하세요."],
  "ky": ["Концертте вайб чек-ин: алдыдагы концерттерде чек-ин кыл.", "Вайбыңды танда: от, эмоция, бий, чогуу ырдоо же чилл.", "Ар бир концерттеги чек-ин санын түз эфирде көр.", "Кечени 9:16 сторис картасы катары бөлүш."],
  "lt": ["Koncertų vibe check-in: užsiregistruok būsimuose koncertuose.", "Pasirink vibe: ugnis, jausminga, šokiai, dainavimas kartu arba chill.", "Matyk tiesioginį check-in skaičių kiekviename koncerte.", "Pasidalink vakaru kaip 9:16 story kortele."],
  "lv": ["Koncertu vibe check-in: reģistrējies gaidāmajos koncertos.", "Izvēlies vibe: uguns, emocionāls, dejas, kopīga dziedāšana vai chill.", "Skati check-in skaitu tiešraidē katrā koncertā.", "Dalies ar vakaru kā 9:16 story kartīti."],
  "mk": ["Чекирање со вајб на концерти: чекирај се на претстојните концерти.", "Избери вајб: оган, емотивно, танц, пеење заедно или чил.", "Гледај во живо колку луѓе се чекирале на секој концерт.", "Сподели ја вечерта како сторис картичка 9:16."],
  "ml": ["കൺസേർട്ട് വൈബ് ചെക്ക്-ഇൻ: വരാനിരിക്കുന്ന കൺസേർട്ടുകളിൽ ചെക്ക്-ഇൻ ചെയ്യൂ.", "വൈബ് തിരഞ്ഞെടുക്കൂ: തീ, വികാരഭരിതം, നൃത്തം, ഒന്നിച്ച് പാടൽ അല്ലെങ്കിൽ ചിൽ.", "ഓരോ ഷോയിലും തത്സമയ ചെക്ക്-ഇൻ എണ്ണം കാണൂ.", "നിങ്ങളുടെ രാത്രി 9:16 സ്റ്റോറി കാർഡായി പങ്കിടൂ."],
  "mn": ["Концертын вайб чек-ин: удахгүй болох концертод чек-ин хий.", "Вайбаа сонго: гал, сэтгэлийн, бүжиг, хамт дуулах эсвэл чилл.", "Концерт бүрийн чек-иний тоог шууд хар.", "Орой болсон явдлаа 9:16 сториз картаар хуваалц."],
  "mr": ["कॉन्सर्ट वाइब चेक-इन: येणाऱ्या कॉन्सर्टमध्ये चेक-इन करा.", "वाइब निवडा: आग, भावनिक, डान्स, सोबत गाणे किंवा चिल.", "प्रत्येक शोमध्ये लाइव्ह चेक-इन संख्या पहा.", "तुमची रात्र 9:16 स्टोरी कार्ड म्हणून शेअर करा."],
  "ms": ["Daftar masuk vibe konsert: daftar masuk di konsert akan datang.", "Pilih vibe: api, emosi, menari, menyanyi bersama atau santai.", "Lihat kiraan daftar masuk langsung pada setiap konsert.", "Kongsi malam anda sebagai kad story 9:16."],
  "ne": ["कन्सर्ट भाइब चेक-इन: आउँदै गरेका कन्सर्टमा चेक-इन गर्नुहोस्।", "भाइब छान्नुहोस्: आगो, भावुक, नाच, सँगै गाउने वा चिल।", "हरेक कन्सर्टमा लाइभ चेक-इन संख्या हेर्नुहोस्।", "आफ्नो रात ९:१६ स्टोरी कार्डका रूपमा सेयर गर्नुहोस्।"],
  "nl": ["Concert check-in met vibe: check in bij aankomende concerten.", "Kies je vibe: vuur, emotioneel, dansen, meezingen of chill.", "Zie live hoeveel mensen bij elk concert zijn ingecheckt.", "Deel je avond als 9:16-storykaart."],
  "no": ["Konsert-innsjekk med vibe: sjekk inn på kommende konserter.", "Velg vibe: ild, følelsesladet, dans, allsang eller chill.", "Se direkte antall innsjekker på hver konsert.", "Del kvelden som et 9:16-storykort."],
  "pa": ["ਕੰਸਰਟ ਵਾਈਬ ਚੈੱਕ-ਇਨ: ਆਉਣ ਵਾਲੇ ਕੰਸਰਟਾਂ ਵਿੱਚ ਚੈੱਕ-ਇਨ ਕਰੋ।", "ਵਾਈਬ ਚੁਣੋ: ਅੱਗ, ਭਾਵੁਕ, ਡਾਂਸ, ਮਿਲ ਕੇ ਗਾਉਣਾ ਜਾਂ ਚਿੱਲ।", "ਹਰ ਸ਼ੋਅ ਵਿੱਚ ਲਾਈਵ ਚੈੱਕ-ਇਨ ਗਿਣਤੀ ਵੇਖੋ।", "ਆਪਣੀ ਰਾਤ ਨੂੰ 9:16 ਸਟੋਰੀ ਕਾਰਡ ਵਜੋਂ ਸਾਂਝਾ ਕਰੋ।"],
  "pl": ["Check-in z vibe'em na koncertach: melduj się na nadchodzących koncertach.", "Wybierz vibe: ogień, wzruszenie, taniec, wspólny śpiew lub chill.", "Zobacz na żywo liczbę check-inów na każdym koncercie.", "Udostępnij wieczór jako kartę story 9:16."],
  "pt-BR": ["Check-in com vibe em shows: faça check-in nos próximos shows.", "Escolha seu vibe: fogo, emoção, dança, cantar junto ou tranquilo.", "Veja ao vivo quantas pessoas fizeram check-in em cada show.", "Compartilhe a noite como card de story 9:16."],
  "pt-PT": ["Check-in com vibe em concertos: faz check-in nos próximos concertos.", "Escolhe o teu vibe: fogo, emoção, dança, cantar em conjunto ou descontraído.", "Vê em direto quantas pessoas fizeram check-in em cada concerto.", "Partilha a noite como cartão de story 9:16."],
  "ro": ["Check-in cu vibe la concerte: fă check-in la concertele viitoare.", "Alege vibe-ul: foc, emoție, dans, cântat împreună sau chill.", "Vezi în direct câte persoane au făcut check-in la fiecare concert.", "Împărtășește seara ca un card de story 9:16."],
  "ru": ["Чекин с вайбом на концертах: отмечайся на ближайших концертах.", "Выбери вайб: огонь, эмоции, танцы, подпевать или чилл.", "Смотри число отметок на каждом концерте в реальном времени.", "Поделись вечером как сторис-карточкой 9:16."],
  "sk": ["Check-in s vibom na koncertoch: prihlás sa na nadchádzajúce koncerty.", "Vyber si vibe: oheň, emócie, tanec, spoločný spev alebo pohoda.", "Sleduj živý počet check-inov pri každom koncerte.", "Zdieľaj večer ako kartu pre story 9:16."],
  "sl": ["Check-in z vibom na koncertih: prijavi se na prihajajoče koncerte.", "Izberi vibe: ogenj, čustveno, ples, skupinsko petje ali chill.", "Spremljaj število prijav na vsakem koncertu v živo.", "Deli večer kot kartico story 9:16."],
  "sq": ["Check-in me vibe në koncerte: bëj check-in në koncertet e ardhshme.", "Zgjidh vibe-in: zjarr, emocional, kërcim, këndim bashkë ose qetësi.", "Shiko numrin e check-in-eve live në çdo koncert.", "Ndaj natën si kartë story 9:16."],
  "sr": ["Чекин са вајбом на концертима: чекирај се на предстојећим концертима.", "Изабери вајб: ватра, емотивно, плес, певање у хору или чил.", "Гледај уживо колико се људи чекирало на сваком концерту.", "Подели вече као сторије картицу 9:16."],
  "sv": ["Konsert-incheckning med vibe: checka in på kommande konserter.", "Välj vibe: eld, känslosam, dans, allsång eller chill.", "Se live-antal incheckningar på varje konsert.", "Dela kvällen som ett 9:16-storykort."],
  "sw": ["Check-in ya vibe tamashani: fanya check-in kwenye matamasha yajayo.", "Chagua vibe: moto, hisia, kucheza, kuimba pamoja au utulivu.", "Ona idadi ya check-in moja kwa moja kwenye kila tamasha.", "Shiriki usiku wako kama kadi ya story ya 9:16."],
  "ta": ["கச்சேரி வைப் செக்-இன்: வரவிருக்கும் கச்சேரிகளில் செக்-இன் செய்யுங்கள்.", "வைபைத் தேர்ந்தெடுங்கள்: நெருப்பு, உணர்ச்சி, நடனம், சேர்ந்து பாடுதல் அல்லது சில்.", "ஒவ்வொரு நிகழ்ச்சியிலும் நேரடி செக்-இன் எண்ணிக்கையைப் பாருங்கள்.", "உங்கள் இரவை 9:16 ஸ்டோரி கார்டாகப் பகிருங்கள்."],
  "te": ["కాన్సర్ట్ వైబ్ చెక్-ఇన్: రాబోయే కాన్సర్ట్‌లలో చెక్-ఇన్ చేయండి.", "వైబ్ ఎంచుకోండి: అగ్ని, భావోద్వేగం, డాన్స్, కలిసి పాడటం లేదా చిల్.", "ప్రతి షోలో లైవ్ చెక్-ఇన్ సంఖ్యను చూడండి.", "మీ రాత్రిని 9:16 స్టోరీ కార్డ్‌గా షేర్ చేయండి."],
  "th": ["เช็กอินไวบ์คอนเสิร์ต: เช็กอินในคอนเสิร์ตที่กำลังจะมาถึง", "เลือกไวบ์: ไฟลุก ซึ้ง เต้น ร้องตาม หรือชิล", "ดูจำนวนผู้เช็กอินสดในทุกคอนเสิร์ต", "แชร์ค่ำคืนของคุณเป็นการ์ดสตอรี่ 9:16"],
  "tr": ["Konserde vibe check-in: yaklaşan konserlere check-in yap.", "Vibe'ını seç: ateş, duygusal, dans, hep birlikte ya da sakin.", "Her konserde canlı check-in sayısını gör.", "Geceni 9:16 hikaye kartı olarak paylaş."],
  "uk": ["Чекін з вайбом на концертах: відзначайся на найближчих концертах.", "Обери вайб: вогонь, емоції, танці, підспівувати чи чілл.", "Дивись кількість відміток на кожному концерті наживо.", "Поділися вечором як сторіс-карткою 9:16."],
  "ur": ["کنسرٹ وائب چیک اِن: آنے والے کنسرٹس میں چیک اِن کریں۔", "وائب چنیں: آگ، جذباتی، رقص، مل کر گانا یا پرسکون۔", "ہر کنسرٹ پر چیک اِن کی لائیو گنتی دیکھیں۔", "اپنی رات 9:16 اسٹوری کارڈ کے طور پر شیئر کریں۔"],
  "vi": ["Check-in vibe tại concert: check-in ở các concert sắp diễn ra.", "Chọn vibe: bùng cháy, xúc động, nhảy múa, hát cùng hoặc chill.", "Xem số lượt check-in trực tiếp ở mỗi concert.", "Chia sẻ đêm nhạc dưới dạng thẻ story 9:16."],
  "zh-CN": ["演唱会氛围打卡：为即将举办的演唱会打卡。", "选择氛围：燃爆、感动、舞动、大合唱或放松。", "实时查看每场演出的打卡人数。", "把这一晚做成 9:16 故事卡片分享。"],
  "zh-TW": ["演唱會氛圍打卡：為即將舉辦的演唱會打卡。", "選擇氛圍：燃爆、感動、舞動、大合唱或放鬆。", "即時查看每場演出的打卡人數。", "把這一晚做成 9:16 限時動態卡片分享。"]
};

// Console order and which translation each locale uses.
const ORDER = {
  "en-US":"en","af":"af","am":"en","ar":"ar","az-AZ":"az","be":"be","bg":"bg","bn-BD":"bn","ca":"ca","cs-CZ":"cs","da-DK":"da","de-DE":"de","el-GR":"el",
  "en-AU":"en","en-CA":"en","en-GB":"en","en-IN":"en","en-SG":"en","en-ZA":"en","es-419":"es","es-ES":"es","es-US":"es","et":"et","eu-ES":"eu",
  "fa":"fa","fa-AE":"fa","fa-AF":"fa","fa-IR":"fa","fi-FI":"fi","fil":"fil","fr-CA":"fr","fr-FR":"fr","gl-ES":"gl","gu":"gu","hi-IN":"hi","hr":"hr","hu-HU":"hu",
  "hy-AM":"hy","id":"id","is-IS":"is","it-IT":"it","iw-IL":"iw","ja-JP":"ja","ka-GE":"ka","kk":"kk","km-KH":"en","kn-IN":"kn","ko-KR":"ko","ky-KG":"ky","lo-LA":"en",
  "lt":"lt","lv":"lv","mk-MK":"mk","ml-IN":"ml","mn-MN":"mn","mr-IN":"mr","ms":"ms","ms-MY":"ms","my-MM":"en","ne-NP":"ne","nl-NL":"nl","no-NO":"no","pa":"pa",
  "pl-PL":"pl","pt-BR":"pt-BR","pt-PT":"pt-PT","rm":"en","ro":"ro","ru-RU":"ru","si-LK":"en","sk":"sk","sl":"sl","sq":"sq","sr":"sr","sv-SE":"sv","sw":"sw",
  "ta-IN":"ta","te-IN":"te","th":"th","tr-TR":"tr","uk":"uk","ur":"ur","vi":"vi","zh-CN":"zh-CN","zh-HK":"zh-TW","zh-TW":"zh-TW","zu":"en"
};

let txt = "";
let bad = 0;
for (const [loc, key] of Object.entries(ORDER)) {
  const lines = T[key];
  if (!lines || lines.length !== 4) throw new Error("Missing translation " + key + " for " + loc);
  const body = lines.map((l, i) => EMOJI[i] + " " + l).join("\n");
  if (Array.from(body).length > 500) { console.error("OVER 500 " + loc); bad++; }
  txt += "<" + loc + ">\n" + body + "\n</" + loc + ">\n";
}
if (bad) process.exit(1);
fs.writeFileSync(out, Buffer.from(txt.replace(/\n/g, "\r\n"), "utf8"));
console.log("OK: " + Object.keys(ORDER).length + " locales -> " + out);
