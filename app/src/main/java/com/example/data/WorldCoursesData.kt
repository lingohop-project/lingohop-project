package com.example.data

object WorldCoursesData {

    fun buildCourseUiStrings(isTurkishUi: Boolean = true): CourseUiStrings {
        return if (isTurkishUi) {
            CourseUiStrings(
                openingTitle = "Dil Öğrenme Merkezi",
                openingSubtitle = "Yapılandırılmış üniteler, aşamalar, bilgi kartları ve sesli pratik.",
                openingStartButton = "MÜFREDATI AÇ",
                homeGreeting = "Dil Müfredatı",
                unitsSectionTitle = "Ders Üniteleri",
                stageGridTitleSuffix = "Aşamaları",
                flashcardsButtonLabel = "Kartlar",
                matchPracticeButtonLabel = "Eşleştir",
                stageLabelPrefix = "Aşama",
                lockedLabel = "Açmak için önceki aşamayı tamamla",
                checkAnswerLabel = "CEVABI KONTROL ET",
                nextExerciseLabel = "SONRAKİ SORU",
                finishLessonLabel = "AŞAMAYI BİTİR",
                correctBannerTitle = "Harika!",
                incorrectBannerTitle = "Doğru çözüm:",
                listeningNormalLabel = "Dinle",
                listeningSlowLabel = "0.7x Yavaş",
                typeAnswerPlaceholder = "Cevabı buraya yaz...",
                wordBankTapHint = "Cümleyi kurmak için kelimelere dokun",
                tapMatchHint = "Bir ifadeye dokun, ardından anlamıyla eşleştir",
                lessonCompleteTitle = "Aferin!",
                lessonCompleteSubtitle = "Aşama tamamlandı — puanların ve altınların artıyor!",
                lessonEffortTitle = "Harika Çaba!",
                lessonEffortSubtitle = "Günde 5 kalbin var (2 hatada 1 kalp gider). Kalplerini yenileyip hemen devam edebilirsin!",
                xpEarnedLabel = "XP",
                coinsEarnedLabel = "ALTIN",
                accuracyLabel = "DOĞRULUK",
                backToStagesLabel = "AŞAMALARA DÖN",
                refillAndRetryLabel = "KALPLERİ YENİLE VE TEKRAR DENE",
                refillHeartsLabel = "Kalpleri Yenile"
            )
        } else {
            EnglishCourseData.course.uiStrings
        }
    }

