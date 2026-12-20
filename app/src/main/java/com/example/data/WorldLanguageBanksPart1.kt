package com.example.data

object WorldLanguageBanksPart1 {

    val turkishTopics: List<TopicUnitSpec> = listOf(
        TopicUnitSpec(
            idSuffix = "tr_numbers",
            title = "Sayılar ve Saatler",
            levelLabel = "Seviye A1",
            subtitle = "Sayı sayma, saat sorma ve günlük zaman dilimleri",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("Saat kaç?", "What time is it?", "Soru", "Affedersiniz, saat kaç?"),
                VocabItem("Yarım saat", "Half an hour", "İsim", "Toplantı yarım saat içinde başlıyor."),
                VocabItem("Çeyrek geçiyor", "Quarter past the hour", "İfade", "Saat sekizi çeyrek geçiyor."),
                VocabItem("Sabah erken", "Early in the morning", "Zarf", "Yarın sabah erken kalkmalıyım."),
                VocabItem("On beş dakika", "Fifteen minutes", "Zaman", "Otobüs on beş dakika sonra gelecek.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Saat", "tam", "dokuzda", "buluşalım."), listOf("kaçı", "yarınki"), "Let's meet at nine o'clock sharp", "Use '-da/-de' for exact times."),
                SentencePattern(listOf("Tren", "beş", "dakika", "sonra", "kalkıyor."), listOf("önce", "gece"), "The train departs in five minutes", "'sonra' follows time duration.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "tr_family",
            title = "Aile ve Yakınlar",
            levelLabel = "Seviye A1",
            subtitle = "Akrabalık adları, iyelik ekleri ve tanıtma",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("Ailem", "My family", "İsim", "Ailem hafta sonu İzmir'den geliyor."),
                VocabItem("Kız kardeşim", "My younger sister", "İsim", "Kız kardeşim üniversitede okuyor."),
                VocabItem("Ağabeyim", "My older brother", "İsim", "Ağabeyim Ankara'da mühendis."),
                VocabItem("Büyükannem", "My grandmother", "İsim", "Büyükannem çok lezzetli börek yapar."),
                VocabItem("Kuzenim", "My cousin", "İsim", "Yaz tatilinde kuzenimle buluştuk.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Benim", "annem", "çok", "iyi", "bir", "öğretmen."), listOf("senin", "evde"), "My mother is a very good teacher", "Possessive suffix '-m' marks 'my'."),
                SentencePattern(listOf("İki", "kardeşim", "de", "basketbol", "oynuyor."), listOf("üç", "okuyor"), "Both of my siblings play basketball", "'de' after noun means 'too / both'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "tr_food",
            title = "Mutfak ve Pazar",
            levelLabel = "Seviye A1+",
            subtitle = "Meyve-sebze seçimi, kilo/fiyat ve lezzetler",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("Taze ekmek", "Fresh bread", "İsim", "Fırından taze ekmek aldık."),
                VocabItem("Zeytin ve peynir", "Olives and cheese", "İsim", "Kahvaltıda zeytin ve peynir severim."),
                VocabItem("Bir kilo elma", "One kilogram of apples", "Ölçü", "Pazardan bir kilo elma alalım."),
                VocabItem("Çok lezzetli", "Very delicious", "Sıfat", "Bu mercimek çorbası çok lezzetli."),
                VocabItem("Hesap lütfen", "The check, please", "İfade", "Garson bey, hesap lütfen.")
            ),
            sentences = listOf(
                SentencePattern(listOf("İki", "porsiyon", "kebap", "istiyoruz."), listOf("bardak", "geliyor"), "We want two servings of kebab", "Order food cleanly with 'istiyoruz'."),
                SentencePattern(listOf("Bu", "çorba", "sıcak", "ve", "taze."), listOf("soğuk", "kuru"), "This soup is hot and fresh", "Turkish adjectives stay before or after 've'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "tr_city",
            title = "Şehir ve Yönler",
            levelLabel = "Seviye A1+",
            subtitle = "Sağa-sola dönme, toplu taşıma ve adres sorma",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("Sağa dönün", "Turn right", "Yön", "Işıklardan sonra sağa dönün."),
                VocabItem("Dümdüz gidin", "Go straight ahead", "Yön", "Bu caddeden dümdüz gidin."),
                VocabItem("Metro istasyonu", "Subway station", "Yer", "En yakın metro istasyonu nerede?"),
                VocabItem("Karşı tarafta", "On the opposite side", "Konum", "Eczane bankanın karşı tarafında."),
                VocabItem("Otobüs durağı", "Bus stop", "Yer", "Otobüs durağı hemen köşede.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Müze", "köprünün", "hemen", "yanında."), listOf("üstünde", "dışında"), "The museum is right next to the bridge", "'yanında' means beside/next to."),
                SentencePattern(listOf("İkinci", "sokaktan", "sola", "dönün."), listOf("sağda", "yukarı"), "Turn left at the second street", "Ablative '-tan' marks 'from/at'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "tr_home",
            title = "Ev ve Günlük Rutin",
            levelLabel = "Seviye A2",
            subtitle = "Odalar, ev işleri ve günlük alışkanlıklar",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("Oturma odası", "Living room", "Yer", "Akşamları oturma odasında dinleniyoruz."),
                VocabItem("Kahvaltı hazırlamak", "To prepare breakfast", "Fiil", "Pazar sabahı kahvaltı hazırlamak keyiflidir."),
                VocabItem("Pencereyi açmak", "To open the window", "Fiil", "Odayı havalandırmak için pencereyi açalım."),
                VocabItem("Çalışma masası", "Study desk", "Eşya", "Kitaplar çalışma masasının üstünde."),
                VocabItem("Erken uyumak", "To sleep early", "Fiil", "Sınav öncesi erken uyumak gerekir.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Her", "sabah", "bahçede", "yürüyüş", "yaparım."), listOf("akşamı", "uyurum"), "I take a walk in the garden every morning", "Habitual Aorist uses 'yaparım'."),
                SentencePattern(listOf("Anahtarım", "mutfak", "masasında", "kaldı."), listOf("odası", "gitti"), "My key stayed on the kitchen table", "Locative '-da' tells where something remained.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "tr_weather",
            title = "Hava Durumu ve Mevsimler",
            levelLabel = "Seviye A2",
            subtitle = "Güneşli, yağmurlu günler ve mevsim planları",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("Güneşli hava", "Sunny weather", "Hava", "Bugün dışarıda harika bir güneşli hava var."),
                VocabItem("Yağmur yağıyor", "It is raining", "Fiil", "Şemsiyeni al, dışarıda yağmur yağıyor."),
                VocabItem("Rüzgârlı akşam", "Windy evening", "Hava", "Sahilde rüzgârlı bir akşam geçirdik."),
                VocabItem("İlkbahar mevsimi", "Spring season", "Mevsim", "İlkbahar mevsiminde çiçekler açar."),
                VocabItem("Kar yağışı", "Snowfall", "İsim", "Kışın yüksek dağlarda kar yağışı görülür.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Yarın", "hava", "çok", "serin", "olacak."), listOf("sıcaktı", "dün"), "Tomorrow the weather will be very cool", "Future tense uses '-ecek/-acak'."),
                SentencePattern(listOf("Sonbaharda", "yapraklar", "sararıp", "dökülür."), listOf("ilkbahar", "koşar"), "In autumn, leaves turn yellow and fall", "General truths use the Aorist '-r'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "tr_shopping",
            title = "Alışveriş ve Giyim",
            levelLabel = "Seviye A2",
            subtitle = "Beden sorma, indirim, renkler ve ödeme",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("İndirim var mı?", "Is there a discount?", "Soru", "Bu cekette bugün indirim var mı?"),
                VocabItem("Orta beden", "Medium size", "Ölçü", "Bunun orta bedeni elinizde mevcut mu?"),
                VocabItem("Deneme kabini", "Fitting room", "Yer", "Deneme kabini koridorun sonunda."),
                VocabItem("Kartla ödemek", "To pay by card", "Fiil", "Temassız kartla ödemek istiyorum."),
                VocabItem("Değişim fişi", "Exchange receipt", "Belge", "Hediye için değişim fişi alabilir miyim?")
            ),
            sentences = listOf(
                SentencePattern(listOf("Bu", "gömleğin", "mavi", "rengi", "var", "mı?"), listOf("büyük", "yok"), "Do you have this shirt in blue?", "'rengi var mı?' asks about color availability."),
                SentencePattern(listOf("Ceket", "bana", "biraz", "bol", "geldi."), listOf("dar", "gitti"), "The jacket felt a bit loose on me", "Use 'bol geldi' for loose clothing.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "tr_health",
            title = "Sağlık ve Spor",
            levelLabel = "Seviye A2+",
            subtitle = "Doktor randevusu, beslenme ve düzenli egzersiz",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("Randevu almak", "To book an appointment", "Fiil", "Sabah için doktordan randevu aldım."),
                VocabItem("Boğaz ağrısı", "Sore throat", "Sağlık", "Soğuk su içince boğaz ağrısı başladı."),
                VocabItem("Düzenli yürüyüş", "Regular walking", "Spor", "Düzenli yürüyüş kalp sağlığını korur."),
                VocabItem("Bol su içmek", "To drink plenty of water", "Sağlık", "Antrenmandan sonra bol su içmek önemlidir."),
                VocabItem("Geçmiş olsun", "Get well soon", "Dilek", "Üşütmüşsün, çok geçmiş olsun!")
            ),
            sentences = listOf(
                SentencePattern(listOf("Her", "gün", "en", "az", "otuz", "dakika", "yürüyorum."), listOf("uyuyorum", "saat"), "I walk at least thirty minutes every day", "'en az' means at least."),
                SentencePattern(listOf("İlaçlarımı", "eczaneden", "hemen", "aldım."), listOf("okuldan", "verdim"), "I bought my medicine right from the pharmacy", "Past first person ends in '-dım/-dim'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "tr_travel",
            title = "Seyahat ve Tatil",
            levelLabel = "Seviye B1",
            subtitle = "Otel rezervasyonu, bavul, uçuş ve gezi rehberi",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("Rezervasyon yaptırmak", "To make a reservation", "Fiil", "Deniz manzaralı oda için rezervasyon yaptırdık."),
                VocabItem("Biniş kartı", "Boarding pass", "Seyahat", "Uçağa binmeden biniş kartını hazırla."),
                VocabItem("Bavulu hazırlamak", "To pack the suitcase", "Fiil", "Gece yola çıkmadan bavulu hazırladım."),
                VocabItem("Tarihî yarımada", "Historic peninsula", "Gezi", "İstanbul'da tarihî yarımada mutlaka gezilmeli."),
                VocabItem("Yolculuk planı", "Travel itinerary", "Seyahat", "Hafta sonu için harika bir yolculuk planı yaptık.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Uçağımız", "zamanında", "kalkış", "yaptı."), listOf("geç", "iniş"), "Our plane departed on time", "'zamanında' means punctually."),
                SentencePattern(listOf("Kapadokya'yı", "önümüzdeki", "bahar", "gezeceğiz."), listOf("geçen", "gezdik"), "We will tour Cappadocia next spring", "Future tense '-ceğiz' marks 'we will'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "tr_work",
            title = "İş ve Eğitim Hayatı",
            levelLabel = "Seviye B1",
            subtitle = "Proje sunumu, ekip çalışması ve kariyer hedefleri",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("Ekip çalışması", "Teamwork", "İş", "Başarılı projeler güçlü ekip çalışması ister."),
                VocabItem("Sunum hazırlamak", "To prepare a presentation", "Fiil", "Yarınki toplantı için sunum hazırlıyorum."),
                VocabItem("Son teslim tarihi", "Final deadline", "İş", "Raporun son teslim tarihi cuma günü."),
                VocabItem("Kariyer hedefi", "Career goal", "İş", "Uzun vadeli kariyer hedefimi netleştirdim."),
                VocabItem("Geri bildirim", "Constructive feedback", "İletişim", "Müşteriden gelen geri bildirimi değerlendirdik.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Toplantıyı", "saat", "ikiye", "erteledik."), listOf("başladık", "üçte"), "We postponed the meeting to two o'clock", "'erteledik' means we postponed."),
                SentencePattern(listOf("Yeni", "projeyi", "birlikte", "tamamladık."), listOf("yalnız", "bozduk"), "We completed the new project together", "Direct object takes accusative '-i/-yi'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "tr_past",
            title = "Geçmiş Zaman Hikâyeleri",
            levelLabel = "Seviye B1+",
            subtitle = "-di ve -miş kipleriyle anı ve haber anlatımı",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("Geçen yaz", "Last summer", "Zaman", "Geçen yaz Antalya'da yüzmeyi öğrendim."),
                VocabItem("Meğer gelmiş", "Turns out they arrived", "Kip", "Meğer arkadaşım dün gece şehre gelmiş."),
                VocabItem("Çocukken", "During childhood", "Zarf", "Çocukken her akşam masal dinlerdik."),
                VocabItem("Unutulmaz anı", "Unforgettable memory", "İsim", "Mezuniyet töreni unutulmaz bir anıydı."),
                VocabItem("Aniden durdu", "Stopped suddenly", "Fiil", "Yağmur dinince trafik aniden durdu.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Dün", "akşam", "eski", "bir", "arkadaşımla", "karşılaştım."), listOf("yarın", "kaçtım"), "Yesterday evening I ran into an old friend", "Witnessed past uses '-dım/-tım'."),
                SentencePattern(listOf("Haberlere", "göre", "kar", "gece", "başlamış."), listOf("başladı", "olacak"), "According to the news, snow started at night", "Reported past uses '-mış/-miş'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "tr_tech",
            title = "Teknoloji ve Medya",
            levelLabel = "Seviye B2",
            subtitle = "Yazılım, dijital güvenlik ve çevrimiçi iletişim",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("Yapay zekâ", "Artificial intelligence", "Teknoloji", "Yapay zekâ çeviri kalitesini hızla geliştiriyor."),
                VocabItem("Güçlü parola", "Strong password", "Güvenlik", "Hesabını korumak için güçlü parola seç."),
                VocabItem("Veri yedekleme", "Data backup", "Teknoloji", "Haftalık veri yedekleme alışkanlığı hayat kurtarır."),
                VocabItem("Güncelleme yapmak", "To run an update", "Fiil", "Uygulamaya en son güncelleme yapmak gerekir."),
                VocabItem("Güvenilir kaynak", "Trustworthy source", "Medya", "Bilgiyi mutlaka güvenilir kaynaktan doğrula.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Dosyaları", "buluta", "güvenle", "yükledik."), listOf("sildik", "masaya"), "We uploaded the files safely to the cloud", "'buluta' uses dative '-a' (to the cloud)."),
                SentencePattern(listOf("Bağlantı", "hızı", "düne", "kıyasla", "arttı."), listOf("düştü", "yarına"), "Connection speed increased compared to yesterday", "'düne kıyasla' means compared to yesterday.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "tr_culture",
            title = "Kültür, Sanat ve Edebiyat",
            levelLabel = "Seviye B2",
            subtitle = "Sergiler, tiyatro, müzik ve Türk kültürü",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("Tiyatro oyunu", "Theater play", "Sanat", "Bu akşam şehir tiyatrosunda yeni bir oyun var."),
                VocabItem("Ebru sanatı", "Paper marbling art", "Kültür", "Geleneksel ebru sanatı büyük sabır gerektirir."),
                VocabItem("Konser salonu", "Concert hall", "Mekân", "Konser salonundaki akustik gerçekten etkileyiciydi."),
                VocabItem("Özgün eser", "Original artwork", "Sanat", "Sergide pek çok genç sanatçının özgün eseri var."),
                VocabItem("Edebî dil", "Literary language", "Edebiyat", "Yazarın akıcı ve edebî dili okuru büyülüyor.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Bu", "roman", "on", "sekiz", "dile", "çevrildi."), listOf("yazıldı", "kaldı"), "This novel was translated into eighteen languages", "Passive '-il' forms 'çevrildi'."),
                SentencePattern(listOf("Müzedeki", "sergi", "herkesi", "çok", "etkiledi."), listOf("uyuttu", "evdeki"), "The exhibition at the museum impressed everyone", "Suffix '-ki' means 'located at'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "tr_idioms",
            title = "Deyimler ve Atasözleri",
            levelLabel = "Seviye B2+",
            subtitle = "Günlük konuşmada sık geçen renkli Türkçe deyimler",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("Gözden geçirmek", "To review carefully", "Deyim", "Teslim etmeden metni son kez gözden geçirelim."),
                VocabItem("Kulak misafiri olmak", "To overhear unintentionally", "Deyim", "Yan masadaki ilginç sohbete kulak misafiri oldum."),
                VocabItem("Dört gözle beklemek", "To look forward to eagerly", "Deyim", "Yaz tatilini bütün sınıf dört gözle bekliyor."),
                VocabItem("Etekleri zil çalmak", "To be overjoyed", "Deyim", "Ödülü kazandığını duyunca etekleri zil çaldı."),
                VocabItem("Ağız birliği etmek", "To agree unanimously", "Deyim", "Tüm ekip yeni fikir konusunda ağız birliği etti.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Zor", "günde", "birbirimize", "omuz", "vermeliyiz."), listOf("sırt", "kaçmalıyız"), "We must support each other on tough days", "'omuz vermek' idiomatically means lending support."),
                SentencePattern(listOf("Bu", "haber", "hepimizin", "yüreğine", "su", "serpti."), listOf("ateş", "bozdu"), "This news brought great relief to all of us", "'yüreğine su serpmek' means relieving anxiety.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "tr_debate",
            title = "Akademik İfade ve Tartışma",
            levelLabel = "Level C1",
            subtitle = "Neden-sonuç bağlaçları, kanıt sunma ve resmi üslup",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("Bununla birlikte", "Nevertheless / However", "Bağlaç", "Bununla birlikte veriler henüz kesin değil."),
                VocabItem("Öte yandan", "On the other hand", "Bağlaç", "Öte yandan uzun vadeli maliyetler düşüyor."),
                VocabItem("Dikkat çekici", "Remarkable / Noteworthy", "Sıfat", "Araştırmadaki en dikkat çekici bulgu buydu."),
                VocabItem("Kaçınılmaz olarak", "Inevitably", "Zarf", "Nüfus artışı kaçınılmaz olarak talebi artırır."),
                VocabItem("Doğrulamak", "To verify / corroborate", "Fiil", "Bağımsız ölçümler bu hipotezi doğruladı.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Elde", "edilen", "bulgular", "görüşümüzü", "güçlü", "biçimde", "destekliyor."), listOf("çürütüyor", "zayıf"), "The obtained findings strongly support our view", "'Elde edilen' is a passive participle modifier."),
                SentencePattern(listOf("Her", "ne", "kadar", "süre", "kısa", "olsa", "da", "başardık."), listOf("uzun", "kaldık"), "Although the time was short, we succeeded", "'Her ne kadar... olsa da' creates formal concession.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "tr_mastery",
            title = "C2 Üst Düzey Türkçe",
            levelLabel = "Level C2",
            subtitle = "İnce anlam nüansları, birleşik kipler ve hitabet",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("Söz gelimi", "For instance / Take as an example", "Bağlaç", "Söz gelimi, tarihi yapılar turizmi canlandırır."),
                VocabItem("Nitekim", "As a matter of fact / Indeed", "Bağlaç", "Yağış bekleniyordu; nitekim akşam sağanak başladı."),
                VocabItem("Yadsınamaz", "Undeniable", "Sıfat", "Eğitimin toplumsal katkısı yadsınamaz bir gerçektir."),
                VocabItem("Öngörmek", "To foresee / anticipate", "Fiil", "Uzmanlar bu değişimi yıllar önce öngörmüştü."),
                VocabItem("Büsbütün", "Entirely / Utterly", "Zarf", "Yeni düzenleme süreci büsbütün kolaylaştırdı.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Keşke", "o", "belgeyi", "zamanında", "arşivlemiş", "olsaydık."), listOf("yazsaydık", "yarın"), "If only we had archived that document in time", "Past unreal wish uses '-miş olsaydık'."),
                SentencePattern(listOf("Kaldı", "ki", "mevcut", "veriler", "bunu", "açıkça", "kanıtlıyor."), listOf("gizliyor", "hiç"), "Moreover, existing data clearly proves this", "'Kaldı ki' adds a decisive reinforcing point.")
            )
        )
    )

    val spanishTopics: List<TopicUnitSpec> = listOf(
        TopicUnitSpec(
            idSuffix = "es_numbers",
            title = "Números y Hora",
            levelLabel = "Level A1",
            subtitle = "Counting, telling time & daily schedules",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("¿Qué hora es?", "What time is it?", "Question", "Disculpa, ¿qué hora es ahora?"),
                VocabItem("Son las tres", "It is three o'clock", "Time", "Son las tres y media de la tarde."),
                VocabItem("Mediodía", "Noon / Midday", "Noun", "Almorzamos juntos al mediodía."),
                VocabItem("Veinte minutos", "Twenty minutes", "Noun", "El autobús llega en veinte minutos."),
                VocabItem("Temprano", "Early", "Adverb", "Siempre me levanto muy temprano.")
            ),
            sentences = listOf(
                SentencePattern(listOf("La", "clase", "empieza", "a", "las", "nueve."), listOf("en", "son"), "Class begins at nine o'clock", "Use 'a las' before plural hours."),
                SentencePattern(listOf("Tengo", "tiempo", "libre", "por", "la", "tarde."), listOf("para", "mañana"), "I have free time in the afternoon", "'por la tarde' expresses time of day.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "es_family",
            title = "Familia y Amigos",
            levelLabel = "Level A1",
            subtitle = "Relatives, possessive adjectives & describing people",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("Mi hermana", "My sister", "Noun", "Mi hermana estudia medicina en Madrid."),
                VocabItem("Nuestros padres", "Our parents", "Noun", "Nuestros padres viven cerca del parque."),
                VocabItem("El abuelo", "The grandfather", "Noun", "El abuelo prepara café cada mañana."),
                VocabItem("Buen amigo", "Good friend", "Phrase", "Mateo es un muy buen amigo mío."),
                VocabItem("Simpático", "Friendly and likable", "Adjective", "Nuestro vecino nuevo es muy simpático.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Mis", "primos", "viven", "en", "Valencia."), listOf("Mi", "vive"), "My cousins live in Valencia", "Plural nouns take 'Mis' and plural verb."),
                SentencePattern(listOf("Ella", "es", "más", "alta", "que", "yo."), listOf("como", "grande"), "She is taller than I am", "Use 'más ... que' for comparisons.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "es_food",
            title = "Comida y Mercado",
            levelLabel = "Level A1+",
            subtitle = "Ordering tapas, fruit, drinks & asking prices",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("La cuenta", "The restaurant bill", "Noun", "Camarero, la cuenta por favor."),
                VocabItem("Pan fresco", "Fresh bread", "Noun", "Compramos pan fresco en la esquina."),
                VocabItem("Jugo de naranja", "Orange juice", "Noun", "Quiero un jugo de naranja natural."),
                VocabItem("¿Cuánto cuesta?", "How much does it cost?", "Question", "Perdón, ¿cuánto cuesta este libro?"),
                VocabItem("Delicioso", "Delicious", "Adjective", "Este arroz con verduras está delicioso.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Quisiera", "una", "mesa", "para", "dos."), listOf("por", "uno"), "I would like a table for two", "'Quisiera' makes requests extra polite."),
                SentencePattern(listOf("El", "té", "está", "muy", "caliente."), listOf("es", "fría"), "The tea is very hot", "Use 'estar' for food temperature states.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "es_city",
            title = "Ciudad y Transporte",
            levelLabel = "Level A1+",
            subtitle = "Subway, street corners, pharmacies & tickets",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("A la derecha", "To the right", "Direction", "Gira a la derecha en el semáforo."),
                VocabItem("Todo recto", "Straight ahead", "Direction", "Camina todo recto dos cuadras."),
                VocabItem("La estación", "The train station", "Place", "La estación central queda bastante cerca."),
                VocabItem("Billete de ida", "One-way ticket", "Travel", "Necesito un billete de ida a Toledo."),
                VocabItem("En frente de", "Across from / Facing", "Location", "El museo está en frente de la plaza.")
            ),
            sentences = listOf(
                SentencePattern(listOf("¿Dónde", "está", "la", "farmacia", "más", "cercana?"), listOf("es", "lejos"), "Where is the nearest pharmacy?", "Locations always use 'estar' in Spanish."),
                SentencePattern(listOf("Vamos", "al", "centro", "en", "metro."), listOf("por", "a"), "We are going downtown by subway", "'a + el' contracts to 'al'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "es_routine",
            title = "Rutina Diaria",
            levelLabel = "Level A2",
            subtitle = "Reflexive verbs (levantarse, ducharse) & daily habits",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("Me levanto", "I wake up / get up", "Reflexive Verb", "Los lunes me levanto a las siete."),
                VocabItem("Desayunar", "To eat breakfast", "Verb", "Suelo desayunar fruta y tostadas."),
                VocabItem("Por la noche", "At night", "Time", "Leo un capítulo por la noche."),
                VocabItem("Descansar", "To rest", "Verb", "Necesito descansar después del viaje."),
                VocabItem("Todos los días", "Every single day", "Frequency", "Practico español todos los días.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Antes", "de", "salir", "preparo", "mi", "mochila."), listOf("después", "tengo"), "Before leaving I pack my backpack", "'Antes de' takes an infinitive verb."),
                SentencePattern(listOf("Siempre", "nos", "acostamos", "antes", "de", "medianoche."), listOf("se", "duerme"), "We always go to bed before midnight", "Match reflexive 'nos' with 'nosotros'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "es_weather",
            title = "Clima y Estaciones",
            levelLabel = "Level A2",
            subtitle = "Hace frío/calor, rain & seasonal travel plans",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("Hace buen tiempo", "The weather is nice", "Weather", "Hoy hace buen tiempo para caminar."),
                VocabItem("Está lloviendo", "It is raining", "Weather", "Lleva paraguas porque está lloviendo."),
                VocabItem("Mucho viento", "Strong wind", "Weather", "En la costa hace mucho viento."),
                VocabItem("La primavera", "Springtime", "Season", "La primavera trae días más largos."),
                VocabItem("Nublado", "Cloudy", "Adjective", "El cielo amaneció bastante nublado.")
            ),
            sentences = listOf(
                SentencePattern(listOf("En", "verano", "hace", "bastante", "calor", "aquí."), listOf("tiene", "frío"), "In summer it gets quite hot here", "Weather conditions use 'hacer' + noun."),
                SentencePattern(listOf("Si", "llueve", "mañana,", "iremos", "al", "cine."), listOf("lloverá", "vamos"), "If it rains tomorrow, we will go to the cinema", "Never put future tense inside a 'si' clause.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "es_shopping",
            title = "Compras y Ropa",
            levelLabel = "Level A2",
            subtitle = "Clothing sizes, colors, trying things on & discounts",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("Probarse", "To try on clothes", "Verb", "¿Puedo probarme esta chaqueta?"),
                VocabItem("La talla", "Clothing size", "Noun", "Busco una talla mediana, por favor."),
                VocabItem("Rebajas", "Seasonal discounts / sales", "Noun", "En enero empiezan las rebajas de invierno."),
                VocabItem("Zapatos cómodos", "Comfortable shoes", "Phrase", "Para viajar prefiero zapatos cómodos."),
                VocabItem("Pagar con tarjeta", "To pay by card", "Phrase", "Prefiero pagar con tarjeta si es posible.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Esta", "camisa", "me", "queda", "perfecta."), listOf("te", "quedan"), "This shirt fits me perfectly", "'quedar' agrees with singular 'camisa'."),
                SentencePattern(listOf("¿Tienen", "este", "abrigo", "en", "verde?"), listOf("esta", "por"), "Do you have this coat in green?", "'abrigo' is masculine -> 'este'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "es_health",
            title = "Salud y Bienestar",
            levelLabel = "Level A2+",
            subtitle = "Expressing aches with 'doler', pharmacy help & fitness",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("Me duele", "It hurts me", "Verb", "Me duele un poco la garganta."),
                VocabItem("Pedir cita", "To schedule an appointment", "Phrase", "Voy a pedir cita con el dentista."),
                VocabItem("Jarabe", "Medicinal syrup", "Noun", "El médico recetó un jarabe suave."),
                VocabItem("Hacer ejercicio", "To work out", "Verb Phrase", "Hacer ejercicio mejora el ánimo."),
                VocabItem("¡Cuídate!", "Take care of yourself!", "Phrase", "Descansa bien y ¡cuídate mucho!")
            ),
            sentences = listOf(
                SentencePattern(listOf("Debes", "beber", "suficiente", "agua", "cada", "día."), listOf("bebiendo", "pocas"), "You should drink enough water each day", "Modal 'deber' + infinitive."),
                SentencePattern(listOf("Desde", "ayer", "me", "duelen", "los", "pies."), listOf("duele", "la"), "Since yesterday my feet ache", "Plural 'los pies' requires plural 'duelen'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "es_travel",
            title = "Viajes y Hoteles",
            levelLabel = "Level B1",
            subtitle = "Booking rooms, airport check-in & past trips",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("Hacer la maleta", "To pack a suitcase", "Phrase", "Todavía tengo que hacer la maleta."),
                VocabItem("Vuelo directo", "Direct flight", "Travel", "Conseguimos un vuelo directo a Sevilla."),
                VocabItem("Tarjeta de embarque", "Boarding pass", "Travel", "Muestra tu tarjeta de embarque en la puerta."),
                VocabItem("Habitación doble", "Double bedroom", "Hotel", "Reservamos una habitación doble con balcón."),
                VocabItem("Inolvidable", "Unforgettable", "Adjective", "Fue una excursión realmente inolvidable.")
            ),
            sentences = listOf(
                SentencePattern(listOf("El", "año", "pasado", "visitamos", "muchos", "pueblos."), listOf("visitaremos", "poca"), "Last year we visited many towns", "Preterite '-amos' narrates completed past."),
                SentencePattern(listOf("Cuando", "llegamos,", "el", "hotel", "estaba", "lleno."), listOf("llegábamos", "estuvo"), "When we arrived, the hotel was full", "Combine preterite event with imperfect state.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "es_work",
            title = "Trabajo y Proyectos",
            levelLabel = "Level B1",
            subtitle = "Deadlines, collaboration & polite workplace Spanish",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("Fecha límite", "Project deadline", "Business", "La fecha límite es el próximo jueves."),
                VocabItem("Enviar un informe", "To send a report", "Phrase", "Acabo de enviar un informe actualizado."),
                VocabItem("Trabajar en equipo", "To collaborate as a team", "Phrase", "Disfruto mucho trabajar en equipo."),
                VocabItem("Reunión semanal", "Weekly meeting", "Business", "La reunión semanal dura treinta minutos."),
                VocabItem("Organizarse", "To get organized", "Verb", "Es clave organizarse antes del lanzamiento.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Todavía", "no", "hemos", "terminado", "el", "diseño."), listOf("terminamos", "ha"), "We haven't finished the design yet", "Present perfect uses 'hemos + participle'."),
                SentencePattern(listOf("Te", "agradezco", "mucho", "tu", "rápida", "respuesta."), listOf("agradeces", "lento"), "I appreciate your prompt reply very much", "Feminine 'respuesta' takes 'rápida'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "es_stories",
            title = "Pretérito e Imperfecto",
            levelLabel = "Level B1+",
            subtitle = "Narrating memories vs sudden events accurately",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("De niño", "As a child", "Time", "De niño jugaba en aquella plaza."),
                VocabItem("De repente", "All of a sudden", "Adverb", "De repente empezó a sonar música."),
                VocabItem("Mientras tanto", "Meanwhile", "Connector", "Mientras tanto preparamos la cena."),
                VocabItem("Solía leer", "Used to read", "Verb", "Antes solía leer novelas históricas."),
                VocabItem("Por suerte", "Fortunately", "Phrase", "Por suerte encontramos las llaves rápido.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Mientras", "yo", "leía,", "sonó", "el", "teléfono."), listOf("leí", "sonaba"), "While I was reading, the phone rang", "Imperfect background + preterite interruption."),
                SentencePattern(listOf("Nunca", "había", "visto", "un", "paisaje", "así."), listOf("vi", "visto"), "I had never seen such a landscape", "Pluperfect uses 'había + visto'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "es_tech",
            title = "Tecnología y Redes",
            levelLabel = "Level B2",
            subtitle = "Software updates, cybersecurity & digital tools",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("Contraseña segura", "Secure password", "Tech", "Crea una contraseña segura y única."),
                VocabItem("Copia de seguridad", "Data backup", "Tech", "Haz una copia de seguridad cada semana."),
                VocabItem("Actualizar", "To update software", "Verb", "Conviene actualizar la aplicación hoy."),
                VocabItem("Fuente confiable", "Reliable source", "Media", "Verifica la noticia en una fuente confiable."),
                VocabItem("Ancho de banda", "Bandwidth", "Tech", "La videollamada necesita buen ancho de banda.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Espero", "que", "el", "sistema", "funcione", "bien."), listOf("funciona", "funcionó"), "I hope the system works well", "'Espero que...' triggers present subjunctive."),
                SentencePattern(listOf("Aunque", "sea", "tarde,", "guardaremos", "los", "datos."), listOf("es", "guardamos"), "Even if it is late, we will save the data", "Hypothetical concession takes subjunctive 'sea'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "es_culture",
            title = "Arte, Cine y Cultura",
            levelLabel = "Level B2",
            subtitle = "Reviewing films, architecture & expressive vocabulary",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("Obra maestra", "Masterpiece", "Art", "Esa pintura es una verdadera obra maestra."),
                VocabItem("El guion", "The screenplay / script", "Cinema", "El guion mantiene el suspenso hasta el final."),
                VocabItem("Conmovedor", "Moving / Touching", "Adjective", "El final de la película resultó conmovedor."),
                VocabItem("Exposición", "Art exhibition", "Culture", "Inauguraron una exposición de cerámica moderna."),
                VocabItem("Matiz", "Subtle nuance", "Noun", "Su interpretación captó cada matiz."),
            ),
            sentences = listOf(
                SentencePattern(listOf("Me", "sorprendió", "que", "llegaran", "tan", "pronto."), listOf("llegaron", "llegan"), "It surprised me that they arrived so soon", "Emotion + 'que' triggers imperfect subjunctive."),
                SentencePattern(listOf("La", "novela", "fue", "escrita", "en", "Bogotá."), listOf("escribió", "escrito"), "The novel was written in Bogotá", "Feminine passive participle agrees: 'escrita'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "es_idioms",
            title = "Modismos y Expresiones",
            levelLabel = "Level B2+",
            subtitle = "Authentic everyday idioms used across the Spanish world",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("Tomar el pelo", "To pull someone's leg / tease", "Idiom", "¿En serio ganaste o me tomas el pelo?"),
                VocabItem("Estar en las nubes", "To daydream / be distracted", "Idiom", "Hoy pareces estar en las nubes."),
                VocabItem("Costar un ojo", "To cost an arm and a leg", "Idiom", "Reparar ese reloj antiguo cuesta un ojo."),
                VocabItem("Echar una mano", "To lend a helping hand", "Idiom", "¿Puedes echarme una mano con estas cajas?"),
                VocabItem("No tener desperdicio", "To be completely worthwhile", "Idiom", "Su charla entera no tuvo desperdicio.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Si", "tuviera", "tiempo,", "te", "echaría", "una", "mano."), listOf("tengo", "echo"), "If I had time, I would lend you a hand", "2nd conditional pairs imperfect subjunctive + conditional."),
                SentencePattern(listOf("Más", "vale", "tarde", "que", "nunca,", "amigo."), listOf("mejor", "siempre"), "Better late than never, my friend", "Common proverb using 'Más vale...'")
            )
        ),
        TopicUnitSpec(
            idSuffix = "es_debate",
            title = "Ensayo y Argumentación",
            levelLabel = "Level C1",
            subtitle = "Formal connectors, concessions & nuanced reasoning",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("No obstante", "Nevertheless / However", "Connector", "No obstante, conviene revisar los márgenes."),
                VocabItem("A pesar de", "In spite of", "Preposition", "A pesar de la lluvia, el festival siguió."),
                VocabItem("Respaldar", "To back up / support", "Verb", "Dos estudios independientes respaldan la tesis."),
                VocabItem("Imprescindible", "Indispensable / Crucial", "Adjective", "La transparencia es imprescindible hoy."),
                VocabItem("Conllevar", "To entail / involve", "Verb", "Cada reforma suele conllevar retos iniciales.")
            ),
            sentences = listOf(
                SentencePattern(listOf("De", "haberlo", "sabido,", "habríamos", "actuado", "antes."), listOf("habíamos", "actuamos"), "Had we known it, we would have acted sooner", "'De + infinitive compuesto' forms formal 3rd conditional."),
                SentencePattern(listOf("Conviene", "que", "analicemos", "todas", "las", "alternativas."), listOf("analizamos", "todo"), "It is advisable that we analyze all options", "'Conviene que...' selects subjunctive mood.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "es_mastery",
            title = "Maestría y Registro C2",
            levelLabel = "Level C2",
            subtitle = "Literary syntax, rare connectors & precision vocabulary",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("Ineludible", "Unavoidable / Inescapable", "Adjective", "El debate ético se volvió ineludible."),
                VocabItem("Pormenorizado", "Detailed and thorough", "Adjective", "Presentaron un análisis pormenorizado."),
                VocabItem("Aun cuando", "Even when / Even though", "Connector", "Aun cuando dudaron, mantuvieron el rumbo."),
                VocabItem("Sobriedad", "Restraint and elegance of style", "Noun", "Escribió con admirable sobriedad y rigor."),
                VocabItem("Dilucidar", "To clarify / elucidate", "Verb", "Faltan pruebas para dilucidar el origen.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Sea", "como", "fuere,", "debemos", "cumplir", "el", "plazo."), listOf("Es", "fue"), "Be that as it may, we must meet the deadline", "'Sea como fuere' uses literary future subjunctive."),
                SentencePattern(listOf("Lejos", "de", "disminuir,", "el", "interés", "siguió", "creciendo."), listOf("cerca", "creció"), "Far from diminishing, interest kept growing", "'Lejos de + infinitive' highlights strong contrast.")
            )
        )
    )

    val frenchTopics: List<TopicUnitSpec> = listOf(
        TopicUnitSpec(
            idSuffix = "fr_numbers",
            title = "Nombres et Heure",
            levelLabel = "Level A1",
            subtitle = "Telling time, numbers & polite daily appointments",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("Quelle heure est-il ?", "What time is it?", "Question", "Pardon, quelle heure est-il ?"),
                VocabItem("Il est midi", "It is noon", "Time", "Il est midi et quart maintenant."),
                VocabItem("Trente minutes", "Thirty minutes", "Time", "Le train part dans trente minutes."),
                VocabItem("Tôt le matin", "Early in the morning", "Adverb", "J'aime courir tôt le matin."),
                VocabItem("À bientôt", "See you soon", "Farewell", "Merci encore et à bientôt !")
            ),
            sentences = listOf(
                SentencePattern(listOf("Le", "musée", "ouvre", "à", "dix", "heures."), listOf("en", "ouvert"), "The museum opens at ten o'clock", "Use 'à' before clock hours."),
                SentencePattern(listOf("Nous", "sommes", "prêts", "pour", "partir."), listOf("avons", "prêt"), "We are ready to leave", "Plural 'nous' takes 'sommes' + plural adjective.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "fr_family",
            title = "Famille et Proches",
            levelLabel = "Level A1",
            subtitle = "Family members, possessive determiners & introductions",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("Ma sœur", "My sister", "Noun", "Ma sœur habite près de Lyon."),
                VocabItem("Mon frère", "My brother", "Noun", "Mon frère joue du piano."),
                VocabItem("Nos parents", "Our parents", "Noun", "Nos parents préparent un dîner."),
                VocabItem("Sympathique", "Warm and friendly", "Adjective", "Notre voisin est vraiment sympathique."),
                VocabItem("Ensemble", "Together", "Adverb", "Nous voyageons souvent ensemble.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Mes", "cousins", "habitent", "à", "Marseille."), listOf("Mon", "habite"), "My cousins live in Marseille", "Plural nouns take 'Mes'."),
                SentencePattern(listOf("Voici", "notre", "nouvelle", "maison", "bleue."), listOf("nouveau", "bleus"), "Here is our new blue house", "'maison' is feminine: 'nouvelle', 'bleue'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "fr_food",
            title = "Boulangerie et Café",
            levelLabel = "Level A1+",
            subtitle = "Ordering croissants, tea & polite café French",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("L'addition", "The bill / check", "Noun", "Excusez-moi, l'addition s'il vous plaît."),
                VocabItem("Un café crème", "Coffee with steamed milk", "Drink", "Je vais prendre un café crème."),
                VocabItem("Du pain frais", "Some fresh bread", "Food", "J'achète du pain frais chaque matin."),
                VocabItem("Combien ça coûte ?", "How much does this cost?", "Question", "Pardon, combien ça coûte ?"),
                VocabItem("C'est délicieux", "It is delicious", "Phrase", "Cette tarte aux pommes est délicieuse !")
            ),
            sentences = listOf(
                SentencePattern(listOf("Je", "voudrais", "deux", "croissants", "chauds."), listOf("veux", "chaud"), "I would like two warm croissants", "'Je voudrais' is the polite French order."),
                SentencePattern(listOf("Nous", "prenons", "souvent", "du", "thé", "vert."), listOf("boire", "des"), "We often drink green tea", "Use partitive 'du' with uncountable masculine nouns.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "fr_city",
            title = "Ville et Directions",
            levelLabel = "Level A1+",
            subtitle = "Subway lines, street turns & asking your way",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("Tout droit", "Straight ahead", "Direction", "Continuez tout droit jusqu'au pont."),
                VocabItem("À gauche", "To the left", "Direction", "Tournez à gauche après la poste."),
                VocabItem("La gare", "The train station", "Place", "La gare est juste en face."),
                VocabItem("Un billet aller-retour", "A round-trip ticket", "Travel", "Je voudrais un billet aller-retour pour Nice."),
                VocabItem("Tout près", "Very nearby", "Location", "La librairie se trouve tout près d'ici.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Où", "se", "trouve", "la", "pharmacie", "la", "plus", "proche ?"), listOf("trouvent", "le"), "Where is the nearest pharmacy?", "'se trouver' locates places naturally."),
                SentencePattern(listOf("Prenez", "la", "deuxième", "rue", "à", "droite."), listOf("Prendre", "en"), "Take the second street on the right", "Imperative polite form uses '-ez'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "fr_routine",
            title = "Vie Quotidienne",
            levelLabel = "Level A2",
            subtitle = "Pronominal verbs & everyday morning-to-night habits",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("Je me réveille", "I wake up", "Pronominal Verb", "Je me réveille à sept heures précises."),
                VocabItem("Prendre le petit-déjeuner", "To have breakfast", "Verb Phrase", "Nous aimons prendre le petit-déjeuner tôt."),
                VocabItem("Faire une promenade", "To go for a walk", "Verb Phrase", "Le soir, je vais faire une promenade."),
                VocabItem("Se reposer", "To rest", "Verb", "Le dimanche sert à se reposer."),
                VocabItem("D'habitude", "Usually", "Adverb", "D'habitude, je lis avant de dormir.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Avant", "de", "partir,", "je", "ferme", "les", "fenêtres."), listOf("après", "fermé"), "Before leaving, I close the windows", "'Avant de' takes a bare infinitive."),
                SentencePattern(listOf("Ils", "se", "dépêchent", "pour", "attraper", "le", "bus."), listOf("me", "attrape"), "They hurry to catch the bus", "Plural pronoun 'Ils' takes 'se'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "fr_weather",
            title = "Météo et Saisons",
            levelLabel = "Level A2",
            subtitle = "Il fait beau, rain, snow & weekend forecasts",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("Il fait beau", "The weather is lovely", "Weather", "Aujourd'hui il fait beau et doux."),
                VocabItem("Il pleut", "It is raining", "Weather", "Prends ton parapluie, il pleut fort."),
                VocabItem("En automne", "In autumn", "Season", "En automne, les feuilles deviennent dorées."),
                VocabItem("Le ciel bleu", "The blue sky", "Weather", "Le ciel bleu annonce une belle journée."),
                VocabItem("Du vent", "Windy conditions", "Weather", "Il y a beaucoup de vent au sommet.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Demain,", "il", "fera", "plus", "frais", "qu'aujourd'hui."), listOf("fait", "chaude"), "Tomorrow it will be cooler than today", "Future of 'faire' is 'fera'."),
                SentencePattern(listOf("S'il", "neige", "samedi,", "nous", "resterons", "au", "chaud."), listOf("neigera", "restons"), "If it snows Saturday, we will stay warm", "Use present after 'si' with future result.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "fr_shopping",
            title = "Boutiques et Mode",
            levelLabel = "Level A2",
            subtitle = "Clothing sizes, fabrics, sales & polite returns",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("Essayer", "To try on", "Verb", "Est-ce que je peux essayer ce manteau ?"),
                VocabItem("La taille", "Garment size", "Noun", "Avez-vous la taille au-dessus ?"),
                VocabItem("Les soldes", "Seasonal sales", "Noun", "Les soldes d'été commencent mercredi."),
                VocabItem("En coton", "Made of cotton", "Material", "Je préfère cette chemise en coton."),
                VocabItem("Le reçu", "The store receipt", "Noun", "Gardez bien le reçu pour tout échange.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Cette", "veste", "vous", "va", "très", "bien."), listOf("allez", "bon"), "This jacket suits you very well", "'aller bien à' means to suit well."),
                SentencePattern(listOf("Je", "règle", "par", "carte", "sans", "contact."), listOf("avec", "cartes"), "I am paying by contactless card", "Use 'par carte' for card payments.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "fr_health",
            title = "Santé et Bien-être",
            levelLabel = "Level A2+",
            subtitle = "Pharmacy visits, symptoms & healthy habits",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("Un rendez-vous", "An appointment", "Noun", "J'ai pris un rendez-vous chez le médecin."),
                VocabItem("Mal à la tête", "A headache", "Symptom", "J'ai un peu mal à la tête depuis midi."),
                VocabItem("Boire de l'eau", "To drink water", "Habit", "Pensez à boire de l'eau régulièrement."),
                VocabItem("Bon rétablissement", "Get well soon", "Wish", "Repose-toi bien et bon rétablissement !"),
                VocabItem("Faire du sport", "To play sports / exercise", "Habit", "Nous aimons faire du sport en plein air.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Tu", "devrais", "dormir", "au", "moins", "huit", "heures."), listOf("dois", "dors"), "You ought to sleep at least eight hours", "Conditional 'devrais' gives gentle advice."),
                SentencePattern(listOf("Depuis", "hier,", "je", "me", "sens", "beaucoup", "mieux."), listOf("sent", "bon"), "Since yesterday I feel much better", "'mieux' is the adverbial comparative of 'bien'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "fr_travel",
            title = "Voyages et Découvertes",
            levelLabel = "Level B1",
            subtitle = "Reservations, trains, itineraries & past travels",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("Faire la valise", "To pack the suitcase", "Phrase", "Il me reste à faire la valise."),
                VocabItem("Vol direct", "Nonstop flight", "Travel", "Ce vol direct dure deux heures."),
                VocabItem("Carte d'embarquement", "Boarding pass", "Travel", "Présentez votre carte d'embarquement ici."),
                VocabItem("Séjour agréable", "Pleasant stay", "Hotel", "Nous vous souhaitons un séjour agréable."),
                VocabItem("Inoubliable", "Unforgettable", "Adjective", "Ce voyage en Bretagne était inoubliable.")
            ),
            sentences = listOf(
                SentencePattern(listOf("L'été", "dernier,", "nous", "sommes", "allés", "à", "Annecy."), listOf("avons", "allé"), "Last summer we went to Annecy", "'aller' forms passé composé with 'être'."),
                SentencePattern(listOf("Quand", "nous", "sommes", "arrivés,", "il", "faisait", "nuit."), listOf("faisons", "a"), "When we arrived, it was dark", "Combine passé composé + imparfait description.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "fr_work",
            title = "Travail et Carrière",
            levelLabel = "Level B1",
            subtitle = "Presentations, deadlines & teamwork expressions",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("Date limite", "Deadline", "Business", "La date limite approche rapidement."),
                VocabItem("Travail d'équipe", "Teamwork", "Business", "Ce succès vient d'un vrai travail d'équipe."),
                VocabItem("Rédiger un rapport", "To draft a report", "Verb Phrase", "Je dois rédiger un rapport détaillé."),
                VocabItem("Réunion", "Team meeting", "Business", "La réunion commence dans cinq minutes."),
                VocabItem("Compétence", "Professional skill", "Business", "Chaque langue ajoute une compétence utile.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Nous", "venons", "de", "terminer", "la", "présentation."), listOf("allons", "terminé"), "We have just finished the presentation", "'venir de + infinitive' expresses recent past."),
                SentencePattern(listOf("Merci", "de", "m'envoyer", "le", "dossier", "avant", "jeudi."), listOf("pour", "envoyé"), "Thank you for sending me the file before Thursday", "Formal email: 'Merci de + infinitive'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "fr_past",
            title = "Récits au Passé",
            levelLabel = "Level B1+",
            subtitle = "Passé composé, imparfait & sequence connectors",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("Autrefois", "In the past / Formerly", "Adverb", "Autrefois, ce quartier abritait des ateliers."),
                VocabItem("Tout à coup", "Suddenly", "Adverb", "Tout à coup, la lumière s'est rallumée."),
                VocabItem("Pendant que", "While", "Connector", "Pendant que je lisais, le chat dormait."),
                VocabItem("Heureusement", "Fortunately", "Adverb", "Heureusement, personne n'a raté le train."),
                VocabItem("Souvenir", "Memory", "Noun", "C'est un souvenir très précieux pour moi.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Elle", "avait", "déjà", "lu", "tout", "le", "chapitre."), listOf("a", "lisait"), "She had already read the whole chapter", "Plus-que-parfait: 'avait + lu'."),
                SentencePattern(listOf("Pendant", "qu'il", "cuisinait,", "j'ai", "mis", "la", "table."), listOf("cuisine", "mettais"), "While he cooked, I set the table", "Ongoing imperfect background + completed action.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "fr_tech",
            title = "Numérique et Science",
            levelLabel = "Level B2",
            subtitle = "Privacy, updates, reliable sources & innovation",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("Mot de passe", "Password", "Tech", "Choisissez un mot de passe robuste."),
                VocabItem("Sauvegarde", "Data backup", "Tech", "Faites une sauvegarde automatique chaque soir."),
                VocabItem("Mise à jour", "Software update", "Tech", "Cette mise à jour corrige deux failles."),
                VocabItem("Source fiable", "Reliable source", "Media", "Croisez les faits avec une source fiable."),
                VocabItem("Chercheur", "Research scientist", "Science", "Chaque chercheur vérifie ses mesures.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Il", "faut", "que", "nous", "protégions", "nos", "données."), listOf("protégeons", "protéger"), "We must protect our data", "'Il faut que...' requires subjunctive."),
                SentencePattern(listOf("Bien", "qu'il", "soit", "rapide,", "l'outil", "reste", "précis."), listOf("est", "sera"), "Although it is fast, the tool stays accurate", "'Bien que' takes the subjunctive 'soit'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "fr_culture",
            title = "Cinéma, Arts et Lettres",
            levelLabel = "Level B2",
            subtitle = "Film reviews, nuances & expressing aesthetic opinions",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("Chef-d'œuvre", "Masterpiece", "Art", "Ce film muet demeure un chef-d'œuvre."),
                VocabItem("Émouvant", "Emotionally moving", "Adjective", "Son discours final était très émouvant."),
                VocabItem("Le scénario", "The screenplay", "Cinema", "Le scénario évite les clichés faciles."),
                VocabItem("Exposition", "Museum exhibition", "Culture", "L'exposition attire des visiteurs du monde entier."),
                VocabItem("Subtilité", "Subtlety", "Noun", "J'admire la subtilité de ses dialogues.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Je", "doute", "qu'il", "ait", "vu", "la", "fin."), listOf("a", "voyait"), "I doubt that he saw the ending", "'Douter que' triggers past subjunctive."),
                SentencePattern(listOf("Ce", "roman", "a", "été", "traduit", "en", "turc."), listOf("est", "traduire"), "This novel has been translated into Turkish", "Passive uses 'avoir + été + participle'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "fr_idioms",
            title = "Expressions Françaises",
            levelLabel = "Level B2+",
            subtitle = "Colorful everyday French idioms & hypothetical speech",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("Coup de main", "Helping hand", "Idiom", "Tu peux me donner un coup de main ?"),
                VocabItem("Avoir le trac", "To have stage fright", "Idiom", "J'ai toujours le trac avant de parler."),
                VocabItem("Tomber à pic", "To arrive at the perfect time", "Idiom", "Ton appel tombe vraiment à pic !"),
                VocabItem("Coûter cher", "To be pricey", "Phrase", "Réparer ce vélo risque de coûter cher."),
                VocabItem("Ça vaut le coup", "It is worth the effort", "Idiom", "Monte jusqu'au belvédère, ça vaut le coup !")
            ),
            sentences = listOf(
                SentencePattern(listOf("Si", "j'avais", "su,", "je", "serais", "venu", "plus", "tôt."), listOf("ai", "venais"), "If I had known, I would have come earlier", "3rd conditional: plus-que-parfait + conditionnel passé."),
                SentencePattern(listOf("Mieux", "vaut", "prévenir", "que", "guérir,", "dit-on."), listOf("meilleur", "pour"), "Prevention is better than cure, they say", "Classic proverb: 'Mieux vaut...'")
            )
        ),
        TopicUnitSpec(
            idSuffix = "fr_debate",
            title = "Synthèse et Débat",
            levelLabel = "Level C1",
            subtitle = "Structured persuasion, formal concession & academic style",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("Néanmoins", "Nevertheless / Nonetheless", "Connector", "L'étude est brève ; néanmoins, elle éclaire le sujet."),
                VocabItem("En revanche", "On the other hand", "Connector", "Les coûts fixes baissent ; en revanche, la demande monte."),
                VocabItem("Corroborer", "To corroborate", "Verb", "Ces archives viennent corroborer son récit."),
                VocabItem("Incontournable", "Essential / Unavoidable", "Adjective", "C'est une référence incontournable aujourd'hui."),
                VocabItem("Nuancer", "To qualify / add nuance", "Verb", "Il convient de nuancer cette conclusion.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Toujours", "est-il", "que", "la", "preuve", "manque."), listOf("il", "manquent"), "Be that as it may, proof is missing", "'Toujours est-il que' introduces a crisp conclusion."),
                SentencePattern(listOf("Quoi", "qu'il", "en", "soit,", "nous", "maintenons", "le", "cap."), listOf("est", "maintenir"), "Whatever the case, we stay the course", "'Quoi qu'il en soit' uses subjunctive 'soit'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "fr_mastery",
            title = "Style Littéraire C2",
            levelLabel = "Level C2",
            subtitle = "Literary inversions, formal subjunctive & lexical elegance",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("Sans ambages", "Bluntly / Straightforwardly", "Idiom", "Elle exposa son verdict sans ambages."),
                VocabItem("Éphémère", "Ephemeral / Short-lived", "Adjective", "Le succès médiatique reste souvent éphémère."),
                VocabItem("À l'instar de", "Just like / Following the model of", "Preposition", "À l'instar des anciens maîtres, il travaille lentement."),
                VocabItem("Démentir", "To refute / deny formally", "Verb", "Les chiffres officiels semblent démentir cette rumeur."),
                VocabItem("Perspicacité", "Acumen / Keen insight", "Noun", "Son analyse témoigne d'une rare perspicacité.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Fût-ce", "au", "prix", "d'un", "effort,", "agissons."), listOf("Est-ce", "agir"), "Even at the cost of effort, let us act", "'Fût-ce' is the literary imperfect subjunctive inversion."),
                SentencePattern(listOf("Loin", "de", "s'essouffler,", "le", "projet", "gagne", "en", "ampleur."), listOf("près", "perdre"), "Far from running out of steam, the project gains scope", "'Loin de + infinitive' highlights vivid contrast.")
            )
        )
    )
}
