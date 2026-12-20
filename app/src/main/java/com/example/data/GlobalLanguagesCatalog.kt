package com.example.data

enum class LanguageRegion(
    val labelTr: String,
    val labelEn: String
) {
    ALL("Tümü", "All"),
    EUROPE("Avrupa", "Europe"),
    ASIA("Asya", "Asia"),
    MIDDLE_EAST_AFRICA("Orta Doğu & Afrika", "MENA & Africa"),
    AMERICAS_GLOBAL("Diğer", "Global")
}

data class CourseMeta(
    val languageCode: String,
    val languageName: String,
    val nativeName: String,
    val badgeLabel: String,
    val flagEmoji: String,
    val region: LanguageRegion,
    val bcp47Locale: String,
    val estimatedUnits: Int,
    val estimatedStages: Int
)

private data class GlobalLanguageSeed(
    val meta: CourseMeta,
    val hello: String,
    val goodMorning: String,
    val thankYou: String,
    val please: String,
    val yes: String,
    val no: String,
    val water: String,
    val coffee: String,
    val friend: String,
    val house: String,
    val book: String,
    val food: String,
    val help: String,
    val love: String,
    val goodNight: String,
    val goodbye: String,
    val today: String,
    val music: String,
    val morningSentence: String,
    val thanksSentence: String,
    val coffeeSentence: String,
    val friendSentence: String
)

/**
 * 40 additional real world languages (plus 7 core courses = 47 languages total).
 * Each language generates 120 themed units × 10 stages = 1,200 unique levels on demand,
 * keeping startup instant and memory bounded via CourseRegistry's LRU cache.
 */
object GlobalLanguagesCatalog {

    const val GLOBAL_CORE_UNITS = 8
    const val GLOBAL_MASTERY_UNITS = 112 // (8 + 112) * 10 = 1,200 levels per language
    const val GLOBAL_TOTAL_UNITS = GLOBAL_CORE_UNITS + GLOBAL_MASTERY_UNITS
    const val GLOBAL_TOTAL_STAGES = GLOBAL_TOTAL_UNITS * 10

    val coreMetas: List<CourseMeta> = listOf(
        CourseMeta("en", "English", "English", "EN", "\uD83C\uDDFA\uD83C\uDDF8", LanguageRegion.EUROPE, "en-US", 130, 1258),
        CourseMeta("tr", "Turkish", "Türkçe", "TR", "\uD83C\uDDF9\uD83C\uDDF7", LanguageRegion.MIDDLE_EAST_AFRICA, "tr-TR", 127, 1244),
        CourseMeta("es", "Spanish", "Español", "ES", "\uD83C\uDDEA\uD83C\uDDF8", LanguageRegion.EUROPE, "es-ES", 125, 1242),
        CourseMeta("fr", "French", "Français", "FR", "\uD83C\uDDEB\uD83C\uDDF7", LanguageRegion.EUROPE, "fr-FR", 125, 1241),
        CourseMeta("de", "German", "Deutsch", "DE", "\uD83C\uDDE9\uD83C\uDDEA", LanguageRegion.EUROPE, "de-DE", 125, 1241),
        CourseMeta("ar", "Arabic", "العربية", "AR", "\uD83C\uDDF8\uD83C\uDDE6", LanguageRegion.MIDDLE_EAST_AFRICA, "ar-SA", 125, 1241),
        CourseMeta("ja", "Japanese", "日本語", "JA", "\uD83C\uDDEF\uD83C\uDDF5", LanguageRegion.ASIA, "ja-JP", 125, 1241)
    )

