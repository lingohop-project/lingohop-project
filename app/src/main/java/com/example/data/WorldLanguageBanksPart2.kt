package com.example.data

object WorldLanguageBanksPart2 {

    val germanTopics: List<TopicUnitSpec> = listOf(
        TopicUnitSpec(
            idSuffix = "de_numbers",
            title = "Zahlen & Uhrzeit",
            levelLabel = "Level A1",
            subtitle = "Telling time, numbers & daily schedules in German",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("Wie spät ist es?", "What time is it?", "Question", "Entschuldigung, wie spät ist es?"),
                VocabItem("Halb drei", "Half past two (2:30)", "Time", "Wir treffen uns um halb drei."),
                VocabItem("Viertel nach acht", "Quarter past eight", "Time", "Der Zug fährt um Viertel nach acht."),
                VocabItem("Am Morgen", "In the morning", "Time", "Am Morgen trinke ich zuerst Kaffee."),
                VocabItem("Zwanzig Minuten", "Twenty minutes", "Noun", "Der Weg dauert zwanzig Minuten.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Der", "Kurs", "beginnt", "um", "neun", "Uhr."), listOf("am", "beginnen"), "The course begins at nine o'clock", "Exact clock times use 'um' + Uhr."),
                SentencePattern(listOf("Morgen", "habe", "ich", "viel", "Zeit."), listOf("ich", "hast"), "Tomorrow I have plenty of time", "Time first puts the conjugated verb second (V2).")
            )
        ),
        TopicUnitSpec(
            idSuffix = "de_family",
            title = "Familie & Freunde",
            levelLabel = "Level A1",
            subtitle = "Relatives, possessive articles & introducing loved ones",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("Meine Schwester", "My sister", "Noun", "Meine Schwester lernt gerade Spanisch."),
                VocabItem("Mein Bruder", "My brother", "Noun", "Mein Bruder arbeitet als Arzt."),
                VocabItem("Unsere Eltern", "Our parents", "Noun", "Unsere Eltern wohnen in Hamburg."),
                VocabItem("Freundlich", "Friendly and kind", "Adjective", "Die Nachbarn sind sehr freundlich."),
                VocabItem("Zusammen", "Together", "Adverb", "Am Sonntag kochen wir zusammen.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Mein", "Vater", "liest", "jeden", "Tag", "Zeitung."), listOf("Meine", "lese"), "My father reads the newspaper every day", "'lesen' shifts vowel: er/sie liest."),
                SentencePattern(listOf("Wir", "besuchen", "oft", "unsere", "Großeltern."), listOf("besucht", "unser"), "We often visit our grandparents", "Plural 'Großeltern' takes 'unsere'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "de_food",
            title = "Bäckerei & Café",
            levelLabel = "Level A1+",
            subtitle = "Ordering food, bakery items & polite restaurant German",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("Die Rechnung", "The bill / check", "Noun", "Die Rechnung, bitte!"),
                VocabItem("Frisches Brot", "Fresh bread", "Noun", "Ich kaufe frisches Brot beim Bäcker."),
                VocabItem("Ein Glas Wasser", "A glass of water", "Phrase", "Ich hätte gern ein Glas Wasser."),
                VocabItem("Wie viel kostet das?", "How much does this cost?", "Question", "Entschuldigen Sie, wie viel kostet das?"),
                VocabItem("Sehr lecker", "Very delicious", "Phrase", "Diese Suppe schmeckt sehr lecker.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Ich", "möchte", "bitte", "einen", "Apfelkuchen."), listOf("will", "ein"), "I would like an apple cake, please", "Accusative masculine takes 'einen'."),
                SentencePattern(listOf("Wir", "trinken", "gern", "grünen", "Tee."), listOf("mag", "grün"), "We like drinking green tea", "Use verb + 'gern' for liking activities.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "de_city",
            title = "Stadt & Wegbeschreibung",
            levelLabel = "Level A1+",
            subtitle = "Left, right, subway & railway stations",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("Geradeaus", "Straight ahead", "Direction", "Gehen Sie immer geradeaus."),
                VocabItem("Links abbiegen", "To turn left", "Direction", "An der Ampel müssen Sie links abbiegen."),
                VocabItem("Der Bahnhof", "The train station", "Place", "Der Bahnhof ist nur fünf Minuten entfernt."),
                VocabItem("Eine Fahrkarte", "A transit ticket", "Travel", "Ich brauche eine Fahrkarte nach Köln."),
                VocabItem("Gegenüber", "Opposite / Across from", "Location", "Das Kino liegt dem Park gegenüber.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Wo", "ist", "die", "nächste", "Apotheke?"), listOf("sind", "der"), "Where is the nearest pharmacy?", "'Apotheke' is feminine ('die')."),
                SentencePattern(listOf("Wir", "fahren", "heute", "mit", "der", "U-Bahn."), listOf("in", "die"), "Today we are going by subway", "'mit' always governs dative ('mit der').")
            )
        ),
        TopicUnitSpec(
            idSuffix = "de_routine",
            title = "Alltag & Trennbare Verben",
            levelLabel = "Level A2",
            subtitle = "Separable verbs (aufstehen, einkaufen) & daily word order",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("Ich stehe auf", "I get up", "Separable Verb", "Ich stehe werktags um sieben Uhr auf."),
                VocabItem("Einkaufen gehen", "To go grocery shopping", "Verb Phrase", "Am Samstag gehen wir zusammen einkaufen."),
                VocabItem("Aufräumen", "To tidy up", "Verb", "Nach dem Essen räumen wir den Tisch auf."),
                VocabItem("Ausruhen", "To rest", "Verb", "Am Abend möchte ich mich ausruhen."),
                VocabItem("Meistens", "Mostly / Usually", "Adverb", "Meistens lerne ich am späten Nachmittag.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Er", "kauft", "frisches", "Obst", "im", "Markt", "ein."), listOf("einkauft", "in"), "He shops for fresh fruit at the market", "Separable prefix 'ein' goes to the clause end."),
                SentencePattern(listOf("Nach", "der", "Arbeit", "koche", "ich", "gern."), listOf("ich", "kocht"), "After work I enjoy cooking", "Keep conjugated verb strictly second (V2).")
            )
        ),
        TopicUnitSpec(
            idSuffix = "de_weather",
            title = "Wetter & Jahreszeiten",
            levelLabel = "Level A2",
            subtitle = "Forecasts, seasons & conditional plans",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("Die Sonne scheint", "The sun is shining", "Weather", "Heute scheint die Sonne den ganzen Tag."),
                VocabItem("Es regnet", "It is raining", "Weather", "Nimm einen Schirm mit, es regnet!"),
                VocabItem("Im Herbst", "In autumn", "Season", "Im Herbst wird es abends früh dunkel."),
                VocabItem("Kühler Wind", "Cool breeze", "Weather", "Am See weht ein kühler Wind."),
                VocabItem("Bewölkt", "Cloudy / Overcast", "Adjective", "Der Himmel bleibt heute leicht bewölkt.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Morgen", "wird", "das", "Wetter", "viel", "wärmer."), listOf("ist", "warm"), "Tomorrow the weather will be much warmer", "'wird' expresses future change."),
                SentencePattern(listOf("Wenn", "es", "schneit,", "bleiben", "wir", "zu", "Hause."), listOf("wir", "in"), "When it snows, we stay at home", "'Wenn' sends the verb to the end of its clause.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "de_shopping",
            title = "Kleidung & Einkauf",
            levelLabel = "Level A2",
            subtitle = "Trying clothes on, sizes & paying politely",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("Anprobieren", "To try on clothing", "Verb", "Kann ich diesen Mantel bitte anprobieren?"),
                VocabItem("Die Größe", "Garment size", "Noun", "Welche Größe tragen Sie normalerweise?"),
                VocabItem("Der Rabatt", "Price discount", "Noun", "Auf Winterschuhe gibt es zwanzig Prozent Rabatt."),
                VocabItem("Bequeme Schuhe", "Comfortable shoes", "Phrase", "Für die Wanderung brauche ich bequeme Schuhe."),
                VocabItem("Der Kassenbon", "Store receipt", "Noun", "Bitte behalten Sie den Kassenbon.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Diese", "Jacke", "passt", "mir", "wirklich", "gut."), listOf("mich", "passen"), "This jacket fits me really well", "'passen' takes dative pronoun ('mir')."),
                SentencePattern(listOf("Ich", "möchte", "gern", "mit", "Karte", "bezahlen."), listOf("von", "zahlt"), "I would like to pay by card", "Use 'mit Karte bezahlen'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "de_health",
            title = "Gesundheit & Arzt",
            levelLabel = "Level A2+",
            subtitle = "Appointments, modal advice & recovery wishes",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("Einen Termin machen", "To book an appointment", "Phrase", "Ich muss morgen einen Termin machen."),
                VocabItem("Halsschmerzen", "Sore throat", "Symptom", "Trink warmen Tee gegen Halsschmerzen."),
                VocabItem("Gute Besserung!", "Get well soon!", "Wish", "Ruh dich gut aus — gute Besserung!"),
                VocabItem("Genug schlafen", "To get enough sleep", "Habit", "Man sollte nachts genug schlafen."),
                VocabItem("Bewegung", "Physical exercise", "Noun", "Tägliche Bewegung stärkt das Immunsystem.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Du", "solltest", "heute", "viel", "Wasser", "trinken."), listOf("sollst", "trinkst"), "You ought to drink plenty of water today", "'solltest' gives friendly modal advice."),
                SentencePattern(listOf("Seit", "gestern", "fühle", "ich", "mich", "besser."), listOf("mir", "gut"), "Since yesterday I feel better", "'sich fühlen' pairs with accusative reflexive 'mich'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "de_travel",
            title = "Reisen & Perfekt",
            levelLabel = "Level B1",
            subtitle = "Narrating past trips with haben/sein + Partizip II",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("Den Koffer packen", "To pack the suitcase", "Phrase", "Hast du schon deinen Koffer gepackt?"),
                VocabItem("Direktflug", "Direct flight", "Travel", "Unser Direktflug nach Wien war pünktlich."),
                VocabItem("Die Bordkarte", "Boarding pass", "Travel", "Zeigen Sie bitte Ihre Bordkarte am Gate."),
                VocabItem("Die Unterkunft", "Accommodation / Lodging", "Hotel", "Wir fanden eine ruhige Unterkunft am Fluss."),
                VocabItem("Unvergesslich", "Unforgettable", "Adjective", "Die Reise durch die Alpen war unvergesslich.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Letzten", "Sommer", "sind", "wir", "nach", "München", "gereist."), listOf("haben", "reisen"), "Last summer we traveled to Munich", "Motion verbs take 'sein' in Perfekt."),
                SentencePattern(listOf("Im", "Hotel", "haben", "wir", "früh", "eingecheckt."), listOf("sind", "checken"), "We checked in early at the hotel", "'einchecken' forms Perfekt with 'haben'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "de_work",
            title = "Beruf & Teamarbeit",
            levelLabel = "Level B1",
            subtitle = "Meetings, deadlines & clear workplace communication",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("Die Frist", "Submission deadline", "Business", "Wir halten die vereinbarte Frist sicher ein."),
                VocabItem("Die Besprechung", "Office meeting", "Business", "Die Besprechung beginnt um zehn Uhr."),
                VocabItem("Zusammenarbeiten", "To collaborate", "Verb", "Beide Teams arbeiten eng zusammen."),
                VocabItem("Der Bericht", "Status report", "Business", "Ich schicke dir den Bericht per E-Mail."),
                VocabItem("Zuverlässig", "Dependable / Reliable", "Adjective", "Unsere neue Kollegin arbeitet äußerst zuverlässig.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Weil", "der", "Termin", "verschoben", "wurde,", "haben", "wir", "Zeit."), listOf("wird", "sind"), "Because the appointment was moved, we have time", "Passive past uses 'verschoben wurde'."),
                SentencePattern(listOf("Vielen", "Dank", "für", "Ihre", "schnelle", "Rückmeldung."), listOf("dein", "langsam"), "Many thanks for your prompt reply", "'für' governs accusative ('Ihre schnelle Rückmeldung').")
            )
        ),
        TopicUnitSpec(
            idSuffix = "de_connectors",
            title = "Nebensätze & Logik",
            levelLabel = "Level B1+",
            subtitle = "Mastering obwohl, damit, um...zu & subordinating order",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("Obwohl", "Although / Even though", "Conjunction", "Obwohl es kalt war, gingen wir spazieren."),
                VocabItem("Deshalb", "Therefore", "Adverb", "Es regnete stark; deshalb blieben wir drinnen."),
                VocabItem("Außerdem", "Furthermore / Moreover", "Adverb", "Das Café ist gemütlich und außerdem günstig."),
                VocabItem("Trotzdem", "Nevertheless", "Adverb", "Der Test war schwer; trotzdem bestand er."),
                VocabItem("Während", "While / Whereas", "Conjunction", "Während ich kochte, deckte Lena den Tisch.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Obwohl", "sie", "müde", "war,", "beendete", "sie", "den", "Text."), listOf("sie", "beendet"), "Although she was tired, she finished the text", "Subordinate verb ends the clause; main verb immediately follows comma."),
                SentencePattern(listOf("Ich", "lerne", "fleißig,", "um", "fließend", "zu", "sprechen."), listOf("für", "spreche"), "I study diligently in order to speak fluently", "Purpose infinitive uses 'um ... zu + verb'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "de_tech",
            title = "Digitales & Medien",
            levelLabel = "Level B2",
            subtitle = "Cybersecurity, passive voice & checking sources",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("Das Passwort", "Login password", "Tech", "Verwenden Sie ein sicheres Passwort."),
                VocabItem("Datensicherung", "Data backup", "Tech", "Regelmäßige Datensicherung schützt vor Verlust."),
                VocabItem("Aktualisieren", "To update software", "Verb", "Bitte aktualisieren Sie das System heute."),
                VocabItem("Vertrauenswürdig", "Trustworthy", "Adjective", "Prüfen Sie Meldungen bei vertrauenswürdigen Quellen."),
                VocabItem("Verschlüsselt", "Encrypted", "Adjective", "Alle Nachrichten werden sicher verschlüsselt übertragen.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Trotz", "der", "Verzögerung", "wurde", "alles", "gelöst."), listOf("den", "hat"), "Despite the delay, everything was resolved", "'Trotz' requires genitive feminine 'der Verzögerung'."),
                SentencePattern(listOf("Die", "Daten", "müssen", "sorgfältig", "geprüft", "werden."), listOf("worden", "prüfen"), "The data must be carefully checked", "Passive with modal ends in 'geprüft werden'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "de_culture",
            title = "Kultur & Literatur",
            levelLabel = "Level B2",
            subtitle = "Reviews, theater & nuanced Konjunktiv II",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("Meisterwerk", "Masterpiece", "Culture", "Diese Symphonie gilt als echtes Meisterwerk."),
                VocabItem("Die Aufführung", "Live performance", "Theater", "Die gestrige Aufführung begeisterte das Publikum."),
                VocabItem("Ausstellung", "Art exhibition", "Culture", "Die neue Ausstellung eröffnet am Freitag."),
                VocabItem("Beeindruckend", "Impressive", "Adjective", "Die Architektur des Museums ist beeindruckend."),
                VocabItem("Feinfühlig", "Sensitive and nuanced", "Adjective", "Die Kritik würdigte seinen feinfühligen Stil.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Hätte", "ich", "das", "gewusst,", "wäre", "ich", "gekommen."), listOf("Habe", "bin"), "Had I known that, I would have come", "3rd conditional uses Konjunktiv II ('Hätte... wäre')."),
                SentencePattern(listOf("Der", "Roman", "soll", "bald", "verfilmt", "werden."), listOf("muss", "verfilmen"), "The novel is rumored to be adapted soon", "'soll + werden' reports hearsay concisely.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "de_idioms",
            title = "Redewendungen",
            levelLabel = "Level B2+",
            subtitle = "Authentic German idioms & conversational color",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("Ins Schwarze treffen", "To hit the bullseye", "Idiom", "Mit diesem Vorschlag triffst du ins Schwarze."),
                VocabItem("Die Daumen drücken", "To cross fingers for luck", "Idiom", "Ich drücke dir für die Prüfung die Daumen!"),
                VocabItem("Auf der Hand liegen", "To be completely obvious", "Idiom", "Die beste Lösung liegt eigentlich auf der Hand."),
                VocabItem("Unter einen Hut bringen", "To reconcile differing aims", "Idiom", "Es ist schwer, alle Wünsche unter einen Hut zu bringen."),
                VocabItem("Über den Schatten springen", "To overcome one's pride", "Idiom", "Manchmal muss man über seinen Schatten springen.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Ende", "gut,", "alles", "gut,", "sagt", "ein", "Sprichwort."), listOf("schlecht", "nie"), "All's well that ends well, says a proverb", "Classic German proverb phrasing."),
                SentencePattern(listOf("Auf", "geschoben", "ist", "nicht", "aufgehoben."), listOf("nie", "vergessen"), "Delayed is not abandoned", "Classic saying about keeping commitments.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "de_debate",
            title = "Wissenschaft & Diskurs",
            levelLabel = "Level C1",
            subtitle = "Nominalizations, formal hedges & academic argumentation",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("Nichtsdestotrotz", "Nevertheless", "Connector", "Nichtsdestotrotz bedarf es weiterer Messungen."),
                VocabItem("Einerseits", "On the one hand", "Connector", "Einerseits sinken Kosten, andererseits steigt Bedarf."),
                VocabItem("Unabdingbar", "Indispensable", "Adjective", "Sachliche Prüfung ist hier unabdingbar."),
                VocabItem("Belegen", "To substantiate with evidence", "Verb", "Mehrere Quellen belegen diese Entwicklung eindeutig."),
                VocabItem("Widersprüchlich", "Contradictory", "Adjective", "Widersprüchliche Aussagen erschwerten das Urteil.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Je", "präziser", "die", "Frage,", "desto", "klarer", "die", "Antwort."), listOf("mehr", "als"), "The more precise the question, the clearer the answer", "Pair 'Je + comparative' with 'desto + comparative'."),
                SentencePattern(listOf("Man", "geht", "davon", "aus,", "dass", "Beweise", "vorliegen."), listOf("vorliegt", "ob"), "It is assumed that evidence exists", "Plural 'Beweise' agrees with 'vorliegen'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "de_mastery",
            title = "C2 Stilkunst & Präzision",
            levelLabel = "Level C2",
            subtitle = "Subtle register, Konjunktiv I & idiomatic sophistication",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("Spitzfindig", "Overly subtle / hair-splitting", "Adjective", "Diese spitzfindige Unterscheidung hilft kaum weiter."),
                VocabItem("Unumgänglich", "Inevitable / Unavoidable", "Adjective", "Eine gründliche Reform schien unumgänglich."),
                VocabItem("Kurzlebig", "Short-lived / Ephemeral", "Adjective", "Digitale Trends wirken oft erstaunlich kurzlebig."),
                VocabItem("Ungeachtet", "Regardless of (+ Genitive)", "Preposition", "Ungeachtet früherer Zweifel gelang der Versuch."),
                VocabItem("Stichhaltig", "Cogent / Sound (argument)", "Adjective", "Ihr Einwand erwies sich als äußerst stichhaltig.")
            ),
            sentences = listOf(
                SentencePattern(listOf("Sei", "es,", "wie", "es", "wolle,", "wir", "bleiben", "standhaft."), listOf("Ist", "will"), "Be that as it may, we remain steadfast", "Formal subjunctive concession: 'Sei es, wie es wolle'."),
                SentencePattern(listOf("Der", "Bericht", "sei", "vollständig,", "betonte", "der", "Prüfer."), listOf("war", "seien"), "The report is complete, the auditor stressed", "Reported speech uses Konjunktiv I ('sei').")
            )
        )
    )

    val arabicTopics: List<TopicUnitSpec> = listOf(
        TopicUnitSpec(
            idSuffix = "ar_numbers",
            title = "الأرقام والوقت (Numbers & Time)",
            levelLabel = "Level A1",
            subtitle = "Counting, clock times & morning/evening expressions",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("كم الساعة؟ (Kam as-saa'ah)", "What time is it?", "Question", "لو سمحت، كم الساعة الآن؟"),
                VocabItem("صباحاً (Sabahan)", "In the morning", "Time", "أشرب القهوة صباحاً."),
                VocabItem("مساءً (Masaa'an)", "In the evening", "Time", "نقرأ الكتاب مساءً."),
                VocabItem("نصف ساعة (Nisf saa'ah)", "Half an hour", "Noun", "الدرس بعد نصف ساعة."),
                VocabItem("اليوم (Al-yawm)", "Today", "Time", "الطقس جميل اليوم.")
            ),
            sentences = listOf(
                SentencePattern(listOf("الساعة", "الآن", "التاسعة", "تماماً"), listOf("مساءً", "أمس"), "It is nine o'clock sharp now", "'تماماً' expresses 'sharp/exactly'."),
                SentencePattern(listOf("نلتقي", "غداً", "في", "الصباح"), listOf("أمس", "عند"), "We meet tomorrow in the morning", "'غداً' means tomorrow.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "ar_family",
            title = "العائلة (Family)",
            levelLabel = "Level A1",
            subtitle = "Parents, siblings & possessive suffixes (-i)",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("عائلتي (A'ilati)", "My family", "Noun", "أحب عائلتي كثيراً."),
                VocabItem("أخي (Akhi)", "My brother", "Noun", "أخي طالب في الجامعة."),
                VocabItem("أختي (Ukhti)", "My sister", "Noun", "أختي تدرس الطب."),
                VocabItem("أمي (Ummi)", "My mother", "Noun", "أمي تطبخ طعاماً لذيذاً."),
                VocabItem("صديقي (Sadiqi)", "My friend", "Noun", "صديقي يسكن في إسطنبول.")
            ),
            sentences = listOf(
                SentencePattern(listOf("أبي", "يعمل", "في", "المدينة"), listOf("تعمل", "تحت"), "My father works in the city", "Masculine present verb takes 'ya-' prefix."),
                SentencePattern(listOf("أختي", "تتكلم", "ثلاث", "لغات"), listOf("يتكلم", "واحد"), "My sister speaks three languages", "Feminine present verb takes 'ta-' prefix.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "ar_food",
            title = "الطعام والسوق (Food & Market)",
            levelLabel = "Level A1+",
            subtitle = "Tea, bread, fruit & polite restaurant ordering",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("شاي ساخن (Shay sakhin)", "Hot tea", "Drink", "أريد كوب شاي ساخن من فضلك."),
                VocabItem("خبز طازج (Khubz tazaj)", "Fresh bread", "Food", "اشترينا خبزاً طازجاً."),
                VocabItem("ماء بارد (Ma' barid)", "Cold water", "Drink", "هل لديكم ماء بارد؟"),
                VocabItem("كم السعر؟ (Kam as-si'r)", "How much does it cost?", "Question", "كم السعر من فضلك؟"),
                VocabItem("لذيذ جداً (Ladhidh jiddan)", "Very delicious", "Adjective", "هذا الطعام لذيذ جداً.")
            ),
            sentences = listOf(
                SentencePattern(listOf("أريد", "فنجان", "قهوة", "من", "فضلك"), listOf("على", "خبز"), "I would like a cup of coffee, please", "'من فضلك' softens every request."),
                SentencePattern(listOf("الفواكه", "في", "السوق", "طازجة"), listOf("قديم", "تحت"), "The fruit in the market is fresh", "Feminine agreement uses 'طازجة'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "ar_city",
            title = "المدينة والاتجاهات (City & Directions)",
            levelLabel = "Level A1+",
            subtitle = "Right, left, stations & neighborhood landmarks",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("يميناً (Yaminan)", "To the right", "Direction", "اتجه يميناً عند الإشارة."),
                VocabItem("يساراً (Yasaran)", "To the left", "Direction", "المحطة يساراً بعد الجسر."),
                VocabItem("مباشرة (Mubasharatan)", "Straight ahead", "Direction", "سر مباشرةً حتى الساحة."),
                VocabItem("المحطة (Al-mahattah)", "The station", "Place", "أين محطة القطار من فضلك؟"),
                VocabItem("قريب من (Qarib min)", "Close to / Near", "Preposition", "المتحف قريب من الفندق.")
            ),
            sentences = listOf(
                SentencePattern(listOf("المكتبة", "أمام", "الجامعة", "الكبيرة"), listOf("الكبير", "وراء"), "The library is in front of the large university", "Adjective follows noun and matches gender."),
                SentencePattern(listOf("القطار", "يصل", "إلى", "المحطة"), listOf("من", "يذهب"), "The train arrives at the station", "Pair 'وصل' with 'إلى' for destination.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "ar_routine",
            title = "الحياة اليومية (Daily Life)",
            levelLabel = "Level A2",
            subtitle = "Present tense routines & everyday verbs",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("أستيقظ مبكراً (Astayqidh mubakkiran)", "I wake up early", "Verb", "أستيقظ مبكراً كل صباح."),
                VocabItem("أدرس اللغة (Adrus al-lughah)", "I study the language", "Verb", "أدرس اللغة العربية يومياً."),
                VocabItem("أقرأ كتاباً (Aqra' kitaban)", "I read a book", "Verb", "أقرأ كتاباً ممتعاً الآن."),
                VocabItem("نعمل معاً (Na'mal ma'an)", "We work together", "Verb", "نعمل معاً في المشروع."),
                VocabItem("دائماً (Da'iman)", "Always", "Adverb", "دائماً نبدأ الدرس بالسلام.")
            ),
            sentences = listOf(
                SentencePattern(listOf("كل", "يوم", "أشرب", "الشاي", "الأخضر"), listOf("يشرب", "البارد"), "Every day I drink green tea", "First-person present starts with 'أ'."),
                SentencePattern(listOf("بعد", "العمل", "نمشي", "في", "الحديقة"), listOf("قبل", "يمشي"), "After work we walk in the park", "First-person plural starts with 'ن'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "ar_weather",
            title = "الطقس والفصول (Weather & Seasons)",
            levelLabel = "Level A2",
            subtitle = "Sun, rain, wind & seasonal weather chat",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("الجو مشمس (Al-jaww mushmis)", "The weather is sunny", "Weather", "اليوم الجو مشمس وجميل."),
                VocabItem("يمطر الآن (Yamtir al-an)", "It is raining now", "Weather", "السماء تمطر الآن في الخارج."),
                VocabItem("الربيع (Ar-rabi')", "Spring season", "Season", "في الربيع تتفتح الأزهار."),
                VocabItem("بارد قليلاً (Barid qalilan)", "Slightly cold", "Weather", "المساء بارد قليلاً هنا."),
                VocabItem("النسيم (An-nasim)", "Gentle breeze", "Noun", "النسيم لطيف على الشاطئ.")
            ),
            sentences = listOf(
                SentencePattern(listOf("في", "الصيف", "تكون", "الأيام", "طويلة"), listOf("الشتاء", "قصير"), "In summer the days are long", "Inanimate plural nouns take feminine singular."),
                SentencePattern(listOf("غداً", "سيكون", "الطقس", "دافئاً", "جداً"), listOf("كان", "بارداً"), "Tomorrow the weather will be very warm", "Prefix 'سـ' forms near future.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "ar_shopping",
            title = "التسوق والملابس (Shopping)",
            levelLabel = "Level A2",
            subtitle = "Prices, colors, sizes & store conversations",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("تخفيض (Takhfid)", "Price discount", "Noun", "هل يوجد تخفيض على هذا المعطف؟"),
                VocabItem("المقاس (Al-maqas)", "Garment size", "Noun", "أريد المقاس المتوسط من فضلك."),
                VocabItem("الإيصال (Al-isal)", "Receipt", "Noun", "شكراً، احتفظ بالإيصال."),
                VocabItem("البطاقة (Al-bitaqah)", "Payment card", "Noun", "أدفع بالبطاقة البنكية."),
                VocabItem("مريح (Murih)", "Comfortable", "Adjective", "هذا الحذاء مريح جداً للمشي.")
            ),
            sentences = listOf(
                SentencePattern(listOf("هذا", "القميص", "الأزرق", "يناسبك", "تماماً"), listOf("هذه", "الزرقاء"), "This blue shirt suits you completely", "Match masculine definite article on noun + adjective."),
                SentencePattern(listOf("هل", "يمكنني", "الدفع", "بالبطاقة", "هنا؟"), listOf("لا", "نقداً"), "Can I pay by card here?", "'هل يمكنني' politely asks permission.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "ar_health",
            title = "الصحة والرياضة (Health & Wellness)",
            levelLabel = "Level A2+",
            subtitle = "Clinic appointments, rest & get-well wishes",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("موعد طبيب (Maw'id tabib)", "Doctor appointment", "Health", "حجزت موعد طبيب غداً صباحاً."),
                VocabItem("ألف سلامة (Alf salamah)", "Wishing swift recovery", "Phrase", "ألف سلامة عليك يا صديقي."),
                VocabItem("الراحة (Ar-rahah)", "Rest and recovery", "Noun", "تحتاج إلى الراحة والنوم."),
                VocabItem("رياضة المشي (Riyadat al-mashi)", "Walking exercise", "Sport", "رياضة المشي مفيدة للقلب."),
                VocabItem("صحة جيدة (Sihhah jayyidah)", "Good health", "Health", "أتمنى لك صحة جيدة دائماً.")
            ),
            sentences = listOf(
                SentencePattern(listOf("يجب", "أن", "تشرب", "الماء", "كثيراً"), listOf("تشربين", "قليلاً"), "You should drink water frequently", "'يجب أن + present' expresses obligation."),
                SentencePattern(listOf("أشعر", "اليوم", "بتحسن", "كبير", "والحمد لله"), listOf("تعب", "صغير"), "Today I feel a great improvement", "'بـ' connects feelings to nouns cleanly.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "ar_travel",
            title = "السفر والفنادق (Travel & Hotels)",
            levelLabel = "Level B1",
            subtitle = "Reservations, airports & past journeys",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("حجز فندق (Hajz funduq)", "Hotel booking", "Travel", "أكدنا حجز فندق مطل على البحر."),
                VocabItem("بطاقة الصعود (Bitaqat as-su'ud)", "Boarding pass", "Travel", "أبرز بطاقة الصعود عند البوابة."),
                VocabItem("الحقيبة (Al-haqibah)", "Suitcase / Luggage", "Travel", "جهزت الحقيبة قبل السفر."),
                VocabItem("رحلة ممتعة (Rihlah mumti'ah)", "Enjoyable journey", "Phrase", "نتمنى لكم رحلة ممتعة!"),
                VocabItem("مباشرةً (Flight direct)", "Direct itinerary", "Travel", "سافرنا برحلة مباشرة إلى الدوحة.")
            ),
            sentences = listOf(
                SentencePattern(listOf("سافرنا", "في", "الصيف", "الماضي", "بالقطار"), listOf("سنسافر", "القادم"), "We traveled last summer by train", "Past suffix '-نا' marks 'we'."),
                SentencePattern(listOf("وصلت", "الطائرة", "في", "الموعد", "المحدد"), listOf("وصل", "المتأخر"), "The airplane arrived on the scheduled time", "Feminine 'الطائرة' takes 'وصلت'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "ar_work",
            title = "العمل والتعاون (Work & Projects)",
            levelLabel = "Level B1",
            subtitle = "Reports, teamwork & polite business communication",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("العمل الجماعي (Al-'amal al-jama'i)", "Teamwork", "Work", "العمل الجماعي يحقق نتائج رائعة."),
                VocabItem("التقرير (At-taqrir)", "Written report", "Work", "أرسلت التقرير النهائي صباحاً."),
                VocabItem("الاجتماع (Al-ijtima')", "Team meeting", "Work", "الاجتماع الأسبوعي مثمر جداً."),
                VocabItem("الموعد النهائي (Al-maw'id an-niha'i)", "Final deadline", "Work", "نلتزم دائماً بالموعد النهائي."),
                VocabItem("خبرة (Khibrah)", "Professional experience", "Noun", "اكتسبت خبرة قيمة في هذا المشروع.")
            ),
            sentences = listOf(
                SentencePattern(listOf("انتهينا", "من", "إعداد", "العرض", "الجديد"), listOf("بدأنا", "القديم"), "We finished preparing the new presentation", "'انتهى من' means to finish something."),
                SentencePattern(listOf("أشكرك", "جزيل", "الشكر", "على", "تعاونك"), listOf("أعتذر", "بـ"), "Thank you sincerely for your cooperation", "'جزيل الشكر' conveys warm gratitude.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "ar_past",
            title = "ذكريات الماضي (Past Narratives)",
            levelLabel = "Level B1+",
            subtitle = "Storytelling with كان and completed actions",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("في الماضي (Fi al-madi)", "In the past", "Time", "في الماضي كان الحي هادئاً جداً."),
                VocabItem("فجأة (Faj'atan)", "Suddenly", "Adverb", "فجأة هطل المطر بغزارة."),
                VocabItem("بينما (Baynama)", "While", "Connector", "بينما كنت أقرأ، رن الهاتف."),
                VocabItem("لحسن الحظ (Lihusn al-hazz)", "Luckily", "Phrase", "لحسن الحظ وجدنا المفتاح."),
                VocabItem("ذكرى جميلة (Dhikra jamilah)", "Fond memory", "Noun", "تلك الرحلة ذكرى جميلة لا تُنسى.")
            ),
            sentences = listOf(
                SentencePattern(listOf("عندما", "وصلنا", "كان", "الضيف", "ينتظر"), listOf("وصل", "تنتظر"), "When we arrived, the guest was waiting", "'كان + present verb' shows ongoing past."),
                SentencePattern(listOf("لم", "أسمع", "هذا", "الخبر", "من", "قبل"), listOf("لن", "سمعت"), "I had not heard this news before", "'لم' negates past meaning with jussive.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "ar_tech",
            title = "التقنية والبيانات (Tech & Digital)",
            levelLabel = "Level B2",
            subtitle = "Cybersecurity, cloud backups & modern innovation",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("الذكاء الاصطناعي (Artificial Intelligence)", "Artificial intelligence", "Tech", "يساعد الذكاء الاصطناعي في تحليل البيانات."),
                VocabItem("كلمة المرور (Kalimat al-murur)", "Password", "Tech", "اختر كلمة مرور قوية وآمنة."),
                VocabItem("نسخة احتياطية (Nuskha ihtiyatiyah)", "Backup copy", "Tech", "احفظ نسخة احتياطية من ملفاتك."),
                VocabItem("تحديث التطبيق (Tahdith at-tatbiq)", "App update", "Tech", "يحسن تحديث التطبيق الأداء والأمان."),
                VocabItem("مصدر موثوق (Masdar mawthuq)", "Trusted source", "Media", "تحقق من الأخبار عبر مصدر موثوق.")
            ),
            sentences = listOf(
                SentencePattern(listOf("يتم", "تشفير", "البيانات", "لحماية", "خصوصية", "المستخدم"), listOf("مسح", "كشف"), "Data is encrypted to protect user privacy", "'يتم + verbal noun' forms formal passive cleanly."),
                SentencePattern(listOf("رغم", "سرعة", "التطور،", "تبقى", "الجودة", "أساسية"), listOf("بسبب", "تغيب"), "Despite rapid progress, quality remains essential", "'رغم' introduces concession.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "ar_culture",
            title = "الثقافة والفنون (Culture & Arts)",
            levelLabel = "Level B2",
            subtitle = "Calligraphy, poetry, architecture & exhibitions",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("الخط العربي (Al-khatt al-arabi)", "Arabic calligraphy", "Art", "الخط العربي فن بصري عريق."),
                VocabItem("معرض فني (Ma'rad fanni)", "Art exhibition", "Culture", "افتُتح معرض فني في وسط المدينة."),
                VocabItem("تحفة معمارية (Tuhfah mi'mariyah)", "Architectural masterpiece", "Art", "هذا الجامع تحفة معمارية رائعة."),
                VocabItem("رواية أدبية (Riwayah adabiyah)", "Literary novel", "Literature", "تركت هذه الرواية الأدبية أثراً عميقاً."),
                VocabItem("بليغ (Baligh)", "Eloquent / Expressive", "Adjective", "ألقى الكاتب خطاباً بليغاً.")
            ),
            sentences = listOf(
                SentencePattern(listOf("تُرجمت", "هذه", "القصيدة", "إلى", "لغات", "عديدة"), listOf("ترجم", "هذا"), "This poem was translated into many languages", "Internal passive 'تُرجمت' uses damma + kasra."),
                SentencePattern(listOf("أعجب", "الزوار", "بتفاصيل", "النقوش", "التاريخية"), listOf("غضب", "الحديثة"), "Visitors admired the details of the historic carvings", "'أُعجب بـ' expresses admiration.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "ar_idioms",
            title = "الأمثال والتعابير (Idioms & Proverbs)",
            levelLabel = "Level B2+",
            subtitle = "Timeless Arabic proverbs and warm everyday expressions",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("على الرحب والسعة", "With utmost pleasure / Welcome", "Idiom", "أهلاً بكم على الرحب والسعة."),
                VocabItem("الصبر مفتاح الفرج", "Patience is the key to relief", "Proverb", "تذكر دائماً أن الصبر مفتاح الفرج."),
                VocabItem("يداً بيد", "Hand in hand", "Idiom", "ننجح عندما نعمل معاً يداً بيد."),
                VocabItem("في الوقت المناسب", "At the right moment", "Phrase", "جاءت المساعدة في الوقت المناسب."),
                VocabItem("خير الكلام ما قل ودل", "Brevity is the soul of wit", "Proverb", "في الحوار خير الكلام ما قل ودل.")
            ),
            sentences = listOf(
                SentencePattern(listOf("من", "جدّ", "وجد،", "ومن", "زرع", "حصد"), listOf("كسل", "نام"), "He who strives achieves, and he who sows reaps", "Classic rhythmic Arabic proverb."),
                SentencePattern(listOf("لو", "تعاون", "الجميع", "لتحقق", "الهدف", "أسرع"), listOf("تأخر", "أبطأ"), "Had everyone cooperated, the goal would be reached faster", "'لو ... لـ' forms formal conditional.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "ar_debate",
            title = "الأسلوب الأكاديمي (Academic Discourse)",
            levelLabel = "Level C1",
            subtitle = "Structured arguments, concessions & formal reasoning",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("علاوة على ذلك", "Furthermore / In addition", "Connector", "علاوة على ذلك، تدعم التجارب هذا الطرح."),
                VocabItem("من ناحية أخرى", "On the other hand", "Connector", "من ناحية أخرى، تتطلب الخطة وقتاً."),
                VocabItem("لا غنى عنه", "Indispensable", "Idiom", "الحوار البنّاء عنصر لا غنى عنه."),
                VocabItem("استنتاج منطقي", "Logical conclusion", "Academic", "وصل الباحث إلى استنتاج منطقي دقيق."),
                VocabItem("تباين واضح", "Clear contrast / disparity", "Academic", "لوحظ تباين واضح بين النتائج.")
            ),
            sentences = listOf(
                SentencePattern(listOf("تشير", "الأدلة", "بوضوح", "إلى", "نجاح", "المبادرة"), listOf("يشير", "فشل"), "Evidence clearly points to the initiative's success", "'أشار إلى' takes feminine 'تشير' for non-human plural."),
                SentencePattern(listOf("ينبغي", "تحليل", "البيانات", "بموضوعية", "تامة"), listOf("تجاهل", "عشوائية"), "Data ought to be analyzed with total objectivity", "'ينبغي + masdar' forms formal advice.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "ar_mastery",
            title = "البلاغة والإتقان (C2 Mastery)",
            levelLabel = "Level C2",
            subtitle = "Elevated Arabic rhetoric, rare connectors & precision",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("لا مراء في أن", "There is no doubt that", "Rhetoric", "لا مراء في أن العلم يرفع الأمم."),
                VocabItem("الوجيز البليغ", "Concise eloquence", "Style", "يمتاز أسلوبه بالوجيز البليغ."),
                VocabItem("مفصل حاسم", "Pivotal juncture", "Style", "نقف اليوم عند مفصل حاسم في البحث."),
                VocabItem("استشراف المستقبل", "Anticipating the future", "Academic", "يتطلب التخطيط استشراف المستقبل بوعي."),
                VocabItem("حري بنا", "It behooves us / We ought to", "Idiom", "حري بنا أن نصون التراث الفكري.")
            ),
            sentences = listOf(
                SentencePattern(listOf("مهما", "تعاظمت", "التحديات،", "تبقى", "الإرادة", "صلبة"), listOf("ضعفت", "هشة"), "However great the challenges grow, resolve stays firm", "'مهما + past' gives timeless conditional force."),
                SentencePattern(listOf("خلاصة", "القول", "أن", "الصدق", "أساس", "الثقة"), listOf("بداية", "الشك"), "The essence of the matter is that honesty anchors trust", "'خلاصة القول' delivers an authoritative conclusion.")
            )
        )
    )

    val japaneseTopics: List<TopicUnitSpec> = listOf(
        TopicUnitSpec(
            idSuffix = "ja_numbers",
            title = "時間と数 (Numbers & Time)",
            levelLabel = "Level A1",
            subtitle = "Clock hours, minutes & polite time questions",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("今何時ですか (Ima nanji desu ka)", "What time is it now?", "Question", "すみません、今何時ですか。"),
                VocabItem("午前九時 (Gozen kuji)", "Nine in the morning", "Time", "会議は午前九時に始まります。"),
                VocabItem("三十分 (Sanjuppun)", "Thirty minutes", "Time", "駅から三十分かかります。"),
                VocabItem("毎日 (Mainichi)", "Every day", "Adverb", "毎日日本語を練習します。"),
                VocabItem("明日 (Ashita)", "Tomorrow", "Time", "明日友達に会います。")
            ),
            sentences = listOf(
                SentencePattern(listOf("授業は", "九時に", "始まります"), listOf("終わる", "へ"), "Class starts at nine o'clock", "Particle 'に' marks exact time."),
                SentencePattern(listOf("今", "午後", "三時", "半", "です"), listOf("午前", "でした"), "It is half past three PM now", "Polite present copula uses 'です'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "ja_family",
            title = "家族と友達 (Family & Friends)",
            levelLabel = "Level A1",
            subtitle = "Talking politely about family & close friends",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("家族 (Kazoku)", "Family", "Noun", "私の家族は四人です。"),
                VocabItem("妹 (Imouto)", "Younger sister", "Noun", "妹は高校生です。"),
                VocabItem("兄 (Ani)", "Older brother", "Noun", "兄は東京で働いています。"),
                VocabItem("友達 (Tomodachi)", "Friend", "Noun", "週末に友達と映画を見ます。"),
                VocabItem("親切 (Shinsetsu)", "Kind and helpful", "Adjective", "先生はとても親切です。")
            ),
            sentences = listOf(
                SentencePattern(listOf("私の", "母は", "料理が", "上手", "です"), listOf("を", "下手"), "My mother is skilled at cooking", "'上手です' takes particle 'が'."),
                SentencePattern(listOf("兄と", "一緒に", "公園へ", "行きます"), listOf("で", "来ます"), "I am going to the park with my brother", "Particle 'と' marks companion ('with').")
            )
        ),
        TopicUnitSpec(
            idSuffix = "ja_food",
            title = "食べ物と注文 (Food & Ordering)",
            levelLabel = "Level A1+",
            subtitle = "Ordering tea, sushi, ramen & saying 'Itadakimasu'",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("お水 (Omizu)", "Water (polite)", "Noun", "すみません、お水をください。"),
                VocabItem("お茶 (Ocha)", "Green tea", "Drink", "温かいお茶を飲みますか。"),
                VocabItem("おいしい (Oishii)", "Delicious", "Adjective", "このラーメンはとてもおいしいです！"),
                VocabItem("お会計 (Okaikei)", "Restaurant bill", "Phrase", "お会計をお願いします。"),
                VocabItem("ごちそうさまでした (Gochisousama)", "Thank you for the meal", "Phrase", "おいしかったです、ごちそうさまでした。")
            ),
            sentences = listOf(
                SentencePattern(listOf("コーヒーを", "二つ", "お願い", "します"), listOf("が", "一つ"), "Two coffees, please", "Use counter 'つ' + お願いします."),
                SentencePattern(listOf("朝ごはんに", "パンと", "卵を", "食べます"), listOf("飲みます", "で"), "For breakfast I eat bread and eggs", "Direct object takes 'を'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "ja_city",
            title = "街と交通 (City & Transit)",
            levelLabel = "Level A1+",
            subtitle = "Stations, directions & polite 'Where is...?'",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("駅 (Eki)", "Train station", "Place", "駅はここから近いです。"),
                VocabItem("まっすぐ (Massugu)", "Straight ahead", "Direction", "この道をまっすぐ行ってください。"),
                VocabItem("右 (Migi)", "Right side", "Direction", "次の角を右に曲がります。"),
                VocabItem("左 (Hidari)", "Left side", "Direction", "銀行は左側にあります。"),
                VocabItem("地下鉄 (Chikatetsu)", "Subway / Metro", "Transit", "地下鉄で渋谷へ行きます。")
            ),
            sentences = listOf(
                SentencePattern(listOf("郵便局は", "どこ", "に", "ありますか"), listOf("だれ", "います"), "Where is the post office?", "Non-living places exist with 'あります'."),
                SentencePattern(listOf("電車で", "京都へ", "行き", "ます"), listOf("に", "から"), "I am going to Kyoto by train", "Method of transport takes particle 'で'.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "ja_routine",
            title = "毎日の習慣 (Daily Habits)",
            levelLabel = "Level A2",
            subtitle = "Verbs (-masu form), particles に/で & daily flow",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("起きます (Okimasu)", "Wake up / get up", "Verb", "毎朝七時に起きます。"),
                VocabItem("勉強します (Benkyou shimasu)", "Study", "Verb", "図書館で日本語を勉強します。"),
                VocabItem("寝ます (Nemasu)", "Go to sleep", "Verb", "夜は十一時に寝ます。"),
                VocabItem("よく (Yoku)", "Often / Well", "Adverb", "休みの日はよく音楽を聞きます。"),
                VocabItem("それから (Sorekara)", "After that / And then", "Connector", "朝ごはんを食べて、それから出かけます。")
            ),
            sentences = listOf(
                SentencePattern(listOf("図書館で", "静かに", "本を", "読みます"), listOf("に", "書きます"), "I read books quietly at the library", "Location of action takes particle 'で'."),
                SentencePattern(listOf("仕事が", "終わってから", "帰り", "ます"), listOf("前", "行き"), "I go home after work finishes", "'てから' connects sequential actions ('after').")
            )
        ),
        TopicUnitSpec(
            idSuffix = "ja_weather",
            title = "天気と季節 (Weather & Seasons)",
            levelLabel = "Level A2",
            subtitle = "Sunny days, cherry blossoms & seasonal descriptions",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("晴れ (Hare)", "Sunny clear sky", "Weather", "今日は気持ちのいい晴れです。"),
                VocabItem("雨が降ります (Ame ga furimasu)", "It rains", "Weather", "夕方から雨が降ります。"),
                VocabItem("春 (Haru)", "Springtime", "Season", "春には桜がとてもきれいです。"),
                VocabItem("涼しい (Suzushii)", "Refreshingly cool", "Adjective", "秋の風は涼しくて心地よいです。"),
                VocabItem("傘 (Kasa)", "Umbrella", "Noun", "傘を忘れないでください。")
            ),
            sentences = listOf(
                SentencePattern(listOf("日本の", "春は", "とても", "暖かい", "です"), listOf("寒い", "でした"), "Spring in Japan is very warm", "i-adjectives attach directly before です."),
                SentencePattern(listOf("雪が", "降ったら", "雪だるまを", "作り", "ましょう"), listOf("晴れたら", "雨"), "If it snows, let's build a snowman", "'たら' forms natural 'if/when' conditions.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "ja_shopping",
            title = "買い物と服 (Shopping)",
            levelLabel = "Level A2",
            subtitle = "Colors, trying on items & store requests",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("試着 (Shichaku)", "Trying on clothes", "Noun", "これを試着してもいいですか。"),
                VocabItem("サイズ (Saizu)", "Size", "Noun", "もう少し大きいサイズはありますか。"),
                VocabItem("安い (Yasui)", "Inexpensive / Good value", "Adjective", "このお店は品質が良くて安いです。"),
                VocabItem("クレジットカード (Credit card)", "Credit card", "Noun", "クレジットカードで払えますか。"),
                VocabItem("レシート (Reshiito)", "Store receipt", "Noun", "レシートをいただけますか。")
            ),
            sentences = listOf(
                SentencePattern(listOf("この", "青い", "シャツを", "見せて", "ください"), listOf("赤い", "着て"), "Please show me this blue shirt", "'見せてください' politely asks to view an item."),
                SentencePattern(listOf("カードで", "お支払い", "できますか"), listOf("に", "します"), "May I pay by card?", "Potential 'できますか' checks feasibility.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "ja_health",
            title = "健康と体 (Health & Fitness)",
            levelLabel = "Level A2+",
            subtitle = "Advice with ほうがいい, habits & wellness",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("お大事に (Odaiji ni)", "Take care / Get well soon", "Phrase", "風邪ですね、どうぞお大事に。"),
                VocabItem("運動します (Undou shimasu)", "Exercise", "Verb", "健康のために毎日運動します。"),
                VocabItem("薬局 (Yakkyoku)", "Pharmacy", "Place", "薬局で薬を買いました。"),
                VocabItem("無理をしないで (Muri wo shinaide)", "Don't overdo it", "Phrase", "忙しい時は無理をしないでね。"),
                VocabItem("元気 (Genki)", "Healthy and energetic", "Adjective", "よく寝たので今日はとても元気です。")
            ),
            sentences = listOf(
                SentencePattern(listOf("水を", "たくさん", "飲んだ", "ほうが", "いいです"), listOf("飲む", "少ない"), "It is better to drink plenty of water", "Advice uses past plain verb + ほうがいいです."),
                SentencePattern(listOf("昨日より", "ずっと", "気分が", "良く", "なりました"), listOf("悪く", "から"), "My mood/health got much better than yesterday", "i-adjective -> '-く なりました' marks change.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "ja_travel",
            title = "旅行と予約 (Travel & Hotels)",
            levelLabel = "Level B1",
            subtitle = "Booking hotels, Shinkansen & expressing experience (~たことがある)",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("予約 (Yoyaku)", "Reservation", "Travel", "ホテルの予約を確認しました。"),
                VocabItem("新幹線 (Shinkansen)", "Bullet train", "Transit", "新幹線は速くてとても快適です。"),
                VocabItem("荷物 (Nimotsu)", "Luggage", "Noun", "大きな荷物をロッカーに預けました。"),
                VocabItem("旅館 (Ryokan)", "Traditional Japanese inn", "Hotel", "温泉のある旅館に泊まりたいです。"),
                VocabItem("思い出 (Omoide)", "Cherished memory", "Noun", "素晴らしい旅の思い出ができました。")
            ),
            sentences = listOf(
                SentencePattern(listOf("大阪へ", "行った", "ことが", "あります", "か"), listOf("行く", "ます"), "Have you ever been to Osaka?", "'〜たことがある' asks about past life experience."),
                SentencePattern(listOf("空港に", "着いたら", "すぐ", "電話", "します"), listOf("着く", "ました"), "As soon as I reach the airport, I'll call", "'たら' sequences completed arrival first.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "ja_work",
            title = "仕事と敬語入門 (Work & Polite Forms)",
            levelLabel = "Level B1",
            subtitle = "Deadlines, meetings & courteous workplace Japanese",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("会議 (Kaigi)", "Meeting", "Business", "午後の会議の準備が終わりました。"),
                VocabItem("締め切り (Shimekiri)", "Deadline", "Business", "提出の締め切りは今週の金曜日です。"),
                VocabItem("資料 (Shiryou)", "Documents / Materials", "Business", "明日の資料をメールで送りました。"),
                VocabItem("確認します (Kakunin shimasu)", "Verify / Confirm", "Verb", "内容を確認してから返信します。"),
                VocabItem("お疲れ様です (Otsukaresama)", "Thank you for your hard work", "Phrase", "今日も一日お疲れ様でした。")
            ),
            sentences = listOf(
                SentencePattern(listOf("お手数ですが", "もう一度", "確認して", "いただけますか"), listOf("して", "ください"), "Sorry for the trouble, could you verify again?", "'〜ていただけますか' is extra courteous."),
                SentencePattern(listOf("チームで", "協力すれば", "間に合い", "ます"), listOf("し", "遅れ"), "If we cooperate as a team, we'll make it on time", "Conditional '-ば' states positive requirements.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "ja_nuance",
            title = "会話の表現 (Conversational Flow)",
            levelLabel = "Level B1+",
            subtitle = "Giving reasons (ので), intentions & hearsay (そうです)",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("〜つもり (Tsumori)", "Intend to / Plan to", "Grammar", "来年は日本へ留学するつもりです。"),
                VocabItem("〜そうです (Sou desu)", "I heard that...", "Grammar", "天気予報によると明日は晴れるそうです。"),
                VocabItem("〜かもしれません (Kamoshiremasen)", "Maybe / Might", "Grammar", "少し遅れるかもしれません。"),
                VocabItem("せっかく (Sekkaku)", "With great effort / Specially", "Adverb", "せっかく来たので写真を撮りましょう。"),
                VocabItem("なるほど (Naruhodo)", "I see / That makes sense", "Interjection", "なるほど、そういう理由だったんですね。")
            ),
            sentences = listOf(
                SentencePattern(listOf("雨が", "降りそう", "なので", "急ぎ", "ましょう"), listOf("降った", "から"), "Since it looks like rain, let's hurry", "Visual conjecture uses stem + 'そう'."),
                SentencePattern(listOf("来週", "発表する", "予定に", "なって", "います"), listOf("した", "します"), "It is scheduled that I present next week", "'ことになっている' indicates settled schedule.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "ja_tech",
            title = "科学とデジタル (Tech & Media)",
            levelLabel = "Level B2",
            subtitle = "Security, software updates & objective explanation",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("パスワード (Pasuwaado)", "Password", "Tech", "安全なパスワードを設定してください。"),
                VocabItem("更新 (Koushin)", "Update / Renewal", "Tech", "システムを最新版に更新しました。"),
                VocabItem("バックアップ (Backup)", "Data backup", "Tech", "大切なデータは定期的にバックアップします。"),
                VocabItem("信頼できる (Shinrai dekiru)", "Trustworthy / Reliable", "Verb", "信頼できる情報源を確かめます。"),
                VocabItem("効率化 (Kouritsuka)", "Improving efficiency", "Noun", "新しい仕組みで作業の効率化を図ります。")
            ),
            sentences = listOf(
                SentencePattern(listOf("個人情報を", "守る", "ために", "暗号化", "されました"), listOf("ので", "し"), "It was encrypted in order to protect personal data", "'ために' marks clear purpose; 'されました' is passive."),
                SentencePattern(listOf("技術が", "進むにつれて", "生活も", "変化", "します"), listOf("のに", "戻り"), "As technology advances, daily life changes too", "'につれて' expresses parallel progression.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "ja_culture",
            title = "文化と芸術 (Culture & Arts)",
            levelLabel = "Level B2",
            subtitle = "Literature, architecture, film appreciation & passive forms",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("傑作 (Kessaku)", "Masterpiece", "Culture", "この映画は時代を超えた傑作です。"),
                VocabItem("展覧会 (Tenrankai)", "Art exhibition", "Culture", "美術館で浮世絵の展覧会が開かれます。"),
                VocabItem("感動的 (Kandouteki)", "Deeply moving", "Adjective", "舞台の演出がとても感動的でした。"),
                VocabItem("伝統文化 (Dentou bunka)", "Traditional culture", "Culture", "京都には古い伝統文化が息づいています。"),
                VocabItem("繊細 (Sensai)", "Delicate and refined", "Adjective", "職人による繊細な細工が見事です。")
            ),
            sentences = listOf(
                SentencePattern(listOf("その小説は", "多くの", "言葉に", "翻訳", "されました"), listOf("翻訳し", "が"), "That novel was translated into many languages", "Passive 'されました' highlights the work itself."),
                SentencePattern(listOf("観客は", "音楽に", "深く", "感動", "したようです"), listOf("浅く", "はず"), "The audience seemed deeply moved by the music", "'ようです' draws a gentle conclusion.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "ja_idioms",
            title = "ことわざと慣用句 (Proverbs & Idioms)",
            levelLabel = "Level B2+",
            subtitle = "Classic Japanese four-character & everyday idioms",
            accent = UnitAccent.ROYAL_BLUE,
            vocab = listOf(
                VocabItem("七転び八起き (Nanakorobi yaoki)", "Fall seven times, get up eight", "Proverb", "失敗しても七転び八起きの精神で進もう。"),
                VocabItem("一石二鳥 (Isseki nichou)", "Kill two birds with one stone", "Proverb", "歩いて通勤すれば運動になり一石二鳥だ。"),
                VocabItem("継続は力なり (Keizoku wa chikara nari)", "Continuity is strength", "Proverb", "語学学習ではまさに継続は力なりです。"),
                VocabItem("気が合う (Ki ga au)", "Get along wonderfully", "Idiom", "彼とは趣味が同じですぐ気が合った。"),
                VocabItem("目から鱗 (Me kara uroko)", "Eye-opening revelation", "Idiom", "その説明を聞いて目から鱗が落ちた。")
            ),
            sentences = listOf(
                SentencePattern(listOf("急がば", "回れと", "よく", "言われて", "います"), listOf("走れ", "書かれ"), "Slow and steady wins the race, as they say", "Literally 'If in a hurry, take the detour'."),
                SentencePattern(listOf("継続は", "力なり", "という", "言葉が", "好きです"), listOf("と思う", "嫌い"), "I love the saying 'Perseverance is power'", "'という' introduces quoted proverbs.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "ja_debate",
            title = "論理と議論 (Academic Japanese)",
            levelLabel = "Level C1",
            subtitle = "Formal conjunctions (にもかかわらず), cause & evidence",
            accent = UnitAccent.TEAL,
            vocab = listOf(
                VocabItem("にもかかわらず (Nimokakawarazu)", "In spite of / Regardless", "Connector", "悪天候にもかかわらず予定通り開催された。"),
                VocabItem("一方で (Ippou de)", "On the other hand", "Connector", "利便性が高まる一方で課題も残る。"),
                VocabItem("不可欠 (Fukaketsu)", "Indispensable", "Adjective", "客観的な検証は研究に不可欠だ。"),
                VocabItem("裏付ける (Urazukeru)", "Substantiate / Corroborate", "Verb", "新たな史料がその仮説を裏付けている。"),
                VocabItem("顕著 (Kencho)", "Remarkable / Conspicuous", "Adjective", "近年、都市部で顕著な変化が見られる。")
            ),
            sentences = listOf(
                SentencePattern(listOf("調査の", "結果、", "新たな", "傾向が", "明らかになりました"), listOf("古い", "消え"), "As a result of the survey, a new trend became clear", "'明らかになる' means to become clear."),
                SentencePattern(listOf("条件を", "満たす", "限り、", "計画は", "進められます"), listOf("反する", "止まり"), "As long as conditions are met, the plan proceeds", "'〜限り' sets logical boundary.")
            )
        ),
        TopicUnitSpec(
            idSuffix = "ja_mastery",
            title = "上級表現 C2 (C2 Literary & Nuance)",
            levelLabel = "Level C2",
            subtitle = "High-register Keigo, formal structures & nuanced diction",
            accent = UnitAccent.INDIGO,
            vocab = listOf(
                VocabItem("言わずもがな (Iwazumogana)", "Goes without saying", "Style", "信頼の重要性については言わずもがなである。"),
                VocabItem("ひいては (Hiite wa)", "And by extension / Consequently", "Connector", "基礎の徹底はひいては応用力を育む。"),
                VocabItem("簡潔 (Kanketsu)", "Terse and concise", "Adjective", "非常に簡潔で説得力のある論考だ。"),
                VocabItem("一過性 (Ikkasei)", "Transient / Ephemeral", "Noun", "一時的な流行は一過性に終わることが多い。"),
                VocabItem("揺るぎない (Yuruginai)", "Unwavering / Unshakeable", "Adjective", "長年の実績が揺るぎない評価を築いた。")
            ),
            sentences = listOf(
                SentencePattern(listOf("いずれに", "せよ、", "原則を", "曲げるわけには", "いかない"), listOf("する", "でき"), "Be that as it may, we cannot bend principles", "'〜わけにはいかない' expresses firm moral refusal."),
                SentencePattern(listOf("これほど", "緻密な", "分析は", "めったに", "見られない"), listOf("よく", "見られる"), "Rarely is such a meticulous analysis seen", "'めったに〜ない' expresses rarity.")
            )
        )
    )
}