    fun buildTurkishCourse(): CourseData = CourseData(
        languageCode = "tr",
        languageName = "Turkish (Türkçe)",
        badgeLabel = "TR",
        flagEmoji = "\uD83C\uDDF9\uD83C\uDDF7",
        uiStrings = buildCourseUiStrings(),
        units = listOf(
            UnitData(
                id = "tr_unit_basics",
                order = 1,
                title = "Unit 1: Turkish Basics",
                levelLabel = "Level A1",
                subtitle = "Merhaba, Günaydın, Teşekkürler & pronouns",
                accent = UnitAccent.ROYAL_BLUE,
                flashcards = listOf(
                    FlashcardItem("tr_fc1", "Merhaba!", "Greeting", "Hello! Friendly universal Turkish greeting.", "Merhaba, nasılsın?"),
                    FlashcardItem("tr_fc2", "Günaydın!", "Greeting", "Good morning! Used in the morning hours.", "Günaydın! Kahve ister misin?"),
                    FlashcardItem("tr_fc3", "Teşekkür ederim", "Phrase", "Thank you very much (polite expression).", "Yardımın için teşekkür ederim!"),
                    FlashcardItem("tr_fc4", "Görüşürüz!", "Farewell", "See you soon / Goodbye.", "Yarın görüşürüz!")
                ),
                lessons = listOf(
                    LessonData(
                        id = "tr_basics_1",
                        unitId = "tr_unit_basics",
                        order = 1,
                        title = "Merhaba & Selamlar",
                        description = "Greet people warmly in Turkish",
                        xpReward = 20,
                        coinReward = 15,
                        icon = LessonIcon.HAND_WAVE,
                        exercises = listOf(
                            MultipleChoiceExercise(
                                id = "tr_b1_1",
                                prompt = "How do you say \"Good morning!\" in Turkish?",
                                highlightedWord = "Günaydın",
                                audioText = "Günaydın!",
                                options = listOf("Günaydın!", "İyi geceler!", "Hoşça kal!", "Lütfen!"),
                                correctIndex = 0,
                                explanation = "\"Günaydın!\" means Good morning in Turkish."
                            ),
                            TapMatchExercise(
                                id = "tr_b1_2",
                                prompt = "Match each Turkish greeting to its English meaning:",
                                pairs = listOf(
                                    TapMatchPair("trm1", "Merhaba", "Hello"),
                                    TapMatchPair("trm2", "Günaydın", "Good morning"),
                                    TapMatchPair("trm3", "Teşekkürler", "Thank you"),
                                    TapMatchPair("trm4", "Görüşürüz", "See you soon")
                                ),
                                explanation = "These four Turkish expressions cover daily greetings and thanks."
                            ),
                            WordBankExercise(
                                id = "tr_b1_3",
                                prompt = "Build \"Hello, how are you?\" in Turkish:",
                                sourcePrompt = "Greet someone and ask how they are",
                                wordBank = listOf("nasılsın?", "Merhaba,", "iyiyim", "teşekkür"),
                                correctSequence = listOf("Merhaba,", "nasılsın?"),
                                audioText = "Merhaba, nasılsın?",
                                explanation = "\"Merhaba, nasılsın?\" asks a friend how they are doing."
                            ),
                            FillInBlankExercise(
                                id = "tr_b1_4",
                                prompt = "Complete the Turkish word for \"Hello\":",
                                sentenceBefore = "",
                                sentenceAfter = ", ben Deniz!",
                                acceptedAnswers = listOf("merhaba", "selam"),
                                hint = "Starts with 'Mer...'",
                                audioText = "Merhaba, ben Deniz!",
                                explanation = "\"Merhaba\" is the standard Turkish word for Hello."
                            ),
                            ListeningExercise(
                                id = "tr_b1_5",
                                prompt = "Listen and choose the Turkish phrase you hear:",
                                audioText = "Teşekkür ederim",
                                mode = ListeningMode.CHOICE,
                                options = listOf("Teşekkür ederim", "Günaydın arkadaşım", "Hoş geldiniz", "Nasılsınız"),
                                correctAnswer = "Teşekkür ederim",
                                explanation = "\"Teşekkür ederim\" means Thank you politely."
                            )
                        )
                    ),
                    LessonData(
                        id = "tr_basics_2",
                        unitId = "tr_unit_basics",
                        order = 2,
                        title = "Ben, Sen & Biz",
                        description = "Turkish pronouns and introductions",
                        xpReward = 25,
                        coinReward = 20,
                        icon = LessonIcon.PEOPLE,
                        exercises = listOf(
                            MultipleChoiceExercise(
                                id = "tr_b2_1",
                                prompt = "What does \"Benim adım Ali\" mean?",
                                highlightedWord = "Benim adım",
                                audioText = "Benim adım Ali",
                                options = listOf("My name is Ali", "I live in Ankara", "See you tomorrow", "Ali is my brother"),
                                correctIndex = 0,
                                explanation = "\"Benim adım...\" translates to \"My name is...\"."
                            ),
                            WordBankExercise(
                                id = "tr_b2_2",
                                prompt = "Arrange \"I am a student\" in Turkish:",
                                sourcePrompt = "Introduce yourself as a student",
                                wordBank = listOf("öğrenciyim", "Ben", "sen", "ev"),
                                correctSequence = listOf("Ben", "öğrenciyim"),
                                audioText = "Ben öğrenciyim",
                                explanation = "\"Ben öğrenciyim\" means I am a student."
                            ),
                            ListeningExercise(
                                id = "tr_b2_3",
                                prompt = "Type what you hear:",
                                audioText = "Hoş geldin",
                                mode = ListeningMode.TYPE_WHAT_YOU_HEAR,
                                correctAnswer = "Hoş geldin",
                                hint = "Means 'Welcome!'",
                                explanation = "\"Hoş geldin\" is the warm Turkish welcome."
                            )
                        )
                    )
                )
            ),
            UnitData(
                id = "tr_unit_everyday",
                order = 2,
                title = "Unit 2: Everyday Turkish",
                levelLabel = "Level A1+",
                subtitle = "Turkish tea, polite requests & directions",
                accent = UnitAccent.INDIGO,
                flashcards = listOf(
                    FlashcardItem("tr_fc5", "Lütfen", "Polite Word", "Please — adds warmth to any request.", "Bir çay, lütfen."),
                    FlashcardItem("tr_fc6", "Bir kahve lütfen", "Ordering", "One coffee, please.", "Orta şekerli bir kahve lütfen."),
                    FlashcardItem("tr_fc7", "Ne kadar?", "Shopping", "How much does this cost?", "Bu kitap ne kadar?"),
                    FlashcardItem("tr_fc8", "Afiyet olsun", "Phrase", "Enjoy your meal!", "Yemeğiniz hazır, afiyet olsun!")
                ),
                lessons = listOf(
                    LessonData(
                        id = "tr_every_1",
                        unitId = "tr_unit_everyday",
                        order = 1,
                        title = "Çay & Kahve",
                        description = "Order drinks at a Turkish café",
                        xpReward = 25,
                        coinReward = 20,
                        icon = LessonIcon.COFFEE,
                        exercises = listOf(
                            MultipleChoiceExercise(
                                id = "tr_e1_1",
                                prompt = "How do you ask \"How much?\" in a Turkish shop?",
                                highlightedWord = "Ne kadar?",
                                audioText = "Ne kadar?",
                                options = listOf("Ne kadar?", "Nerede?", "Nasılsın?", "Kim geldi?"),
                                correctIndex = 0,
                                explanation = "\"Ne kadar?\" asks for the price."
                            ),
                            WordBankExercise(
                                id = "tr_e1_2",
                                prompt = "Order one tea politely:",
                                sourcePrompt = "One tea, please",
                                wordBank = listOf("çay", "Bir", "lütfen", "ekmek"),
                                correctSequence = listOf("Bir", "çay", "lütfen"),
                                audioText = "Bir çay lütfen",
                                explanation = "\"Bir çay lütfen\" means One tea, please."
                            ),
                            FillInBlankExercise(
                                id = "tr_e1_3",
                                prompt = "Type the Turkish word for \"Please\":",
                                sentenceBefore = "Bir su, ",
                                sentenceAfter = ".",
                                acceptedAnswers = listOf("lütfen", "lutfen"),
                                hint = "Starts with 'lüt...'",
                                audioText = "Bir su, lütfen.",
                                explanation = "\"Lütfen\" means please."
                            )
                        )
                    )
                )
            ),
            UnitData(
                id = "tr_unit_grammar",
                order = 3,
                title = "Unit 3: Turkish Grammar",
                levelLabel = "Level A2",
                subtitle = "Present continuous (-iyor) & past tense (-di)",
                accent = UnitAccent.TEAL,
                flashcards = listOf(
                    FlashcardItem("tr_fc9", "Geliyorum", "Verb", "I am coming (present continuous -iyor).", "Beş dakika içinde geliyorum."),
                    FlashcardItem("tr_fc10", "Okudum", "Past Tense", "I read (past -du + -m).", "Dün yeni bir kitap okudum."),
                    FlashcardItem("tr_fc11", "Gideceğim", "Future Tense", "I will go (-ecek).", "Yarın İstanbul'a gideceğim.")
                ),
                lessons = listOf(
                    LessonData(
                        id = "tr_gram_1",
                        unitId = "tr_unit_grammar",
                        order = 1,
                        title = "Şimdiki Zaman (-iyor)",
                        description = "Express ongoing actions smoothly",
                        xpReward = 35,
                        coinReward = 30,
                        icon = LessonIcon.BOOK,
                        exercises = listOf(
                            MultipleChoiceExercise(
                                id = "tr_g1_1",
                                prompt = "What does \"Türkçe öğreniyorum\" mean?",
                                highlightedWord = "Öğreniyorum",
                                audioText = "Türkçe öğreniyorum",
                                options = listOf("I am learning Turkish", "I forgot Turkish", "She speaks French", "We live in Izmir"),
                                correctIndex = 0,
                                explanation = "\"öğreniyorum\" uses -iyor (present continuous) + -um (I)."
                            ),
                            TapMatchExercise(
                                id = "tr_g1_2",
                                prompt = "Match Turkish verbs to their meanings:",
                                pairs = listOf(
                                    TapMatchPair("trg1", "Geliyorum", "I am coming"),
                                    TapMatchPair("trg2", "Okuyorum", "I am reading"),
                                    TapMatchPair("trg3", "Yazıyorum", "I am writing"),
                                    TapMatchPair("trg4", "Gidiyorum", "I am going")
                                ),
                                explanation = "Turkish verb suffixes express both tense and subject."
                            )
                        )
                    )
                )
            )
        ).let { baseUnits ->
            CurriculumExpansionEngine.padUnitsLessonsToMinSections(
                units = baseUnits,
                languageCode = "tr",
                languageLabel = "Turkish",
                specs = WorldLanguageBanksPart1.turkishTopics
            ) + CurriculumExpansionEngine.generateUnits(
                languageCode = "tr",
                languageLabel = "Turkish",
                specs = WorldLanguageBanksPart1.turkishTopics,
                startingOrder = 4,
                isTurkishFocus = true
            ) + CurriculumExpansionEngine.generateMasteryExpansionUnits(
                languageCode = "tr",
                languageLabel = "Turkish",
                specs = WorldLanguageBanksPart1.turkishTopics,
                startingOrder = 4 + WorldLanguageBanksPart1.turkishTopics.size,
                unitsToAdd = 108,
                isTurkishFocus = true
            )
        }
    )