    private val seeds: List<GlobalLanguageSeed> = listOf(
        // EUROPE (20)
        seed("it", "Italian", "Italiano", "IT", "\uD83C\uDDEE\uD83C\uDDF9", LanguageRegion.EUROPE, "it-IT",
            "Ciao", "Buongiorno", "Grazie", "Per favore", "Sì", "No", "Acqua", "Caffè", "Amico", "Casa", "Libro", "Cibo", "Aiuto", "Amore", "Buonanotte", "Arrivederci", "Oggi", "Musica",
            "Buongiorno come stai oggi", "Grazie mille per tutto", "Un caffè per favore", "Il mio amico è qui"),
        seed("pt", "Portuguese", "Português", "PT", "\uD83C\uDDE7\uD83C\uDDF7", LanguageRegion.AMERICAS_GLOBAL, "pt-BR",
            "Olá", "Bom dia", "Obrigado", "Por favor", "Sim", "Não", "Água", "Café", "Amigo", "Casa", "Livro", "Comida", "Ajuda", "Amor", "Boa noite", "Tchau", "Hoje", "Música",
            "Bom dia tudo bem hoje", "Muito obrigado pela ajuda", "Um café por favor", "Meu amigo está aqui"),
        seed("ru", "Russian", "Русский", "RU", "\uD83C\uDDF7\uD83C\uDDFA", LanguageRegion.EUROPE, "ru-RU",
            "Привет", "Доброе утро", "Спасибо", "Пожалуйста", "Да", "Нет", "Вода", "Кофе", "Друг", "Дом", "Книга", "Еда", "Помощь", "Любовь", "Спокойной ночи", "Пока", "Сегодня", "Музыка",
            "Доброе утро как дела", "Спасибо большое за помощь", "Один кофе пожалуйста", "Мой друг дома"),
        seed("nl", "Dutch", "Nederlands", "NL", "\uD83C\uDDF3\uD83C\uDDF1", LanguageRegion.EUROPE, "nl-NL",
            "Hallo", "Goedemorgen", "Dank je", "Alsjeblieft", "Ja", "Nee", "Water", "Koffie", "Vriend", "Huis", "Boek", "Eten", "Hulp", "Liefde", "Welterusten", "Tot ziens", "Vandaag", "Muziek",
            "Goedemorgen hoe gaat het", "Dank je voor alles", "Een koffie alsjeblieft", "Mijn vriend is thuis"),
        seed("pl", "Polish", "Polski", "PL", "\uD83C\uDDF5\uD83C\uDDF1", LanguageRegion.EUROPE, "pl-PL",
            "Cześć", "Dzień dobry", "Dziękuję", "Proszę", "Tak", "Nie", "Woda", "Kawa", "Przyjaciel", "Dom", "Książka", "Jedzenie", "Pomoc", "Miłość", "Dobranoc", "Do widzenia", "Dzisiaj", "Muzyka",
            "Dzień dobry jak się masz", "Bardzo dziękuję za pomoc", "Jedną kawę proszę", "Mój przyjaciel jest tutaj"),
        seed("el", "Greek", "Ελληνικά", "EL", "\uD83C\uDDEC\uD83C\uDDF7", LanguageRegion.EUROPE, "el-GR",
            "Γεια σου", "Καλημέρα", "Ευχαριστώ", "Παρακαλώ", "Ναι", "Όχι", "Νερό", "Καφές", "Φίλος", "Σπίτι", "Βιβλίο", "Φαγητό", "Βοήθεια", "Αγάπη", "Καληνύχτα", "Αντίο", "Σήμερα", "Μουσική",
            "Καλημέρα τι κάνεις σήμερα", "Ευχαριστώ πολύ φίλε", "Έναν καφέ παρακαλώ", "Ο φίλος μου είναι εδώ"),
        seed("sv", "Swedish", "Svenska", "SV", "\uD83C\uDDF8\uD83C\uDDEA", LanguageRegion.EUROPE, "sv-SE",
            "Hej", "God morgon", "Tack", "Snälla", "Ja", "Nej", "Vatten", "Kaffe", "Vän", "Hus", "Bok", "Mat", "Hjälp", "Kärlek", "God natt", "Hej då", "Idag", "Musik",
            "God morgon hur mår du", "Tack så mycket idag", "En kaffe tack", "Min vän är här"),
        seed("no", "Norwegian", "Norsk", "NO", "\uD83C\uDDF3\uD83C\uDDF4", LanguageRegion.EUROPE, "nb-NO",
            "Hei", "God morgen", "Takk", "Vær så snill", "Ja", "Nei", "Vann", "Kaffe", "Venn", "Hus", "Bok", "Mat", "Hjelp", "Kjærlighet", "God natt", "Ha det", "I dag", "Musikk",
            "God morgen hvordan går det", "Tusen takk for hjelpen", "En kaffe takk", "Min venn er her"),
        seed("da", "Danish", "Dansk", "DA", "\uD83C\uDDE9\uD83C\uDDF0", LanguageRegion.EUROPE, "da-DK",
            "Hej", "Godmorgen", "Tak", "Vær så venlig", "Ja", "Nej", "Vand", "Kaffe", "Ven", "Hus", "Bog", "Mad", "Hjælp", "Kærlighed", "Godnat", "Farvel", "I dag", "Musik",
            "Godmorgen hvordan har du det", "Mange tak for i dag", "En kaffe tak", "Min ven er her"),
        seed("fi", "Finnish", "Suomi", "FI", "\uD83C\uDDEB\uD83C\uDDEE", LanguageRegion.EUROPE, "fi-FI",
            "Hei", "Hyvää huomenta", "Kiitos", "Ole hyvä", "Kyllä", "Ei", "Vesi", "Kahvi", "Ystävä", "Talo", "Kirja", "Ruoka", "Apua", "Rakkaus", "Hyvää yötä", "Näkemiin", "Tänään", "Musiikki",
            "Hyvää huomenta mitä kuuluu", "Kiitos paljon avusta", "Yksi kahvi kiitos", "Ystäväni on täällä"),
        seed("cs", "Czech", "Čeština", "CS", "\uD83C\uDDE8\uD83C\uDDFF", LanguageRegion.EUROPE, "cs-CZ",
            "Ahoj", "Dobré ráno", "Děkuji", "Prosím", "Ano", "Ne", "Voda", "Káva", "Kamarád", "Dům", "Kniha", "Jídlo", "Pomoc", "Láska", "Dobrou noc", "Na shledanou", "Dnes", "Hudba",
            "Dobré ráno jak se máš", "Děkuji moc za pomoc", "Jednu kávu prosím", "Můj kamarád je tady"),
        seed("hu", "Hungarian", "Magyar", "HU", "\uD83C\uDDED\uD83C\uDDFA", LanguageRegion.EUROPE, "hu-HU",
            "Szia", "Jó reggelt", "Köszönöm", "Kérem", "Igen", "Nem", "Víz", "Kávé", "Barát", "Ház", "Könyv", "Étel", "Segítség", "Szerelem", "Jó éjszakát", "Viszlát", "Ma", "Zene",
            "Jó reggelt hogy vagy ma", "Köszönöm szépen a segítséget", "Egy kávét kérek", "A barátom itt van"),
        seed("ro", "Romanian", "Română", "RO", "\uD83C\uDDF7\uD83C\uDDF4", LanguageRegion.EUROPE, "ro-RO",
            "Salut", "Bună dimineața", "Mulțumesc", "Te rog", "Da", "Nu", "Apă", "Cafea", "Prieten", "Casă", "Carte", "Mâncare", "Ajutor", "Dragoste", "Noapte bună", "La revedere", "Astăzi", "Muzică",
            "Bună dimineața ce faci azi", "Mulțumesc mult pentru ajutor", "O cafea te rog", "Prietenul meu este aici"),
        seed("uk", "Ukrainian", "Українська", "UK", "\uD83C\uDDFA\uD83C\uDDE6", LanguageRegion.EUROPE, "uk-UA",
            "Привіт", "Доброго ранку", "Дякую", "Будь ласка", "Так", "Ні", "Вода", "Кава", "Друг", "Дім", "Книга", "Їжа", "Допомога", "Любов", "На добраніч", "Бувай", "Сьогодні", "Музика",
            "Доброго ранку як справи", "Щиро дякую за допомогу", "Одну каву будь ласка", "Мій друг тут"),
        seed("hr", "Croatian", "Hrvatski", "HR", "\uD83C\uDDED\uD83C\uDDF7", LanguageRegion.EUROPE, "hr-HR",
            "Bok", "Dobro jutro", "Hvala", "Molim", "Da", "Ne", "Voda", "Kava", "Prijatelj", "Kuća", "Knjiga", "Hrana", "Pomoć", "Ljubav", "Laku noć", "Doviđenja", "Danas", "Glazba",
            "Dobro jutro kako si danas", "Hvala puno na pomoći", "Jednu kavu molim", "Moj prijatelj je ovdje"),
        seed("bg", "Bulgarian", "Български", "BG", "\uD83C\uDDE7\uD83C\uDDEC", LanguageRegion.EUROPE, "bg-BG",
            "Здравей", "Добро утро", "Благодаря", "Моля", "Да", "Не", "Вода", "Кафе", "Приятел", "Къща", "Книга", "Храна", "Помощ", "Любов", "Лека нощ", "Довиждане", "Днес", "Музика",
            "Добро утро как си днес", "Благодаря много за помощта", "Едно кафе моля", "Моят приятел е тук"),
        seed("sk", "Slovak", "Slovenčina", "SK", "\uD83C\uDDF8\uD83C\uDDF0", LanguageRegion.EUROPE, "sk-SK",
            "Ahoj", "Dobré ráno", "Ďakujem", "Prosím", "Áno", "Nie", "Voda", "Káva", "Priateľ", "Dom", "Kniha", "Jedlo", "Pomoc", "Láska", "Dobrú noc", "Dovidenia", "Dnes", "Hudba",
            "Dobré ráno ako sa máš", "Ďakujem veľmi pekne", "Jednu kávu prosím", "Môj priateľ je tu"),
        seed("ca", "Catalan", "Català", "CA", "\uD83C\uDDEA\uD83C\uDDF8", LanguageRegion.EUROPE, "ca-ES",
            "Hola", "Bon dia", "Gràcies", "Si us plau", "Sí", "No", "Aigua", "Cafè", "Amic", "Casa", "Llibre", "Menjar", "Ajuda", "Amor", "Bona nit", "Adéu", "Avui", "Música",
            "Bon dia com estàs avui", "Moltes gràcies per tot", "Un cafè si us plau", "El meu amic és aquí"),
        seed("sr", "Serbian", "Srpski", "SR", "\uD83C\uDDF7\uD83C\uDDF8", LanguageRegion.EUROPE, "sr-RS",
            "Zdravo", "Dobro jutro", "Hvala", "Molim", "Da", "Ne", "Voda", "Kafa", "Prijatelj", "Kuća", "Knjiga", "Hrana", "Pomoć", "Ljubav", "Laku noć", "Doviđenja", "Danas", "Muzika",
            "Dobro jutro kako si danas", "Hvala mnogo prijatelju", "Jednu kafu molim", "Moj prijatelj je ovde"),
        seed("is", "Icelandic", "Íslenska", "IS", "\uD83C\uDDEE\uD83C\uDDF8", LanguageRegion.EUROPE, "is-IS",
            "Halló", "Góðan dag", "Takk", "Vinsamlegast", "Já", "Nei", "Vatn", "Kaffi", "Vinur", "Hús", "Bók", "Matur", "Hjálp", "Ást", "Góða nótt", "Bless", "Í dag", "Tónlist",
            "Góðan dag hvernig hefurðu það", "Takk kærlega fyrir hjálpina", "Eitt kaffi takk", "Vinur minn er hér"),

        // ASIA (11)
        seed("ko", "Korean", "한국어", "KO", "\uD83C\uDDF0\uD83C\uDDF7", LanguageRegion.ASIA, "ko-KR",
            "안녕하세요", "좋은 아침", "감사합니다", "부탁해요", "네", "아니요", "물", "커피", "친구", "집", "책", "음식", "도움", "사랑", "잘 자요", "안녕히 가세요", "오늘", "음악",
            "좋은 아침 잘 지내요", "정말 감사합니다", "커피 한 잔 주세요", "제 친구가 여기 있어요"),
        seed("zh", "Chinese", "中文", "ZH", "\uD83C\uDDE8\uD83C\uDDF3", LanguageRegion.ASIA, "zh-CN",
            "你好", "早上好", "谢谢", "请", "是", "不", "水", "咖啡", "朋友", "家", "书", "食物", "帮助", "爱", "晚安", "再见", "今天", "音乐",
            "早上好 你好吗", "非常感谢你的帮助", "请给我一杯咖啡", "我的朋友在这里"),
        seed("hi", "Hindi", "हिन्दी", "HI", "\uD83C\uDDEE\uD83C\uDDF3", LanguageRegion.ASIA, "hi-IN",
            "नमस्ते", "सुप्रभात", "धन्यवाद", "कृपया", "हाँ", "नहीं", "पानी", "कॉफ़ी", "दोस्त", "घर", "किताब", "खाना", "मदद", "प्यार", "शुभ रात्रि", "अलविदा", "आज", "संगीत",
            "सुप्रभात आप कैसे हैं", "मदद के लिए धन्यवाद", "कृपया एक कॉफ़ी दीजिए", "मेरा दोस्त यहाँ है"),
        seed("id", "Indonesian", "Bahasa Indonesia", "ID", "\uD83C\uDDEE\uD83C\uDDE9", LanguageRegion.ASIA, "id-ID",
            "Halo", "Selamat pagi", "Terima kasih", "Tolong", "Ya", "Tidak", "Air", "Kopi", "Teman", "Rumah", "Buku", "Makanan", "Bantuan", "Cinta", "Selamat malam", "Sampai jumpa", "Hari ini", "Musik",
            "Selamat pagi apa kabar", "Terima kasih banyak ya", "Satu kopi tolong", "Teman saya di sini"),
        seed("vi", "Vietnamese", "Tiếng Việt", "VI", "\uD83C\uDDFB\uD83C\uDDF3", LanguageRegion.ASIA, "vi-VN",
            "Xin chào", "Chào buổi sáng", "Cảm ơn", "Làm ơn", "Vâng", "Không", "Nước", "Cà phê", "Bạn", "Nhà", "Sách", "Đồ ăn", "Giúp đỡ", "Yêu", "Chúc ngủ ngon", "Tạm biệt", "Hôm nay", "Âm nhạc",
            "Chào buổi sáng bạn khỏe không", "Cảm ơn bạn rất nhiều", "Cho tôi một cà phê", "Bạn tôi ở đây"),
        seed("th", "Thai", "ไทย", "TH", "\uD83C\uDDF9\uD83C\uDDED", LanguageRegion.ASIA, "th-TH",
            "สวัสดี", "อรุณสวัสดิ์", "ขอบคุณ", "กรุณา", "ใช่", "ไม่", "น้ำ", "กาแฟ", "เพื่อน", "บ้าน", "หนังสือ", "อาหาร", "ช่วย", "รัก", "ราตรีสวัสดิ์", "ลาก่อน", "วันนี้", "ดนตรี",
            "อรุณสวัสดิ์ สบายดีไหม", "ขอบคุณมากสำหรับทุกอย่าง", "ขอกาแฟหนึ่งแก้ว", "เพื่อนของฉันอยู่ที่นี่"),
        seed("ms", "Malay", "Bahasa Melayu", "MS", "\uD83C\uDDF2\uD83C\uDDFE", LanguageRegion.ASIA, "ms-MY",
            "Hai", "Selamat pagi", "Terima kasih", "Sila", "Ya", "Tidak", "Air", "Kopi", "Kawan", "Rumah", "Buku", "Makanan", "Bantuan", "Cinta", "Selamat malam", "Selamat tinggal", "Hari ini", "Muzik",
            "Selamat pagi apa khabar", "Terima kasih banyak kawan", "Satu kopi sila", "Kawan saya di sini"),
        seed("tl", "Filipino", "Tagalog", "TL", "\uD83C\uDDF5\uD83C\uDDED", LanguageRegion.ASIA, "fil-PH",
            "Kumusta", "Magandang umaga", "Salamat", "Pakiusap", "Oo", "Hindi", "Tubig", "Kape", "Kaibigan", "Bahay", "Aklat", "Pagkain", "Tulong", "Pag-ibig", "Magandang gabi", "Paalam", "Ngayon", "Musika",
            "Magandang umaga kumusta ka", "Maraming salamat sa tulong", "Isang kape pakiusap", "Narito ang kaibigan ko"),
        seed("bn", "Bengali", "বাংলা", "BN", "\uD83C\uDDE7\uD83C\uDDE9", LanguageRegion.ASIA, "bn-BD",
            "নমস্কার", "সুপ্রভাত", "ধন্যবাদ", "দয়া করে", "হ্যাঁ", "না", "পানি", "কফি", "বন্ধু", "বাড়ি", "বই", "খাবার", "সাহায্য", "ভালোবাসা", "শুভ রাত্রি", "বিদায়", "আজ", "সঙ্গীত",
            "সুপ্রভাত আপনি কেমন আছেন", "সাহায্যের জন্য অনেক ধন্যবাদ", "একটি কফি দিন", "আমার বন্ধু এখানে আছে"),
        seed("ur", "Urdu", "اردو", "UR", "\uD83C\uDDF5\uD83C\uDDF0", LanguageRegion.ASIA, "ur-PK",
            "السلام علیکم", "صبح بخیر", "شکریہ", "براہ کرم", "ہاں", "نہیں", "پانی", "کافی", "دوست", "گھر", "کتاب", "کھانا", "مدد", "محبت", "شب بخیر", "خدا حافظ", "آج", "موسیقی",
            "صبح بخیر آپ کیسے ہیں", "مدد کا بہت شکریہ", "ایک کافی دیجیے", "میرا دوست یہاں ہے"),
        seed("ta", "Tamil", "தமிழ்", "TA", "\uD83C\uDDEE\uD83C\uDDF3", LanguageRegion.ASIA, "ta-IN",
            "வணக்கம்", "காலை வணக்கம்", "நன்றி", "தயவுசெய்து", "ஆம்", "இல்லை", "தண்ணீர்", "காபி", "நண்பர்", "வீடு", "புத்தகம்", "உணவு", "உதவி", "அன்பு", "இனிய இரவு", "போய் வருகிறேன்", "இன்று", "இசை",
            "காலை வணக்கம் எப்படி இருக்கிறீர்கள்", "உதவிக்கு மிக்க நன்றி", "ஒரு காபி தயவுசெய்து", "என் நண்பர் இங்கே உள்ளார்"),

        // MIDDLE EAST & AFRICA (6)
        seed("fa", "Persian", "فارسی", "FA", "\uD83C\uDDEE\uD83C\uDDF7", LanguageRegion.MIDDLE_EAST_AFRICA, "fa-IR",
            "سلام", "صبح بخیر", "ممنون", "لطفاً", "بله", "نه", "آب", "قهوه", "دوست", "خانه", "کتاب", "غذا", "کمک", "عشق", "شب بخیر", "خداحافظ", "امروز", "موسیقی",
            "صبح بخیر حال شما چطور است", "خیلی ممنون از کمک شما", "یک قهوه لطفاً", "دوست من اینجاست"),
        seed("he", "Hebrew", "עברית", "HE", "\uD83C\uDDEE\uD83C\uDDF1", LanguageRegion.MIDDLE_EAST_AFRICA, "he-IL",
            "שלום", "בוקר טוב", "תודה", "בבקשה", "כן", "לא", "מים", "קפה", "חבר", "בית", "ספר", "אוכל", "עזרה", "אהבה", "לילה טוב", "להתראות", "היום", "מוזיקה",
            "בוקר טוב מה שלומך", "תודה רבה על העזרה", "קפה אחד בבקשה", "החבר שלי כאן"),
        seed("sw", "Swahili", "Kiswahili", "SW", "\uD83C\uDDF0\uD83C\uDDEA", LanguageRegion.MIDDLE_EAST_AFRICA, "sw-KE",
            "Habari", "Habari za asubuhi", "Asante", "Tafadhali", "Ndiyo", "Hapana", "Maji", "Kahawa", "Rafiki", "Nyumba", "Kitabu", "Chakula", "Msaada", "Upendo", "Usiku mwema", "Kwaheri", "Leo", "Muziki",
            "Habari za asubuhi rafiki", "Asante sana kwa msaada", "Kahawa moja tafadhali", "Rafiki yangu yuko hapa"),
        seed("az", "Azerbaijani", "Azərbaycanca", "AZ", "\uD83C\uDDE6\uD83C\uDDFF", LanguageRegion.MIDDLE_EAST_AFRICA, "az-AZ",
            "Salam", "Sabahın xeyir", "Təşəkkür", "Zəhmət olmasa", "Bəli", "Xeyr", "Su", "Qəhvə", "Dost", "Ev", "Kitab", "Yemək", "Kömək", "Sevgi", "Gecəniz xeyrə", "Sağ ol", "Bu gün", "Musiqi",
            "Sabahın xeyir necəsən bu gün", "Çox sağ ol kömək üçün", "Bir qəhvə zəhmət olmasa", "Mənim dostum buradadır"),
        seed("ka", "Georgian", "ქართული", "KA", "\uD83C\uDDEC\uD83C\uDDEA", LanguageRegion.MIDDLE_EAST_AFRICA, "ka-GE",
            "გამარჯობა", "დილა მშვიდობისა", "მადლობა", "გთხოვთ", "დიახ", "არა", "წყალი", "ყავა", "მეგობარი", "სახლი", "წიგნი", "საჭმელი", "დახმარება", "სიყვარული", "ღამე მშვიდობისა", "ნახვამდის", "დღეს", "მუსიკა",
            "დილა მშვიდობისა როგორ ხარ", "დიდი მადლობა დახმარებისთვის", "ერთი ყავა გთხოვთ", "ჩემი მეგობარი აქ არის"),
        seed("kk", "Kazakh", "Қазақша", "KK", "\uD83C\uDDF0\uD83C\uDDFF", LanguageRegion.MIDDLE_EAST_AFRICA, "kk-KZ",
            "Сәлем", "Қайырлы таң", "Рахмет", "Өтінемін", "Иә", "Жоқ", "Су", "Кофе", "Дос", "Үй", "Кітап", "Тамақ", "Көмек", "Махаббат", "Қайырлы түн", "Сау бол", "Бүгін", "Музыка",
            "Қайырлы таң қалың қалай", "Көмегіңе көп рахмет", "Бір кофе өтінемін", "Менің досым осында"),

        // AMERICAS & GLOBAL CELTIC (3)
        seed("ht", "Haitian Creole", "Kreyòl", "HT", "\uD83C\uDDED\uD83C\uDDF9", LanguageRegion.AMERICAS_GLOBAL, "ht-HT",
            "Bonjou", "Bon maten", "Mèsi", "Tanpri", "Wi", "Non", "Dlo", "Kafe", "Zanmi", "Kay", "Liv", "Manje", "Èd", "Lanmou", "Bòn nuit", "Orevwa", "Jodi a", "Mizik",
            "Bonjou zanmi kouman ou ye", "Mèsi anpil pou èd ou", "Yon kafe tanpri", "Zanmi mwen isit la"),
        seed("ga", "Irish", "Gaeilge", "GA", "\uD83C\uDDEE\uD83C\uDDEA", LanguageRegion.AMERICAS_GLOBAL, "ga-IE",
            "Dia duit", "Maidin mhaith", "Go raibh maith agat", "Le do thoil", "Sea", "Ní hea", "Uisce", "Caife", "Cara", "Teach", "Leabhar", "Bia", "Cabhair", "Grá", "Oíche mhaith", "Slán", "Inniu", "Ceol",
            "Maidin mhaith conas atá tú", "Go raibh maith agat a chara", "Caife amháin le do thoil", "Tá mo chara anseo"),
        seed("cy", "Welsh", "Cymraeg", "CY", "\uD83C\uDDEC\uD83C\uDDE7", LanguageRegion.AMERICAS_GLOBAL, "cy-GB",
            "Helo", "Bore da", "Diolch", "Os gwelwch yn dda", "Ie", "Na", "Dŵr", "Coffi", "Ffrind", "Tŷ", "Llyfr", "Bwyd", "Cymorth", "Cariad", "Nos da", "Hwyl fawr", "Heddiw", "Cerddoriaeth",
            "Bore da sut wyt ti", "Diolch yn fawr iawn", "Un coffi os gwelwch yn dda", "Mae fy ffrind yma")
    )

    val extraMetas: List<CourseMeta> = seeds.map { it.meta }
    val allLanguageMetas: List<CourseMeta> = coreMetas + extraMetas

    private val seedByCode: Map<String, GlobalLanguageSeed> = seeds.associateBy { it.meta.languageCode }

    fun hasExtraLanguage(languageCode: String): Boolean = seedByCode.containsKey(languageCode)

    fun buildExtraCourse(languageCode: String): CourseData? {
        val s = seedByCode[languageCode] ?: return null
        val specs = buildTopicSpecs(s)
        val coreUnits = CurriculumExpansionEngine.generateUnits(
            languageCode = s.meta.languageCode,
            languageLabel = s.meta.languageName,
            specs = specs,
            startingOrder = 1
        )
        val masteryUnits = CurriculumExpansionEngine.generateMasteryExpansionUnits(
            languageCode = s.meta.languageCode,
            languageLabel = s.meta.languageName,
            specs = specs,
            startingOrder = 1 + coreUnits.size,
            unitsToAdd = GLOBAL_MASTERY_UNITS
        )
        return CourseData(
            languageCode = s.meta.languageCode,
            languageName = "${s.meta.languageName} (${s.meta.nativeName})",
            badgeLabel = s.meta.badgeLabel,
            flagEmoji = s.meta.flagEmoji,
            uiStrings = WorldCoursesData.buildCourseUiStrings(),
            units = coreUnits + masteryUnits
        )
    }