    fun buildSpanishCourse(): CourseData = CourseData(
        languageCode = "es",
        languageName = "Spanish (Español)",
        badgeLabel = "ES",
        flagEmoji = "\uD83C\uDDEA\uD83C\uDDF8",
        uiStrings = buildCourseUiStrings(),
        units = listOf(
            UnitData(
                id = "es_unit_basics",
                order = 1,
                title = "Unit 1: Spanish Basics",
                levelLabel = "Level A1",
                subtitle = "Hola, Buenos días & everyday greetings",
                accent = UnitAccent.ROYAL_BLUE,
                flashcards = listOf(
                    FlashcardItem("es_fc1", "¡Hola!", "Greeting", "Hello! Used at any time of day.", "¡Hola! ¿Cómo estás?"),
                    FlashcardItem("es_fc2", "Buenos días", "Greeting", "Good morning.", "Buenos días, amigo."),
                    FlashcardItem("es_fc3", "Muchas gracias", "Phrase", "Thank you very much.", "Muchas gracias por tu ayuda."),
                    FlashcardItem("es_fc4", "Por favor", "Phrase", "Please.", "Un café, por favor.")
                ),
                lessons = listOf(
                    LessonData(
                        id = "es_basics_1",
                        unitId = "es_unit_basics",
                        order = 1,
                        title = "Hola & Buenos Días",
                        description = "Greet friends and say thank you in Spanish",
                        xpReward = 20,
                        coinReward = 15,
                        icon = LessonIcon.HAND_WAVE,
                        exercises = listOf(
                            MultipleChoiceExercise(
                                id = "es_b1_1",
                                prompt = "How do you say \"Thank you very much\" in Spanish?",
                                highlightedWord = "Gracias",
                                audioText = "Muchas gracias",
                                options = listOf("Muchas gracias", "Buenas noches", "Hasta luego", "Lo siento"),
                                correctIndex = 0,
                                explanation = "\"Muchas gracias\" means Thank you very much."
                            ),
                            TapMatchExercise(
                                id = "es_b1_2",
                                prompt = "Match each Spanish expression:",
                                pairs = listOf(
                                    TapMatchPair("esm1", "Hola", "Hello"),
                                    TapMatchPair("esm2", "Gracias", "Thank you"),
                                    TapMatchPair("esm3", "Por favor", "Please"),
                                    TapMatchPair("esm4", "Adiós", "Goodbye")
                                ),
                                explanation = "Core Spanish polite expressions."
                            ),
                            WordBankExercise(
                                id = "es_b1_3",
                                prompt = "Ask \"How are you?\" in Spanish:",
                                sourcePrompt = "Friendly check-in",
                                wordBank = listOf("estás?", "¿Cómo", "bien", "gracias"),
                                correctSequence = listOf("¿Cómo", "estás?"),
                                audioText = "¿Cómo estás?",
                                explanation = "\"¿Cómo estás?\" asks how someone is."
                            )
                        )
                    ),
                    LessonData(
                        id = "es_basics_2",
                        unitId = "es_unit_basics",
                        order = 2,
                        title = "Cafés & Phrases",
                        description = "Order drinks and ask nicely",
                        xpReward = 25,
                        coinReward = 20,
                        icon = LessonIcon.COFFEE,
                        exercises = listOf(
                            FillInBlankExercise(
                                id = "es_b2_1",
                                prompt = "Complete the polite order:",
                                sentenceBefore = "Un agua, por ",
                                sentenceAfter = ".",
                                acceptedAnswers = listOf("favor"),
                                hint = "Means 'please' with 'por'",
                                audioText = "Un agua, por favor.",
                                explanation = "\"Por favor\" means please."
                            ),
                            ListeningExercise(
                                id = "es_b2_2",
                                prompt = "Listen and pick the phrase:",
                                audioText = "Buenos días",
                                mode = ListeningMode.CHOICE,
                                options = listOf("Buenos días", "Buenas tardes", "Hasta mañana", "Mucho gusto"),
                                correctAnswer = "Buenos días",
                                explanation = "\"Buenos días\" means Good morning."
                            )
                        )
                    )
                )
            )
        ).let { baseUnits ->
            CurriculumExpansionEngine.padUnitsLessonsToMinSections(
                units = baseUnits,
                languageCode = "es",
                languageLabel = "Spanish",
                specs = WorldLanguageBanksPart1.spanishTopics
            ) + CurriculumExpansionEngine.generateUnits(
                languageCode = "es",
                languageLabel = "Spanish",
                specs = WorldLanguageBanksPart1.spanishTopics,
                startingOrder = 2
            ) + CurriculumExpansionEngine.generateMasteryExpansionUnits(
                languageCode = "es",
                languageLabel = "Spanish",
                specs = WorldLanguageBanksPart1.spanishTopics,
                startingOrder = 2 + WorldLanguageBanksPart1.spanishTopics.size,
                unitsToAdd = 108
            )
        }
    )