    private fun buildTopicSpecs(s: GlobalLanguageSeed): List<TopicUnitSpec> {
        val lang = s.meta.languageName
        val vGreetings = listOf(
            VocabItem(s.hello, "Hello", "Greeting", "${s.hello}!"),
            VocabItem(s.goodMorning, "Good morning", "Greeting", s.morningSentence),
            VocabItem(s.goodNight, "Good night", "Greeting", "${s.goodNight}!"),
            VocabItem(s.goodbye, "Goodbye", "Greeting", "${s.goodbye}!"),
            VocabItem(s.thankYou, "Thank you", "Phrase", s.thanksSentence),
            VocabItem(s.please, "Please", "Phrase", s.coffeeSentence)
        )
        val vEssentials = listOf(
            VocabItem(s.yes, "Yes", "Particle", "${s.yes}, ${s.thankYou}!"),
            VocabItem(s.no, "No", "Particle", "${s.no}, ${s.thankYou}."),
            VocabItem(s.help, "Help", "Noun", "${s.help}, ${s.please}!"),
            VocabItem(s.today, "Today", "Time", "${s.today} • ${s.goodMorning}"),
            VocabItem(s.friend, "Friend", "Noun", s.friendSentence),
            VocabItem(s.love, "Love", "Noun", "${s.love} • ${s.friend}")
        )
        val vCafe = listOf(
            VocabItem(s.water, "Water", "Noun", "${s.water}, ${s.please}"),
            VocabItem(s.coffee, "Coffee", "Noun", s.coffeeSentence),
            VocabItem(s.food, "Food", "Noun", "${s.food}, ${s.thankYou}"),
            VocabItem(s.please, "Please", "Phrase", s.coffeeSentence),
            VocabItem(s.thankYou, "Thank you", "Phrase", s.thanksSentence),
            VocabItem(s.goodMorning, "Good morning", "Greeting", s.morningSentence)
        )
        val vHome = listOf(
            VocabItem(s.house, "House / Home", "Noun", s.friendSentence),
            VocabItem(s.book, "Book", "Noun", "${s.book} • ${s.today}"),
            VocabItem(s.music, "Music", "Noun", "${s.music} • ${s.love}"),
            VocabItem(s.friend, "Friend", "Noun", s.friendSentence),
            VocabItem(s.water, "Water", "Noun", "${s.water}, ${s.please}"),
            VocabItem(s.goodNight, "Good night", "Greeting", "${s.goodNight}!")
        )

        val pMorning = SentencePattern(
            tokens = s.morningSentence.split(" ").filter { it.isNotBlank() },
            distractors = listOf(s.water, s.goodbye),
            promptEn = "Good morning, how are you today?",
            tip = "Start your day warmly in $lang."
        )
        val pThanks = SentencePattern(
            tokens = s.thanksSentence.split(" ").filter { it.isNotBlank() },
            distractors = listOf(s.no, s.music),
            promptEn = "Thank you very much for your help.",
            tip = "Polite appreciation expression in $lang."
        )
        val pCoffee = SentencePattern(
            tokens = s.coffeeSentence.split(" ").filter { it.isNotBlank() },
            distractors = listOf(s.house, s.goodNight),
            promptEn = "One coffee, please.",
            tip = "Essential cafe ordering phrase in $lang."
        )
        val pFriend = SentencePattern(
            tokens = s.friendSentence.split(" ").filter { it.isNotBlank() },
            distractors = listOf(s.coffee, s.goodbye),
            promptEn = "My friend is here.",
            tip = "Useful everyday sentence in $lang."
        )

        return listOf(
            TopicUnitSpec("greetings", "$lang Greetings", "Level A1", "Hello, good morning & polite phrases", UnitAccent.ROYAL_BLUE, vGreetings, listOf(pMorning, pThanks)),
            TopicUnitSpec("essentials", "Core Essentials", "Level A1", "Yes, no, help & daily replies", UnitAccent.TEAL, vEssentials, listOf(pThanks, pFriend)),
            TopicUnitSpec("cafe", "Cafe & Ordering", "Level A1+", "Water, coffee & food requests", UnitAccent.INDIGO, vCafe, listOf(pCoffee, pThanks)),
            TopicUnitSpec("home", "Home & Lifestyle", "Level A2", "House, books & music vocabulary", UnitAccent.ROYAL_BLUE, vHome, listOf(pFriend, pMorning)),
            TopicUnitSpec("social", "Friends & Social", "Level A2+", "Warm everyday conversations", UnitAccent.TEAL, (vGreetings + vEssentials).take(6), listOf(pFriend, pMorning)),
            TopicUnitSpec("travel", "Travel Ready", "Level B1", "Quick survival expressions", UnitAccent.INDIGO, (vCafe + vEssentials).take(6), listOf(pCoffee, pThanks)),
            TopicUnitSpec("culture", "Daily Culture", "Level B2", "Natural phrasing & rhythm", UnitAccent.ROYAL_BLUE, (vHome + vGreetings).take(6), listOf(pMorning, pFriend)),
            TopicUnitSpec("fluency", "Fluency Lab", "Level C1", "Fast recall & natural cadence", UnitAccent.TEAL, (vEssentials + vHome).take(6), listOf(pThanks, pCoffee))
        )
    }

    private fun seed(
        code: String,
        name: String,
        nativeName: String,
        badge: String,
        flag: String,
        region: LanguageRegion,
        locale: String,
        hello: String,
        goodMorning: String,
        thankYou: String,
        please: String,
        yes: String,
        no: String,
        water: String,
        coffee: String,
        friend: String,
        house: String,
        book: String,
        food: String,
        help: String,
        love: String,
        goodNight: String,
        goodbye: String,
        today: String,
        music: String,
        morningSentence: String,
        thanksSentence: String,
        coffeeSentence: String,
        friendSentence: String
    ) = GlobalLanguageSeed(
        meta = CourseMeta(
            languageCode = code,
            languageName = name,
            nativeName = nativeName,
            badgeLabel = badge,
            flagEmoji = flag,
            region = region,
            bcp47Locale = locale,
            estimatedUnits = GLOBAL_TOTAL_UNITS,
            estimatedStages = GLOBAL_TOTAL_STAGES
        ),
        hello = hello,
        goodMorning = goodMorning,
        thankYou = thankYou,
        please = please,
        yes = yes,
        no = no,
        water = water,
        coffee = coffee,
        friend = friend,
        house = house,
        book = book,
        food = food,
        help = help,
        love = love,
        goodNight = goodNight,
        goodbye = goodbye,
        today = today,
        music = music,
        morningSentence = morningSentence,
        thanksSentence = thanksSentence,
        coffeeSentence = coffeeSentence,
        friendSentence = friendSentence
    )
}