    fun buildFrenchCourse(): CourseData = CourseData(
        languageCode = "fr",
        languageName = "French (Français)",
        badgeLabel = "FR",
        flagEmoji = "\uD83C\uDDEB\uD83C\uDDF7",
        uiStrings = buildCourseUiStrings(),
        units = listOf(
            UnitData(
                id = "fr_unit_basics",
                order = 1,
                title = "Unit 1: French Basics",
                levelLabel = "Level A1",
                subtitle = "Bonjour, Merci & café essentials",
                accent = UnitAccent.INDIGO,
                flashcards = listOf(
                    FlashcardItem("fr_fc1", "Bonjour!", "Greeting", "Hello / Good day.", "Bonjour! Comment ça va?"),
                    FlashcardItem("fr_fc2", "Merci beaucoup", "Phrase", "Thank you very much.", "Merci beaucoup pour tout!"),
                    FlashcardItem("fr_fc3", "S'il vous plaît", "Phrase", "Please (polite).", "Un croissant, s'il vous plaît."),
                    FlashcardItem("fr_fc4", "Au revoir!", "Farewell", "Goodbye.", "Bonne journée, au revoir!")
                ),
                lessons = listOf(
                    LessonData(
                        id = "fr_basics_1",
                        unitId = "fr_unit_basics",
                        order = 1,
                        title = "Bonjour & Merci",
                        description = "Polite French greetings",
                        xpReward = 20,
                        coinReward = 15,
                        icon = LessonIcon.HAND_WAVE,
                        exercises = listOf(
                            MultipleChoiceExercise(
                                id = "fr_b1_1",
                                prompt = "What does \"Merci beaucoup\" mean?",
                                highlightedWord = "Merci",
                                audioText = "Merci beaucoup",
                                options = listOf("Thank you very much", "See you tonight", "Excuse me", "Good evening"),
                                correctIndex = 0,
                                explanation = "\"Merci beaucoup\" translates to Thank you very much."
                            ),
                            TapMatchExercise(
                                id = "fr_b1_2",
                                prompt = "Match each French phrase:",
                                pairs = listOf(
                                    TapMatchPair("frm1", "Bonjour", "Hello"),
                                    TapMatchPair("frm2", "Merci", "Thank you"),
                                    TapMatchPair("frm3", "Au revoir", "Goodbye"),
                                    TapMatchPair("frm4", "Oui", "Yes")
                                ),
                                explanation = "Essential French starter words."
                            ),
                            ListeningExercise(
                                id = "fr_b1_3",
                                prompt = "Listen and select:",
                                audioText = "Bonjour!",
                                mode = ListeningMode.CHOICE,
                                options = listOf("Bonjour!", "Bonsoir!", "À bientôt!", "Pardon!"),
                                correctAnswer = "Bonjour!",
                                explanation = "\"Bonjour!\" is the classic French daytime greeting."
                            )
                        )
                    )
                )
            )
        ).let { baseUnits ->
            CurriculumExpansionEngine.padUnitsLessonsToMinSections(
                units = baseUnits,
                languageCode = "fr",
                languageLabel = "French",
                specs = WorldLanguageBanksPart1.frenchTopics
            ) + CurriculumExpansionEngine.generateUnits(
                languageCode = "fr",
                languageLabel = "French",
                specs = WorldLanguageBanksPart1.frenchTopics,
                startingOrder = 2
            ) + CurriculumExpansionEngine.generateMasteryExpansionUnits(
                languageCode = "fr",
                languageLabel = "French",
                specs = WorldLanguageBanksPart1.frenchTopics,
                startingOrder = 2 + WorldLanguageBanksPart1.frenchTopics.size,
                unitsToAdd = 108
            )
        }
    )

    fun buildGermanCourse(): CourseData = CourseData(
        languageCode = "de",
        languageName = "German (Deutsch)",
        badgeLabel = "DE",
        flagEmoji = "\uD83C\uDDE9\uD83C\uDDEA",
        uiStrings = buildCourseUiStrings(),
        units = listOf(
            UnitData(
                id = "de_unit_basics",
                order = 1,
                title = "Unit 1: German Basics",
                levelLabel = "Level A1",
                subtitle = "Hallo, Danke & everyday polite phrases",
                accent = UnitAccent.TEAL,
                flashcards = listOf(
                    FlashcardItem("de_fc1", "Hallo!", "Greeting", "Hello!", "Hallo! Wie geht es dir?"),
                    FlashcardItem("de_fc2", "Guten Morgen", "Greeting", "Good morning.", "Guten Morgen zusammen!"),
                    FlashcardItem("de_fc3", "Danke schön", "Phrase", "Thank you very much.", "Danke schön für die Hilfe!"),
                    FlashcardItem("de_fc4", "Tschüss!", "Farewell", "Bye!", "Bis morgen, tschüss!")
                ),
                lessons = listOf(
                    LessonData(
                        id = "de_basics_1",
                        unitId = "de_unit_basics",
                        order = 1,
                        title = "Hallo & Danke",
                        description = "Greet and thank in German",
                        xpReward = 20,
                        coinReward = 15,
                        icon = LessonIcon.HAND_WAVE,
                        exercises = listOf(
                            MultipleChoiceExercise(
                                id = "de_b1_1",
                                prompt = "How do you say \"Good morning\" in German?",
                                highlightedWord = "Guten Morgen",
                                audioText = "Guten Morgen",
                                options = listOf("Guten Morgen", "Gute Nacht", "Auf Wiedersehen", "Entschuldigung"),
                                correctIndex = 0,
                                explanation = "\"Guten Morgen\" means Good morning."
                            ),
                            TapMatchExercise(
                                id = "de_b1_2",
                                prompt = "Match each German word:",
                                pairs = listOf(
                                    TapMatchPair("dem1", "Hallo", "Hello"),
                                    TapMatchPair("dem2", "Danke", "Thank you"),
                                    TapMatchPair("dem3", "Bitte", "Please / Welcome"),
                                    TapMatchPair("dem4", "Tschüss", "Bye")
                                ),
                                explanation = "Core German greetings and courtesy words."
                            )
                        )
                    )
                )
            )
        ).let { baseUnits ->
            CurriculumExpansionEngine.padUnitsLessonsToMinSections(
                units = baseUnits,
                languageCode = "de",
                languageLabel = "German",
                specs = WorldLanguageBanksPart2.germanTopics
            ) + CurriculumExpansionEngine.generateUnits(
                languageCode = "de",
                languageLabel = "German",
                specs = WorldLanguageBanksPart2.germanTopics,
                startingOrder = 2
            ) + CurriculumExpansionEngine.generateMasteryExpansionUnits(
                languageCode = "de",
                languageLabel = "German",
                specs = WorldLanguageBanksPart2.germanTopics,
                startingOrder = 2 + WorldLanguageBanksPart2.germanTopics.size,
                unitsToAdd = 108
            )
        }
    )

    fun buildArabicCourse(): CourseData = CourseData(
        languageCode = "ar",
        languageName = "Arabic (العربية)",
        badgeLabel = "AR",
        flagEmoji = "\uD83C\uDDF8\uD83C\uDDE6",
        uiStrings = buildCourseUiStrings(),
        units = listOf(
            UnitData(
                id = "ar_unit_basics",
                order = 1,
                title = "Unit 1: Arabic Basics",
                levelLabel = "Level A1",
                subtitle = "Marhaban, Shukran & polite greetings",
                accent = UnitAccent.ROYAL_BLUE,
                flashcards = listOf(
                    FlashcardItem("ar_fc1", "مرحباً (Marhaban)", "Greeting", "Hello / Welcome!", "مرحباً بك!"),
                    FlashcardItem("ar_fc2", "شكراً (Shukran)", "Phrase", "Thank you.", "شكراً جزيلاً!"),
                    FlashcardItem("ar_fc3", "من فضلك (Min fadlik)", "Phrase", "Please.", "قهوة من فضلك.")
                ),
                lessons = listOf(
                    LessonData(
                        id = "ar_basics_1",
                        unitId = "ar_unit_basics",
                        order = 1,
                        title = "Marhaban & Shukran",
                        description = "Essential Arabic greetings",
                        xpReward = 20,
                        coinReward = 15,
                        icon = LessonIcon.HAND_WAVE,
                        exercises = listOf(
                            MultipleChoiceExercise(
                                id = "ar_b1_1",
                                prompt = "What does \"شكراً (Shukran)\" mean?",
                                highlightedWord = "شكراً",
                                audioText = "شكراً",
                                options = listOf("Thank you", "Goodbye", "Good night", "Water"),
                                correctIndex = 0,
                                explanation = "\"Shukran\" (شكراً) means Thank you."
                            ),
                            TapMatchExercise(
                                id = "ar_b1_2",
                                prompt = "Match Arabic expressions:",
                                pairs = listOf(
                                    TapMatchPair("arm1", "مرحباً (Marhaban)", "Hello"),
                                    TapMatchPair("arm2", "شكراً (Shukran)", "Thank you"),
                                    TapMatchPair("arm3", "نعم (Na'am)", "Yes"),
                                    TapMatchPair("arm4", "مع السلامة", "Goodbye")
                                ),
                                explanation = "Essential daily Arabic expressions."
                            )
                        )
                    )
                )
            )
        ).let { baseUnits ->
            CurriculumExpansionEngine.padUnitsLessonsToMinSections(
                units = baseUnits,
                languageCode = "ar",
                languageLabel = "Arabic",
                specs = WorldLanguageBanksPart2.arabicTopics
            ) + CurriculumExpansionEngine.generateUnits(
                languageCode = "ar",
                languageLabel = "Arabic",
                specs = WorldLanguageBanksPart2.arabicTopics,
                startingOrder = 2
            ) + CurriculumExpansionEngine.generateMasteryExpansionUnits(
                languageCode = "ar",
                languageLabel = "Arabic",
                specs = WorldLanguageBanksPart2.arabicTopics,
                startingOrder = 2 + WorldLanguageBanksPart2.arabicTopics.size,
                unitsToAdd = 108
            )
        }
    )

    fun buildJapaneseCourse(): CourseData = CourseData(
        languageCode = "ja",
        languageName = "Japanese (日本語)",
        badgeLabel = "JA",
        flagEmoji = "\uD83C\uDDEF\uD83C\uDDF5",
        uiStrings = buildCourseUiStrings(),
        units = listOf(
            UnitData(
                id = "ja_unit_basics",
                order = 1,
                title = "Unit 1: Japanese Basics",
                levelLabel = "Level A1",
                subtitle = "Konnichiwa, Arigatou & polite expressions",
                accent = UnitAccent.INDIGO,
                flashcards = listOf(
                    FlashcardItem("ja_fc1", "こんにちは (Konnichiwa)", "Greeting", "Hello / Good afternoon.", "こんにちは！元気ですか？"),
                    FlashcardItem("ja_fc2", "ありがとう (Arigatou)", "Phrase", "Thank you.", "ありがとうございます。"),
                    FlashcardItem("ja_fc3", "すみません (Sumimasen)", "Phrase", "Excuse me / Sorry.", "すみません、駅はどこですか？")
                ),
                lessons = listOf(
                    LessonData(
                        id = "ja_basics_1",
                        unitId = "ja_unit_basics",
                        order = 1,
                        title = "Konnichiwa & Arigatou",
                        description = "Polite Japanese greetings",
                        xpReward = 20,
                        coinReward = 15,
                        icon = LessonIcon.HAND_WAVE,
                        exercises = listOf(
                            MultipleChoiceExercise(
                                id = "ja_b1_1",
                                prompt = "What does \"ありがとう (Arigatou)\" mean?",
                                highlightedWord = "ありがとう",
                                audioText = "ありがとう",
                                options = listOf("Thank you", "Good morning", "See you tomorrow", "Please"),
                                correctIndex = 0,
                                explanation = "\"Arigatou\" means Thank you in Japanese."
                            ),
                            TapMatchExercise(
                                id = "ja_b1_2",
                                prompt = "Match Japanese greetings:",
                                pairs = listOf(
                                    TapMatchPair("jam1", "こんにちは", "Hello"),
                                    TapMatchPair("jam2", "おはよう", "Good morning"),
                                    TapMatchPair("jam3", "ありがとう", "Thank you"),
                                    TapMatchPair("jam4", "さようなら", "Goodbye")
                                ),
                                explanation = "Four essential Japanese phrases."
                            )
                        )
                    )
                )
            )
        ).let { baseUnits ->
            CurriculumExpansionEngine.padUnitsLessonsToMinSections(
                units = baseUnits,
                languageCode = "ja",
                languageLabel = "Japanese",
                specs = WorldLanguageBanksPart2.japaneseTopics
            ) + CurriculumExpansionEngine.generateUnits(
                languageCode = "ja",
                languageLabel = "Japanese",
                specs = WorldLanguageBanksPart2.japaneseTopics,
                startingOrder = 2
            ) + CurriculumExpansionEngine.generateMasteryExpansionUnits(
                languageCode = "ja",
                languageLabel = "Japanese",
                specs = WorldLanguageBanksPart2.japaneseTopics,
                startingOrder = 2 + WorldLanguageBanksPart2.japaneseTopics.size,
                unitsToAdd = 108
            )
        }
    )
}
